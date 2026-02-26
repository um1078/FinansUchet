package com.example.finapp.ui;

import com.example.finapp.model.AppState;
import com.example.finapp.model.FieldKey;
import com.example.finapp.service.Calculator;
import com.example.finapp.service.Storage;
import com.example.finapp.util.NumberParser;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;



public class MainView {



    private boolean justCommittedByEnter = false;
    private final BorderPane root = new BorderPane();

    private final Storage storage = new Storage(Paths.get("."));
    private final AppState state = storage.loadOrCreate();

    // сохраняем только кнопкой
    private boolean dirty = false;

    private final DateTimeFormatter tsFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // manual fields
    private final EnumMap<FieldKey, TextField> inputs = new EnumMap<>(FieldKey.class);
    private final EnumMap<FieldKey, Label> timeLabels = new EnumMap<>(FieldKey.class);

    // results labels (cards)
    private final EnumMap<FieldKey, Label> resultValueLabels = new EnumMap<>(FieldKey.class);

    private final Label status = new Label();

    private Button calcBtn;

    // Enter order (LIMIT исключён — он не редактируется)
    private final List<FieldKey> enterOrder = List.of(
            FieldKey.NAL, FieldKey.DEPOZIT_P, FieldKey.DEPOZIT_B,
            FieldKey.Vklad_NOZI, FieldKey.Vklad_UMID, FieldKey.MELOCH,
            FieldKey.ELECTRICITY, FieldKey.INTERNET, FieldKey.PHONES, FieldKey.DEBT
    );

    public MainView() {
        // при старте просто пересчитываем формулы (прибыль НЕ трогаем)
        Calculator.recalcAll(state);


        buildUI();
        refreshAllFromState();
    }

    public Parent getRoot() {
        return root;
    }

    public boolean hasUnsavedChanges() {
        return dirty;
    }

    private void buildUI() {
        root.setPadding(new Insets(16));

        root.setTop(buildHeader());
        root.setCenter(buildDashboard());
        root.setBottom(buildFooter());

        applyLightDashboardStyle(root);
    }

    private Parent buildHeader() {
        VBox titleBox = new VBox(2);

        Label title = new Label("UTFS Учет Bee-Pay");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        Label promo = new Label("Реклама: наш сайт — utfs.uz");
        promo.setStyle("-fx-opacity: 0.75; -fx-font-size: 12px;");

        titleBox.getChildren().addAll(title, promo);

        calcBtn = new Button("ПОДСЧЁТ");
        calcBtn.setDisable(true); // ✅ сначала неактивна
        calcBtn.setOnAction(e -> doCalc());

        Button save = new Button("СОХРАНИТЬ");
        save.setOnAction(e -> {
            storage.save(state);
            dirty = false;
            status.setText("Сохранено в data.json");
            if (calcBtn != null) calcBtn.setDisable(true);
        });

        Button reset = new Button("RESET");
        reset.setOnAction(e -> doReset());

        Button newReport = new Button("НОВЫЙ ОТЧЕТ");
        newReport.setOnAction(e -> doNewReport());

        Label file = new Label("Файл: " + storage.getPath().toAbsolutePath());
        file.setStyle("-fx-opacity: 0.75;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox top = new HBox(12, titleBox, spacer, file, save,newReport,calcBtn, reset);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 12, 0));
        return top;
    }

    private Parent buildFooter() {
        status.setPadding(new Insets(12, 0, 0, 0));
        status.setStyle("-fx-opacity: 0.85;");
        return status;
    }

    private Parent buildDashboard() {
        VBox left = new VBox(14,
                sectionCard("Ввод", buildInputsGrid()),
                sectionCard("Расходы", buildExpensesGrid())
        );
        left.setFillWidth(true);

        VBox right = new VBox(14,
                sectionCard("Итоги", buildResultsCards())
        );
        right.setFillWidth(true);

        HBox main = new HBox(14, left, right);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        left.setPrefWidth(520);
        right.setPrefWidth(360);

        ScrollPane sp = new ScrollPane(main);
        sp.setFitToWidth(true);
        sp.setFitToHeight(true);
        sp.setPannable(true);

        return sp;
    }

    private Parent buildInputsGrid() {
        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(10);

        int r = 0;
        addManualRow(g, r++, FieldKey.NAL);
        addManualRow(g, r++, FieldKey.DEPOZIT_P);
        addManualRow(g, r++, FieldKey.DEPOZIT_B);
        addManualRow(g, r++, FieldKey.Vklad_NOZI);
        addManualRow(g, r++, FieldKey.Vklad_UMID);
        addManualRow(g, r++, FieldKey.MELOCH);

        setupColumns(g);
        return g;
    }

    private Parent buildExpensesGrid() {
        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(10);

        int r = 0;
        addManualRow(g, r++, FieldKey.ELECTRICITY);
        addManualRow(g, r++, FieldKey.INTERNET);
        addManualRow(g, r++, FieldKey.PHONES);
        addManualRow(g, r++, FieldKey.DEBT);

        // LIMIT внизу под расходами (не редактируется)
        addManualRow(g, r++, FieldKey.LIMIT_SUMM);

        setupColumns(g);
        return g;
    }

    private void setupColumns(GridPane g) {
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(160);

        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);

        ColumnConstraints c3 = new ColumnConstraints();
        c3.setMinWidth(170);

        g.getColumnConstraints().setAll(c1, c2, c3);
    }

