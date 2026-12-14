package kornilov_finance;

import kornilov_finance.source.ResourceDataSource;
import java.util.List;

public class Main {
    private static final String FILE_PATH = "https://informer.com.ua/dut/java/pr2.csv";
    private static final String LOCAL_COPY = "pr2.csv";

    public static void main(String[] args) {
        List<Transaction> transactions = TransactionCSVReader.readTransactions(FILE_PATH);
        if (transactions.isEmpty()) {
            System.out.println("Дані за URL недоступні, використовується локальна копія " + LOCAL_COPY);
            transactions = TransactionCSVReader.readTransactions(new ResourceDataSource(LOCAL_COPY));
        }

        System.out.println("=== Транзакції (" + transactions.size() + ") ===");
        for (Transaction t : transactions) {
            System.out.println(t);
        }
        System.out.println();

        double totalBalance = TransactionAnalyzer.calculateTotalBalance(transactions);
        TransactionReportGenerator.printBalanceReport(totalBalance);

        String monthYear = "01-2024";
        int transactionsCount = TransactionAnalyzer.countTransactionsByMonth(transactions, monthYear);
        TransactionReportGenerator.printTransactionsCountByMonth(monthYear, transactionsCount);
        System.out.println();

        List<Transaction> topExpenses = TransactionAnalyzer.findTopExpenses(transactions);
        TransactionReportGenerator.printTopExpensesReport(topExpenses);
        System.out.println();

        String from = "01-01-2024";
        String to = "31-01-2024";
        TransactionReportGenerator.printExpenseExtremesReport(from, to,
                TransactionAnalyzer.findLargestExpense(transactions, from, to),
                TransactionAnalyzer.findSmallestExpense(transactions, from, to));
        System.out.println();

        TransactionReportGenerator.printExpensesByCategoryChart(
                TransactionAnalyzer.sumExpensesByCategory(transactions),
                TransactionReportGenerator.DEFAULT_STAR_VALUE);
        System.out.println();

        TransactionReportGenerator.printExpensesByMonthChart(
                TransactionAnalyzer.sumExpensesByMonth(transactions),
                TransactionReportGenerator.DEFAULT_STAR_VALUE);
    }
}