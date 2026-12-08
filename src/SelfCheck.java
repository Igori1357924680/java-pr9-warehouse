package ru.edu.pr06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SelfCheck {
    public static void main(String[] args) {
        System.out.println("--- ЗАПУСК UNIT-ТЕСТОВ (18 проверок) ---");
        runUnitTests();

        System.out.println("\n--- DATA-DRIVEN РЕЖИМ (чтение sample.csv) ---");
        runDataDrivenMode();

        System.out.println("\n--- ИНТЕРАКТИВНЫЙ РЕЖИМ ---");
        runInteractiveMode();
    }

    private static void runUnitTests() {
        int passed = 0;
        int total = 18;

        try {
            // 1-2: StockItem
            StockItem item1 = new StockItem("I-01", "Test", Category.COMPUTER, 10);
            if (item1.getQuantity() == 10) passed++;
            try { item1.decrease(15); } catch (IllegalArgumentException e) { passed++; }

            // 3-5: addItem
            Warehouse w = new Warehouse();
            w.addItem(item1);
            try { w.addItem(item1); } catch (IllegalArgumentException e) { passed++; } // дубликат
            try { w.addItem(null); } catch (IllegalArgumentException e) { passed++; } // null
            try { new StockItem("", "Test", Category.COMPUTER, 5); } catch (IllegalArgumentException e) { passed++; } // пустой code

            // 6-8: receive
            w.receive("I-01", 5);
            if (item1.getQuantity() == 15) passed++;
            try { w.receive("NONEXISTENT", 5); } catch (IllegalArgumentException e) { passed++; } // нет кода
            try { w.receive("I-01", -5); } catch (IllegalArgumentException e) { passed++; } // отрицательное

            // 9-11: issue
            w.issue("I-01", 5);
            if (item1.getQuantity() == 10) passed++;
            try { w.issue("NONEXISTENT", 5); } catch (IllegalArgumentException e) { passed++; }
            try { w.issue("I-01", 20); } catch (IllegalArgumentException e) { passed++; } // не хватает остатка

            // 12-14: findByCategory
            StockItem item2 = new StockItem("D-01", "Monitor", Category.DISPLAY, 5);
            w.addItem(item2);
            List<StockItem> comps = w.findByCategory(Category.COMPUTER);
            if (comps.size() == 1) passed++;
            List<StockItem> nets = w.findByCategory(Category.NETWORK);
            if (nets.isEmpty()) passed++;
            try { w.findByCategory(null); } catch (IllegalArgumentException e) { passed++; }

            // 15-17: totalsByCategory
            Map<Category, Integer> totals = w.totalsByCategory();
            if (totals.get(Category.COMPUTER) == 10) passed++;
            if (totals.get(Category.DISPLAY) == 5) passed++;
            if (totals.size() == 2) passed++;

            // 18: Вариант 1 (getLowStockItems)
            List<StockItem> lowStock = w.getLowStockItems(10);
            if (lowStock.size() == 2) passed++; // у обоих остаток <= 10

        } catch (Exception e) {
            System.out.println("FAIL: Непредвиденная ошибка " + e.getMessage());
        }

        System.out.println("Пройдено: " + passed + " из " + total);
    }

    private static void runDataDrivenMode() {
        Path path = Path.of("data/sample.csv");
        if (!Files.exists(path)) {
            System.out.println("Файл data/sample.csv не найден. Пропуск режима.");
            return;
        }

        Warehouse w = new Warehouse();
        try {
            List<String> lines = Files.readAllLines(path);
            for (int i = 1; i < lines.size(); i++) { // начинаем с 1, пропускаем заголовок
                String line = lines.get(i);
                if (line.isBlank()) continue;

                String[] parts = line.split(";");
                String code = parts[0];
                String name = parts[1];
                String catStr = parts[2];
                int qty = Integer.parseInt(parts[3]);
                String expected = parts.length > 4 ? parts[4] : "";

                try {
                    Category cat = Category.valueOf(catStr);
                    StockItem item = new StockItem(code, name, cat, qty);
                    w.addItem(item);
                    System.out.println("Добавлено: " + code + " | Ожидалось: " + expected);
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка при добавлении " + code + " | " + e.getMessage() + " | Ожидалось: " + expected);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
        }
    }

    private static void runInteractiveMode() {
        Scanner scanner = new Scanner(System.in);
        Warehouse w = new Warehouse();
        // Добавим пару тестовых данных
        w.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 10));

        System.out.println("Доступные команды: add, receive, issue, find, totals, lowstock, exit");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;

            String[] cmd = input.split(" ");
            try {
                switch (cmd[0].toLowerCase()) {
                    case "add":
                        // Пример: add TB-01 Tablet COMPUTER 5
                        w.addItem(new StockItem(cmd[1], cmd[2], Category.valueOf(cmd[3]), Integer.parseInt(cmd[4])));
                        System.out.println("Успешно добавлено.");
                        break;
                    case "receive":
                        // Пример: receive NB-01 5
                        w.receive(cmd[1], Integer.parseInt(cmd[2]));
                        System.out.println("Успешно принято.");
                        break;
                    case "issue":
                        // Пример: issue NB-01 2
                        w.issue(cmd[1], Integer.parseInt(cmd[2]));
                        System.out.println("Успешно выдано.");
                        break;
                    case "find":
                        // Пример: find COMPUTER
                        List<StockItem> items = w.findByCategory(Category.valueOf(cmd[1]));
                        for (StockItem item : items) System.out.println(item.getCode() + " - " + item.getQuantity());
                        break;
                    case "totals":
                        Map<Category, Integer> totals = w.totalsByCategory();
                        for (Map.Entry<Category, Integer> e : totals.entrySet()) {
                            System.out.println(e.getKey() + ": " + e.getValue());
                        }
                        break;
                    case "lowstock":
                        // Пример: lowstock 5
                        List<StockItem> low = w.getLowStockItems(Integer.parseInt(cmd[1]));
                        for (StockItem item : low) System.out.println("Низкий остаток: " + item.getCode() + " (" + item.getQuantity() + ")");
                        break;
                    case "exit":
                        System.out.println("Выход.");
                        return;
                    default:
                        System.out.println("Неизвестная команда.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка выполнения: " + e.getMessage());
            }
        }
    }
}