    private void addManualRow(GridPane g, int row, FieldKey key) {
        Label name = new Label(key.displayName());

        TextField tf = new TextField();
        tf.setPromptText("0.00");
        tf.setAlignment(Pos.CENTER_RIGHT);
        tf.setPrefColumnCount(10);

        Label time = new Label("—");
        time.setStyle("-fx-opacity: 0.70; -fx-font-size: 11px;");
        time.setMinWidth(170);

        inputs.put(key, tf);
        timeLabels.put(key, time);

        // LIMIT: только авто, нельзя вручную
        if (key == FieldKey.LIMIT_SUMM) {
            name.setStyle("-fx-font-weight: 800; -fx-text-fill: #0a4da3;");
            tf.setEditable(false);
            tf.setFocusTraversable(false);
            tf.setStyle("""
                -fx-font-weight: 800;
                -fx-font-size: 14px;
                -fx-background-color: #eef4ff;
                -fx-border-color: #0a4da3;
                -fx-border-width: 2;
                -fx-border-radius: 12;
                -fx-background-radius: 12;
            """);
        } else {
            name.setStyle("-fx-font-weight: 600;");
        }

        // Enter commit (кроме LIMIT — он не коммитится)
        tf.setOnAction(e -> {
            if (commitField(key)) {
                focusNext(key);
            }
        });




        // коммит при потере фокуса (кроме LIMIT)
//        tf.focusedProperty().addListener((obs, was, is) -> {
//            if (was && !is) commitField(key);
//        });

        g.add(name, 0, row);
        g.add(tf, 1, row);
        g.add(time, 2, row);
    }

    private Parent buildResultsCards() {
        VBox box = new VBox(12);

        box.getChildren().add(cardRowBig(FieldKey.BEE_PAY, "Сумма Bee- Pay"));
        box.getChildren().add(cardRowBig(FieldKey.FACT_SUM, "Фактическая сумма"));
        box.getChildren().add(cardRowBig(FieldKey.LIMIT_SUMM, "LIMIT Summ"));

        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(12);

        g.add(cardSmall(FieldKey.SUM_EXPENSES, "Сумма всех расходов"), 0, 0);
        g.add(cardSmall(FieldKey.BANK_TAX, "Банковский налог"), 1, 0);

        g.add(cardSmall(FieldKey.NAL_MINUS_TAX, "Nal - Налог"), 0, 1);
        g.add(cardSmall(FieldKey.INVEST_SUM, "Инвестиционная сумма"), 1, 1);

        g.add(cardSmall(FieldKey.REAL_TURNOVER, "Реал сумма оборота"), 0, 2);
        g.add(cardSmall(FieldKey.SOF_PROFIT, "Sof Прибыль"), 1, 2);

        box.getChildren().add(g);

        // ✅ Тотал прибыль — только TOTAL_PROFIT
        box.getChildren().add(cardRowBig(FieldKey.TOTAL_PROFIT, "Тотал Прибыль"));

        return box;
    }

