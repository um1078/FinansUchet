package com.example.finapp.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class NumberParser {

    private static final DecimalFormat formatter;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(' ');   // пробел между разрядами
        symbols.setDecimalSeparator('.');    // точка

        // "#,##0.##" -> покажет 2 знака только если они нужны
        formatter = new DecimalFormat("#,##0.##", symbols);
        formatter.setGroupingUsed(true);
        formatter.setMaximumFractionDigits(2);
        formatter.setMinimumFractionDigits(0);
    }

    private NumberParser() {}

    public static BigDecimal parseFlexible(String raw) {
        if (raw == null) return BigDecimal.ZERO;
        String s = raw.trim();
        if (s.isEmpty()) return BigDecimal.ZERO;

        // убираем пробелы-разделители тысяч
        s = s.replace(" ", "");
        // разрешаем запятую
        s = s.replace(",", ".");
        return new BigDecimal(s);
    }

    public static BigDecimal normMoney(BigDecimal v) {
        if (v == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    public static String format(BigDecimal v) {
        if (v == null) return "0";
        return formatter.format(normMoney(v));
    }
}