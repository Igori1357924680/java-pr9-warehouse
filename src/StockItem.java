package ru.edu.pr06;

import java.util.Objects;

public class StockItem {
    private final String code;
    private final String name;
    private final Category category;
    private int quantity;

    public StockItem(String code, String name, Category category, int quantity) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Code cannot be null or blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be null or blank");
        if (category == null) throw new IllegalArgumentException("Category cannot be null");
        if (quantity < 0) throw new IllegalArgumentException("Quantity cannot be negative");

        this.code = code;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
    }

    // TODO 1
    public void increase(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException("Quantity to increase must be > 0");
        }
        this.quantity += q;
    }

    // TODO 2
    public void decrease(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException("Quantity to decrease must be > 0");
        }
        if (this.quantity - q < 0) {
            throw new IllegalArgumentException("Not enough stock to decrease");
        }
        this.quantity -= q;
    }

    public String getCode() { return code; }
    public Category getCategory() { return category; }
    public int getQuantity() { return quantity; }

    // Переопределяем equals и hashCode по полю code (важно для Map и Set)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockItem stockItem = (StockItem) o;
        return Objects.equals(code, stockItem.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}