    private Parent cardRowBig(FieldKey key, String title) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(12));
        card.setStyle(cardStyle());

        Label t = new Label(title);
        t.setStyle("-fx-opacity: 0.85; -fx-font-weight: 700;");

        Label v = new Label("0.00");
        v.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 28));
        v.setAlignment(Pos.CENTER_RIGHT);
        v.setMaxWidth(Double.MAX_VALUE);

        resultValueLabels.put(key, v);
        card.getChildren().addAll(t, v);
        return card;
    }

    private Parent cardSmall(FieldKey key, String title) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(10));
        card.setStyle(cardStyle());

        Label t = new Label(title);
        t.setStyle("-fx-opacity: 0.80; -fx-font-weight: 700; -fx-font-size: 12px;");

        Label v = new Label("0.00");
        v.setFont(Font.font("System", FontWeight.BOLD, 16));
        v.setMaxWidth(Double.MAX_VALUE);
        v.setAlignment(Pos.CENTER_RIGHT);

        resultValueLabels.put(key, v);
        card.getChildren().addAll(t, v);
        return card;
    }

    private Parent sectionCard(String title, Parent content) {
        VBox wrap = new VBox(10);
        wrap.setPadding(new Insets(12));
        wrap.setStyle(sectionStyle());

        Label t = new Label(title);
        t.setFont(Font.font("System", FontWeight.BOLD, 14));
        t.setStyle("-fx-opacity: 0.95;");

        wrap.getChildren().addAll(t, content);
        return wrap;
    }

    private boolean commitField(FieldKey key) {
        if (key == FieldKey.LIMIT_SUMM) return false;

        TextField tf = inputs.get(key);
        if (tf == null) return false;

        BigDecimal val;
        try {
            val = NumberParser.normMoney(NumberParser.parseFlexible(tf.getText()));
        } catch (Exception ex) {
            markInvalid(tf, true);
            status.setText("Ошибка ввода: " + key.displayName() + " (пример: 1234.56 или 1234,56)");
            return false;
        }

        markInvalid(tf, false);

        state.values.put(key, val);
        state.timestamps.put(key, LocalDateTime.now());

        // форматируем красиво сразу в поле
        tf.setText(NumberParser.format(val));

        dirty = true;
        if (calcBtn != null) calcBtn.setDisable(false);

        status.setText("Введено (не посчитано): " + key.displayName() + ". Нажми ПОДСЧЁТ.");
        return true;
    }

    private void refreshAllFromState() {
        // обновляем ВСЕ поля ввода/расходов/лимит
        for (Map.Entry<FieldKey, TextField> e : inputs.entrySet()) {
            FieldKey k = e.getKey();
            TextField tf = e.getValue();
            tf.setText(NumberParser.format(state.values.getOrDefault(k, BigDecimal.ZERO)));

            Label tl = timeLabels.get(k);
            if (tl != null) {
                LocalDateTime t = state.timestamps.get(k);
                tl.setText(t == null ? "—" : tsFmt.format(t));
            }
        }

        // результаты
        for (Map.Entry<FieldKey, Label> e : resultValueLabels.entrySet()) {
            FieldKey k = e.getKey();
            Label label = e.getValue();
            BigDecimal v = state.values.getOrDefault(k, BigDecimal.ZERO);
            label.setText(NumberParser.format(v));

            if (k == FieldKey.BEE_PAY || k == FieldKey.SOF_PROFIT || k == FieldKey.TOTAL_PROFIT) {
                if (v.compareTo(BigDecimal.ZERO) < 0) label.setStyle("-fx-text-fill: #b00020;");
                else label.setStyle("-fx-text-fill: #0a7a2f;");
            }
        }
    }

    private void doReset() {
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Вы уверены, что хотите выполнить RESET?\nВсе данные и прибыль будут обнулены.",
                ButtonType.YES, ButtonType.NO
        );
        confirm.setTitle("Подтверждение RESET");
        confirm.setHeaderText("Внимание");

        var res = confirm.showAndWait();
        if (res.isEmpty() || res.get() == ButtonType.NO) return;

        if (calcBtn != null) calcBtn.setDisable(true);
        status.setText("RESET выполнен. Нажми ПОДСЧЁТ после ввода данных.");

        Calculator.reset(state, true);
        refreshAllFromState();

        dirty = true;
        if (calcBtn != null) calcBtn.setDisable(true);

        status.setText("RESET выполнен. Введи данные и нажми ПОДСЧЁТ.");

        TextField first = inputs.get(FieldKey.NAL);
        if (first != null) {
            first.requestFocus();
            first.selectAll();
        }
