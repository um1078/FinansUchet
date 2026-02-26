package com.example.finapp.model;

import javafx.beans.property.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FieldRow {
    private final FieldKey key;
    private final StringProperty name = new SimpleStringProperty();
    private final ObjectProperty<BigDecimal> value = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final ObjectProperty<LocalDateTime> timestamp = new SimpleObjectProperty<>(null);
    private final BooleanProperty editable = new SimpleBooleanProperty(false);
    private final BooleanProperty calculated = new SimpleBooleanProperty(false);

    public FieldRow(FieldKey key, boolean editable, boolean calculated) {
        this.key = key;
        this.name.set(key.displayName());
        this.editable.set(editable);
        this.calculated.set(calculated);
    }

    public FieldKey getKey() { return key; }

    public StringProperty nameProperty() { return name; }

    public ObjectProperty<BigDecimal> valueProperty() { return value; }
    public BigDecimal getValue() { return value.get(); }
    public void setValue(BigDecimal v) { value.set(v); }

    public ObjectProperty<LocalDateTime> timestampProperty() { return timestamp; }
    public LocalDateTime getTimestamp() { return timestamp.get(); }
    public void setTimestamp(LocalDateTime t) { timestamp.set(t); }

    public BooleanProperty editableProperty() { return editable; }
    public boolean isEditable() { return editable.get(); }

    public BooleanProperty calculatedProperty() { return calculated; }
    public boolean isCalculated() { return calculated.get(); }
}
