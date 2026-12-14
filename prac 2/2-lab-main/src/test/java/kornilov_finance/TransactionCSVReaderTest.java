package kornilov_finance;

import kornilov_finance.source.FileDataSource;
import kornilov_finance.source.ResourceDataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class TransactionCSVReaderTest {

    @Test
    public void testReadTransactionsFromFile(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("test.csv");
        Files.write(csv, List.of(
                "01-01-2024,1000.50,Зарплата",
                "02-01-2024,-250,Продукти",
                "03-01-2024,-99.99,Кафе"), StandardCharsets.UTF_8);

        List<Transaction> transactions = TransactionCSVReader.readTransactions(new FileDataSource(csv.toString()));

        Assertions.assertEquals(3, transactions.size(), "Мають бути прочитані всі рядки");
        Assertions.assertEquals(new Transaction("01-01-2024", 1000.50, "Зарплата"), transactions.get(0));
        Assertions.assertEquals(-250.0, transactions.get(1).getAmount());
        Assertions.assertEquals("Кафе", transactions.get(2).getDescription());
    }

    @Test
    public void testReadTransactionsFromMemorySource() {
        // Джерело даних — лямбда; це показує, що розбір не залежить від джерела
        List<Transaction> transactions = TransactionCSVReader.readTransactions(
                () -> List.of("05-03-2024,-15000,Подорожі"));

        Assertions.assertEquals(1, transactions.size());
        Assertions.assertEquals("05-03-2024", transactions.get(0).getDate());
    }

    @Test
    public void testInvalidLinesAreSkipped() {
        List<Transaction> transactions = TransactionCSVReader.parseTransactions(List.of(
                "﻿date,amount,description", // заголовок з BOM
                "",
                "01-01-2024,abc,Помилка",
                "01-01-2024,-10",
                "02-01-2024,-10,Кава"));

        Assertions.assertEquals(1, transactions.size(), "Некоректні рядки мають пропускатися");
        Assertions.assertEquals("Кава", transactions.get(0).getDescription());
    }

    @Test
    public void testDescriptionWithComma() {
        Transaction t = TransactionCSVReader.parseLine("01-01-2024,-10,Кава, круасан");

        Assertions.assertNotNull(t);
        Assertions.assertEquals("Кава, круасан", t.getDescription());
    }

    @Test
    public void testUnavailableSourceReturnsEmptyList() {
        List<Transaction> transactions = TransactionCSVReader.readTransactions(new ResourceDataSource("missing.csv"));

        Assertions.assertTrue(transactions.isEmpty());
    }

    @Test
    public void testReadBundledCsv() {
        List<Transaction> transactions = TransactionCSVReader.readTransactions(new ResourceDataSource("pr2.csv"));

        Assertions.assertFalse(transactions.isEmpty(), "Локальна копія pr2.csv має читатися");
    }
}
