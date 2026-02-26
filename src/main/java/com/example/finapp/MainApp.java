package com.example.finapp;

import com.example.finapp.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        MainView view = new MainView();

        Scene scene = new Scene(view.getRoot(), 900, 680);
        stage.setTitle("UTFS Учет Bee-Pay");
        stage.setScene(scene);

        // Предупреждение при закрытии
        stage.setOnCloseRequest(e -> {
            if (view.hasUnsavedChanges()) {

                Alert alert = new Alert(
                        Alert.AlertType.CONFIRMATION,
                        "Есть несохранённые изменения.\nЗакрыть без сохранения?",
                        ButtonType.YES,
                        ButtonType.NO
                );

                alert.setHeaderText("Внимание");
                alert.setTitle("Несохранённые данные");

                var result = alert.showAndWait();
                if (result.isEmpty() || result.get() == ButtonType.NO) {
                    e.consume(); // отменяем закрытие
                }
            }
        });

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}