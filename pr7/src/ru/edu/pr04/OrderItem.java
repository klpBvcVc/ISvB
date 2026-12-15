package ru.edu.pr04;

import java.math.BigDecimal;

public final class OrderItem {
    public static final int MAX_QUANTITY = 100;
    public static final int MERGE_LIMIT = 35;
    private final Product product;
    private int quantity;

    public OrderItem(Product product, int quantity) {
        if (product == null) throw new IllegalArgumentException("Товар не задан");
        this.product = product;
        setQuantity(quantity);
    }

    private void setQuantity(int value) {
        if (value < 1 || value > MAX_QUANTITY)
            throw new IllegalArgumentException("Количество вне диапазона 1–" + MAX_QUANTITY);
        quantity = value;
    }

    public void increase(int delta) {
        // Вычитание вместо сложения исключает переполнение на большом delta.
        if (delta < 1 || delta > MERGE_LIMIT - quantity)
            throw new IllegalArgumentException("При объединении допустимо от 1 до " + MERGE_LIMIT + " шт. в строке");
        setQuantity(quantity + delta);
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    BigDecimal cost() { return BigDecimal.valueOf(product.getPrice()).multiply(BigDecimal.valueOf(quantity)); }
    public double getLineTotal() { return cost().doubleValue(); }
}
