package kornilov_finance;

import kornilov_finance.source.DataSource;
import kornilov_finance.source.ResourceDataSource;
import kornilov_finance.source.UrlDataSource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public abstract class TransactionCSVReader {
    private static final String SEPARATOR = ",";

    public static List<Transaction> readTransactions(String filePath) {
        try {
            return readTransactions(new UrlDataSource(filePath));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static List<Transaction> readTransactions(DataSource source) {
        try {
            return parseTransactions(source.readLines());
        } catch (IOException e) {
            System.err.println("Не вдалося прочитати дані: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static List<Transaction> parseTransactions(List<String> lines) {
        List<Transaction> transactions = new ArrayList<>();
        for (String line : lines) {
            Transaction transaction = parseLine(line);
            if (transaction != null) {
                transactions.add(transaction);
            }
        }
        return transactions;
    }

    public static Transaction parseLine(String line) {
        if (line == null || line.isEmpty()) return null;
        String[] values = line.split(SEPARATOR, 3);
        if (values.length < 3) return null;
        try {
            return new Transaction(values[0].trim(), Double.parseDouble(values[1].trim()), values[2].trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}