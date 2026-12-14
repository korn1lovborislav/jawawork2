package kornilov_finance;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class TransactionAnalyzerTest {

    @Test
    public void testCalculateTotalBalance() {
        // Створення тестових даних
        Transaction transaction1 = new Transaction("01-01-2023", 100.0, "Дохід");
        Transaction transaction2 = new Transaction("02-01-2023", -50.0, "Витрата");
        Transaction transaction3 = new Transaction("03-01-2023", 150.0, "Дохід");
        List<Transaction> transactions = Arrays.asList(transaction1, transaction2, transaction3);

        // Виклик статичного методу, який потрібно протестувати
        double result = TransactionAnalyzer.calculateTotalBalance(transactions);

        // Перевірка результату
        Assertions.assertEquals(200.0, result, "Розрахунок загального балансу неправильний");
    }

    @Test
    public void testCountTransactionsByMonth() {
        // Підготовка тестових даних
        Transaction transaction1 = new Transaction("01-02-2023", 50.0, "Дохід");
        Transaction transaction2 = new Transaction("15-02-2023", -20.0, "Витрата");
        Transaction transaction3 = new Transaction("05-03-2023", 100.0, "Дохід");
        List<Transaction> transactions = Arrays.asList(transaction1, transaction2, transaction3);

        int countFeb = TransactionAnalyzer.countTransactionsByMonth(transactions, "02-2023");
        int countMar = TransactionAnalyzer.countTransactionsByMonth(transactions, "03-2023");

        // Перевірка результатів
        Assertions.assertEquals(2, countFeb, "Кількість транзакцій за лютий неправильна");
        Assertions.assertEquals(1, countMar, "Кількість транзакцій за березень неправильна");
    }

    @Test
    public void testFindTopExpenses() {
        List<Transaction> transactions = new ArrayList<>();
        // 12 витрат від -10 до -120 та кілька доходів
        for (int i = 1; i <= 12; i++) {
            transactions.add(new Transaction("01-01-2024", -10.0 * i, "Витрата " + i));
        }
        transactions.add(new Transaction("02-01-2024", 5000.0, "Зарплата"));
        transactions.add(new Transaction("03-01-2024", 300.0, "Повернення"));

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(transactions);

        Assertions.assertEquals(10, top.size(), "Має повертатися рівно 10 витрат");
        Assertions.assertEquals(-120.0, top.get(0).getAmount(), "Першою має бути найбільша витрата");
        Assertions.assertEquals(-30.0, top.get(9).getAmount(), "Останньою має бути 10-та за величиною витрата");
        Assertions.assertTrue(top.stream().allMatch(t -> t.getAmount() < 0), "До списку мають потрапляти лише витрати");
        for (int i = 1; i < top.size(); i++) {
            Assertions.assertTrue(top.get(i - 1).getAmount() <= top.get(i).getAmount(),
                    "Витрати мають бути відсортовані від найбільшої до найменшої");
        }
    }

    @Test
    public void testFindTopExpensesWhenLessThanTen() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("01-01-2024", -100.0, "A"),
                new Transaction("02-01-2024", 200.0, "Дохід"),
                new Transaction("03-01-2024", -300.0, "B"));

        List<Transaction> top = TransactionAnalyzer.findTopExpenses(transactions);

        Assertions.assertEquals(2, top.size());
        Assertions.assertEquals("B", top.get(0).getDescription());
    }

    @Test
    public void testFindLargestAndSmallestExpenseInPeriod() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("31-12-2023", -9000.0, "Поза періодом"),
                new Transaction("05-01-2024", -500.0, "Продукти"),
                new Transaction("10-01-2024", -2500.0, "Техніка"),
                new Transaction("15-01-2024", 10000.0, "Зарплата"),
                new Transaction("31-01-2024", -50.0, "Кава"),
                new Transaction("01-02-2024", -7000.0, "Поза періодом"));

        Optional<Transaction> largest = TransactionAnalyzer.findLargestExpense(transactions, "01-01-2024", "31-01-2024");
        Optional<Transaction> smallest = TransactionAnalyzer.findSmallestExpense(transactions, "01-01-2024", "31-01-2024");

        Assertions.assertEquals("Техніка", largest.orElseThrow().getDescription());
        Assertions.assertEquals("Кава", smallest.orElseThrow().getDescription(), "Межі періоду мають враховуватися");
    }

    @Test
    public void testExpenseExtremesWhenNoExpensesInPeriod() {
        List<Transaction> transactions = List.of(new Transaction("15-01-2024", 100.0, "Дохід"));

        Assertions.assertTrue(TransactionAnalyzer.findLargestExpense(transactions, "01-01-2024", "31-01-2024").isEmpty());
        Assertions.assertTrue(TransactionAnalyzer.findSmallestExpense(transactions, "01-01-2024", "31-01-2024").isEmpty());
    }

    @Test
    public void testSumExpensesByCategory() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("01-01-2024", -1000.0, "Продукти"),
                new Transaction("02-01-2024", -500.0, "Продукти"),
                new Transaction("03-01-2024", -3000.0, "Техніка"),
                new Transaction("04-01-2024", 20000.0, "Зарплата"));

        Map<String, Double> sums = TransactionAnalyzer.sumExpensesByCategory(transactions);

        Assertions.assertEquals(2, sums.size(), "Доходи не мають потрапляти у витрати");
        Assertions.assertEquals(1500.0, sums.get("Продукти"));
        Assertions.assertEquals(3000.0, sums.get("Техніка"));
        Assertions.assertEquals("Техніка", sums.keySet().iterator().next(), "Категорії мають бути відсортовані за спаданням");
    }

    @Test
    public void testSumExpensesByMonth() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("10-02-2024", -200.0, "A"),
                new Transaction("15-12-2023", -100.0, "B"),
                new Transaction("20-02-2024", -300.0, "C"),
                new Transaction("21-02-2024", 1000.0, "Дохід"));

        Map<String, Double> sums = TransactionAnalyzer.sumExpensesByMonth(transactions);

        Assertions.assertEquals(List.of("12-2023", "02-2024"), List.copyOf(sums.keySet()), "Місяці мають іти в хронологічному порядку");
        Assertions.assertEquals(100.0, sums.get("12-2023"));
        Assertions.assertEquals(500.0, sums.get("02-2024"));
    }
}
