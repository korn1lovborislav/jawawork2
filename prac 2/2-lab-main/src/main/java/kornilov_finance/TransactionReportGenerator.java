package kornilov_finance;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class TransactionReportGenerator {
    public static final double DEFAULT_STAR_VALUE = 1000.0;

    public static void printBalanceReport(double totalBalance) {
        System.out.println("Загальний баланс: " + String.format("%.2f", totalBalance));
    }

    public static void printTransactionsCountByMonth(String monthYear, int count) {
        System.out.println("Кількість транзакцій за " + monthYear + ": " + count);
    }

    public static void printTopExpensesReport(List<Transaction> topExpenses) {
        System.out.println("10 найбільших витрат:");
        for (Transaction t : topExpenses) {
            System.out.println(t.getDescription() + ": " + t.getAmount());
        }
    }

    public static void printExpenseExtremesReport(String from, String to, Optional<Transaction> largest, Optional<Transaction> smallest) {
        System.out.println("Витрати за період " + from + " — " + to + ":");
        System.out.println("  Найбільша: " + (largest.map(t -> t.getDate() + " " + t.getDescription() + ": " + t.getAmount()).orElse("немає витрат")));
        System.out.println("  Найменша:  " + (smallest.map(t -> t.getDate() + " " + t.getDescription() + ": " + t.getAmount()).orElse("немає витрат")));
    }

    public static void printExpensesByCategoryChart(Map<String, Double> expenses, double starValue) {
        System.out.println("Сумарні витрати по категоріях (1 * = " + (int)starValue + " грн):");
        printChart(expenses, starValue);
    }

    public static void printExpensesByMonthChart(Map<String, Double> expenses, double starValue) {
        System.out.println("Сумарні витрати по місяцях (1 * = " + (int)starValue + " грн):");
        printChart(expenses, starValue);
    }

    private static void printChart(Map<String, Double> data, double starValue) {
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            System.out.printf("%-18s | %s %.2f%n", entry.getKey(), buildBar(entry.getValue(), starValue), entry.getValue());
        }
    }

    // рядок із зірочок: сума округлюється до найближчої зірочки, знак не враховується
    static String buildBar(double amount, double starValue) {
        return "*".repeat((int) Math.round(Math.abs(amount) / starValue));
    }
}