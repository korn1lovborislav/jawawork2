package kornilov_finance;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public abstract class TransactionAnalyzer {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MM-yyyy");

    public static double calculateTotalBalance(List<Transaction> transactions) {
        double balance = 0;
        for (Transaction t : transactions) balance += t.getAmount();
        return balance;
    }

    public static int countTransactionsByMonth(List<Transaction> transactions, String monthYear) {
        int count = 0;
        for (Transaction t : transactions) {
            LocalDate date = LocalDate.parse(t.getDate(), DATE_FORMATTER);
            if (date.format(MONTH_FORMATTER).equals(monthYear)) count++;
        }
        return count;
    }

    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .sorted(Comparator.comparingDouble(Transaction::getAmount))
                .limit(10)
                .collect(Collectors.toList());
    }

    public static Optional<Transaction> findLargestExpense(List<Transaction> transactions, String from, String to) {
        LocalDate start = LocalDate.parse(from, DATE_FORMATTER);
        LocalDate end = LocalDate.parse(to, DATE_FORMATTER);
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .filter(t -> {
                    LocalDate d = LocalDate.parse(t.getDate(), DATE_FORMATTER);
                    return !d.isBefore(start) && !d.isAfter(end);
                })
                .min(Comparator.comparingDouble(Transaction::getAmount));
    }

    public static Optional<Transaction> findSmallestExpense(List<Transaction> transactions, String from, String to) {
        LocalDate start = LocalDate.parse(from, DATE_FORMATTER);
        LocalDate end = LocalDate.parse(to, DATE_FORMATTER);
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .filter(t -> {
                    LocalDate d = LocalDate.parse(t.getDate(), DATE_FORMATTER);
                    return !d.isBefore(start) && !d.isAfter(end);
                })
                .max(Comparator.comparingDouble(Transaction::getAmount));
    }

    public static Map<String, Double> sumExpensesByCategory(List<Transaction> transactions) {
        Map<String, Double> sums = transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .collect(Collectors.groupingBy(Transaction::getDescription, Collectors.summingDouble(t -> Math.abs(t.getAmount()))));

        // LinkedHashMap зберігає порядок додавання: від найбільшої суми до найменшої
        Map<String, Double> sorted = new LinkedHashMap<>();
        sums.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    public static Map<String, Double> sumExpensesByMonth(List<Transaction> transactions) {
        // TreeMap з ключем YearMonth сортує місяці за часом (12-2023 перед 01-2024)
        Map<YearMonth, Double> sums = transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(LocalDate.parse(t.getDate(), DATE_FORMATTER)),
                        TreeMap::new,
                        Collectors.summingDouble(t -> Math.abs(t.getAmount()))));

        Map<String, Double> result = new LinkedHashMap<>();
        sums.forEach((month, sum) -> result.put(month.format(MONTH_FORMATTER), sum));
        return result;
    }
}