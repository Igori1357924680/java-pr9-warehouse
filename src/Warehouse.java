package ru.edu.pr06;

import java.util.*;

public class Warehouse {
    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    // TODO 3
    public void addItem(StockItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        if (items.containsKey(item.getCode())) {
            throw new IllegalArgumentException("Item with code " + item.getCode() + " already exists");
        }
        items.put(item.getCode(), item);
    }

    // TODO 4
    public void receive(String code, int q) {
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException("Item with code " + code + " not found");
        }
        item.increase(q);
        movements.add(new StockMovement(code, MovementType.RECEIVE, q));
    }

    // TODO 5
    public void issue(String code, int q) {
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException("Item with code " + code + " not found");
        }
        item.decrease(q); // Внутри decrease уже проверяется, что остаток не уйдет в минус
        movements.add(new StockMovement(code, MovementType.ISSUE, q));
    }

    // TODO 6
    public List<StockItem> findByCategory(Category c) {
        // Добавляем проверку на null
        if (c == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }

        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getCategory() == c) {
                result.add(item);
            }
        }
        return result;
    }

    // TODO 7
    public Map<Category, Integer> totalsByCategory() {
        Map<Category, Integer> totals = new HashMap<>();
        for (StockItem item : items.values()) {
            Category cat = item.getCategory();
            int qty = item.getQuantity();
            if (totals.containsKey(cat)) {
                totals.put(cat, totals.get(cat) + qty);
            } else {
                totals.put(cat, qty);
            }
        }
        return totals;
    }
    // Часть Б варианта 1: поиск позиций с низким остатком
    public List<StockItem> getLowStockItems(int threshold) {
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getQuantity() <= threshold) {
                result.add(item);
            }
        }
        return result;
    }
}