//        dirty = true; // сохранение только кнопкой
//        status.setText("RESET выполнен (не сохранено). Нажми СОХРАНИТЬ.");


    }

    private void focusNext(FieldKey current) {
        int idx = enterOrder.indexOf(current);
        if (idx < 0) return;

        int nextIdx = idx + 1;
        if (nextIdx >= enterOrder.size()) nextIdx = 0;

        FieldKey next = enterOrder.get(nextIdx);
        TextField tf = inputs.get(next);
        if (tf != null) {
            tf.requestFocus();
            tf.selectAll();
        }
    }

    private void markInvalid(TextField tf, boolean invalid) {
        if (invalid) {
            tf.setStyle("-fx-background-color: #ffecec; -fx-border-color: #b00020; -fx-border-radius: 10; -fx-background-radius: 10;");
        } else {
            // если это LIMIT — у него свой стиль, не трогаем
            // у обычных — сбрасываем
            tf.setStyle("");
        }
    }

    // ---- Styling ----

    private void applyLightDashboardStyle(Pane root) {
        root.setStyle("""
            -fx-background-color: #f5f6fa;
            -fx-font-size: 13px;
        """);
    }

    private String sectionStyle() {
        return """
            -fx-background-color: white;
            -fx-background-radius: 16;
            -fx-border-radius: 16;
            -fx-border-color: rgba(0,0,0,0.06);
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 14, 0, 0, 6);
        """;
    }

    private String cardStyle() {
        return """
            -fx-background-color: #ffffff;
            -fx-background-radius: 16;
            -fx-border-radius: 16;
            -fx-border-color: rgba(0,0,0,0.06);
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 12, 0, 0, 4);
        """;
    }

    // ---- Pulse animation ----
    private void pulse(Node node, String colorHex) {
        if (node == null) return;

        DropShadow glow = new DropShadow();
        glow.setRadius(18);
        glow.setSpread(0.22);
        glow.setColor(Color.web(colorHex));

        var oldEffect = node.getEffect();
        node.setEffect(glow);

        ScaleTransition up = new ScaleTransition(Duration.millis(140), node);
        up.setToX(1.05);
        up.setToY(1.05);

        ScaleTransition down = new ScaleTransition(Duration.millis(220), node);
        down.setToX(1.0);
        down.setToY(1.0);

        SequentialTransition seq = new SequentialTransition(up, down);
        seq.setOnFinished(e -> node.setEffect(oldEffect));
        seq.playFromStart();
    }
    private void doNewReport() {

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Создать новый отчет?\nТекущий отчет будет сохранен в архив.",
                ButtonType.YES, ButtonType.NO
        );

        confirm.setTitle("Новый отчет");
        confirm.setHeaderText("Подтверждение");

        var res = confirm.showAndWait();
        if (res.isEmpty() || res.get() == ButtonType.NO) return;

        // 🔹 1. Сохраняем текущий отчет в архив
        storage.saveArchive(state);

        // 🔹 2. Полный сброс состояния
        Calculator.reset(state, true);



        refreshAllFromState();

        dirty = false;
        status.setText("Создан новый отчет.");
    }
    private void doCalc() {
        BigDecimal oldLimit = state.values.getOrDefault(FieldKey.LIMIT_SUMM, BigDecimal.ZERO);
        BigDecimal oldTotal = state.values.getOrDefault(FieldKey.TOTAL_PROFIT, BigDecimal.ZERO);

        Calculator.recalcAll(state);
        Calculator.recalcProfit(state);

        BigDecimal newLimit = state.values.getOrDefault(FieldKey.LIMIT_SUMM, BigDecimal.ZERO);
        if (newLimit.compareTo(oldLimit) > 0) {
            pulse(inputs.get(FieldKey.LIMIT_SUMM), "#0a4da3");
            pulse(resultValueLabels.get(FieldKey.LIMIT_SUMM), "#0a4da3");
        }

        BigDecimal newTotal = state.values.getOrDefault(FieldKey.TOTAL_PROFIT, BigDecimal.ZERO);
        if (newTotal.compareTo(oldTotal) != 0) {
            String color = newTotal.compareTo(BigDecimal.ZERO) < 0 ? "#b00020" : "#0a7a2f";
            pulse(resultValueLabels.get(FieldKey.TOTAL_PROFIT), color);
        }

        refreshAllFromState();

        dirty = true;
        if (calcBtn != null) calcBtn.setDisable(true);

        status.setText("Подсчёт выполнен (не сохранено).");
    }
}