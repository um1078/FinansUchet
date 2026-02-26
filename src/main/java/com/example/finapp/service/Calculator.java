package com.example.finapp.service;

import com.example.finapp.model.AppState;
import com.example.finapp.model.FieldKey;
import com.example.finapp.util.NumberParser;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Calculator {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.00426"); // 0.426%
    private static final int SCALE = 2;

    private Calculator() {}

    private static BigDecimal v(AppState st, FieldKey k) {
        return st.values.getOrDefault(k, BigDecimal.ZERO);
    }

    private static void set(AppState st, FieldKey k, BigDecimal val) {
        st.values.put(k, NumberParser.normMoney(val));
    }

    // ✅ Все формулы (без прибыли)
    public static void recalcAll(AppState st) {

        // Сумма всех расходов
        BigDecimal sumExpenses = v(st, FieldKey.ELECTRICITY)
                .add(v(st, FieldKey.INTERNET))
                .add(v(st, FieldKey.PHONES))
                .add(v(st, FieldKey.DEBT));
        set(st, FieldKey.SUM_EXPENSES, sumExpenses);

        // Налоги
        BigDecimal nal = v(st, FieldKey.NAL);
        BigDecimal bankTax = nal.multiply(TAX_RATE).setScale(SCALE, RoundingMode.HALF_UP);
        BigDecimal nalMinusTax = nal.subtract(bankTax).setScale(SCALE, RoundingMode.HALF_UP);

        set(st, FieldKey.BANK_TAX, bankTax);
        set(st, FieldKey.NAL_MINUS_TAX, nalMinusTax);

        // ✅ BeePay = (Nal - налог) + DepP + DepB + Meloch - ВкладНози - ВкладУмид - Расходы
        BigDecimal beePay = nalMinusTax
                .add(v(st, FieldKey.DEPOZIT_P))
                .add(v(st, FieldKey.DEPOZIT_B))
                .add(v(st, FieldKey.MELOCH))
                .subtract(v(st, FieldKey.Vklad_NOZI))
                .subtract(v(st, FieldKey.Vklad_UMID))
                .subtract(sumExpenses)
                .setScale(SCALE, RoundingMode.HALF_UP);

        set(st, FieldKey.BEE_PAY, beePay);
        set(st, FieldKey.REAL_TURNOVER, beePay);

        // Инвестиционная сумма
        BigDecimal invest = v(st, FieldKey.Vklad_NOZI).add(v(st, FieldKey.Vklad_UMID));
        set(st, FieldKey.INVEST_SUM, invest);

        // Фактическая сумма
        BigDecimal fact = invest.add(beePay).setScale(SCALE, RoundingMode.HALF_UP);
        set(st, FieldKey.FACT_SUM, fact);

        // LIMIT Summ (автоувеличение, вручную не редактируется)
        BigDecimal limit = v(st, FieldKey.LIMIT_SUMM);
        if (fact.compareTo(limit) > 0) {
            set(st, FieldKey.LIMIT_SUMM, fact);
        }
    }

    // ✅ Прибыль считается ТОЛЬКО по кнопке "ПОДСЧЁТ"
    // Первый подсчёт после RESET = база, Sof=0, Total=0
    public static void recalcProfit(AppState st) {
        BigDecimal currentBeePay = v(st, FieldKey.BEE_PAY);

        if (st.firstAfterReset) {
            st.previousBeePay = currentBeePay;
            st.totalProfit = BigDecimal.ZERO;

            set(st, FieldKey.SOF_PROFIT, BigDecimal.ZERO);
            set(st, FieldKey.TOTAL_PROFIT, BigDecimal.ZERO);

            st.firstAfterReset = false;
            return;
        }

        BigDecimal sof = currentBeePay.subtract(st.previousBeePay).setScale(SCALE, RoundingMode.HALF_UP);
        BigDecimal total = st.totalProfit.add(sof).setScale(SCALE, RoundingMode.HALF_UP);

        set(st, FieldKey.SOF_PROFIT, sof);
        set(st, FieldKey.TOTAL_PROFIT, total);

        st.previousBeePay = currentBeePay;
        st.totalProfit = total;
    }

    // ✅ RESET: обнуляем ручные поля, BeePay/итоги тоже в 0 сразу.
    // LIMIT_SUMM НЕ обнуляем (как ты просил).
    public static void reset(AppState st, boolean timestampsToNull) {

        FieldKey[] manual = new FieldKey[]{
                FieldKey.NAL, FieldKey.DEPOZIT_P, FieldKey.DEPOZIT_B,
                FieldKey.Vklad_NOZI, FieldKey.Vklad_UMID, FieldKey.MELOCH,
                FieldKey.ELECTRICITY, FieldKey.INTERNET, FieldKey.PHONES, FieldKey.DEBT
        };

        for (FieldKey k : manual) {
            set(st, k, BigDecimal.ZERO);
            if (timestampsToNull) st.timestamps.put(k, null);
        }

        // computed -> 0 сразу
        FieldKey[] computed = new FieldKey[]{
                FieldKey.SUM_EXPENSES,
                FieldKey.NAL_MINUS_TAX,
                FieldKey.BANK_TAX,
                FieldKey.BEE_PAY,
                FieldKey.REAL_TURNOVER,
                FieldKey.INVEST_SUM,
                FieldKey.FACT_SUM,
                FieldKey.SOF_PROFIT,
                FieldKey.TOTAL_PROFIT
        };

        for (FieldKey k : computed) {
            set(st, k, BigDecimal.ZERO);
            if (timestampsToNull) st.timestamps.put(k, null);
        }

        // сброс "истории" прибыли
        st.previousBeePay = BigDecimal.ZERO;
        st.totalProfit = BigDecimal.ZERO;
        st.firstAfterReset = true;
    }
}