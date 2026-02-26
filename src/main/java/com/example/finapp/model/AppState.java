package com.example.finapp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

public class AppState {

    public boolean firstAfterReset = true;
    // All visible fields (manual + calculated)
    public Map<FieldKey, BigDecimal> values = new EnumMap<>(FieldKey.class);
    public Map<FieldKey, LocalDateTime> timestamps = new EnumMap<>(FieldKey.class);

    // For profit logic persistence
    public BigDecimal previousBeePay = BigDecimal.ZERO;
    public BigDecimal totalProfit = BigDecimal.ZERO;


    public AppState() {
        for (FieldKey k : FieldKey.values()) {
            values.put(k, BigDecimal.ZERO);
            timestamps.put(k, null);
        }
    }
}
