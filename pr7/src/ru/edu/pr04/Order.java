package ru.edu.pr04;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Order {
    private final Employee employee;
    private final Map<String, OrderItem> items = new LinkedHashMap<>();
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(Employee employee) {
        if (employee == null) throw new IllegalArgumentException("Не указан сотрудник");
        this.employee = employee;
    }

    private void requireDraft() {
        if (status != OrderStatus.DRAFT)
            throw new IllegalStateException("Заказ уже подтверждён");
    }

    public void addProduct(Product product, int quantity) {
        requireDraft();
        OrderItem incoming = new OrderItem(product, quantity);
        OrderItem current = items.get(product.getId());
        if (current == null) {
            items.put(product.getId(), incoming);
            return;
        }
        Product previous = current.getProduct();
        if (!previous.getName().equals(product.getName()) || previous.getPrice() != product.getPrice())
            throw new IllegalArgumentException("Один код соответствует разным товарам");
        current.increase(quantity);
    }

    public void removeProduct(String productId) {
        requireDraft();
        if (productId == null || items.remove(productId.strip()) == null)
            throw new IllegalArgumentException("Такого товара нет в заказе");
    }

    public double total() {
        return items.values().stream().map(OrderItem::cost)
                .reduce(BigDecimal.ZERO, BigDecimal::add).doubleValue();
    }

    public void confirm() {
        requireDraft();
        if (items.isEmpty()) throw new IllegalStateException("Заказ пуст");
        status = OrderStatus.CONFIRMED;
    }

    public List<OrderItem> getItems() {
        // Копируем и позиции, поскольку у OrderItem есть изменяющий метод increase.
        return items.values().stream()
                .map(item -> new OrderItem(item.getProduct(), item.getQuantity())).toList();
    }

    public Employee getEmployee() { return employee; }
    public OrderStatus getStatus() { return status; }
}
