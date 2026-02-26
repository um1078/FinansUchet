package com.example.finapp.model;

public enum FieldKey {
    // Manual inputs
    NAL("Nal"),
    DEPOZIT_P("DepozitP"),
    DEPOZIT_B("DepozitB"),
    Vklad_NOZI("Вклад Нози"),
    Vklad_UMID("Вклад Умид"),
    MELOCH("Meloch"),

    // Expenses (manual)
    ELECTRICITY("Электричество"),
    INTERNET("за Интернет"),
    PHONES("за Телефоны"),
    DEBT("Долг"),

    // Parameter (manual, but auto-updatable)
    LIMIT_SUMM("LIMIT Summ"),

    // Calculated (read-only)
    SUM_EXPENSES("Сумма Всех Расходов"),
    NAL_MINUS_TAX("Nal - Налог"),
    BANK_TAX("Банковский налог"),
    BEE_PAY("Сумма Bee- Pay"),
    REAL_TURNOVER("Реал сумма Оборота"),
    INVEST_SUM("Инвестиционняая сумма"),
    FACT_SUM("Фактическая сумма"),
    SOF_PROFIT("Sof Прибыль"),
    TOTAL_PROFIT("Тотал Прибыль");

    private final String displayName;

    FieldKey(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
