package ru.edu.pr04;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class OrderService {
    public Order createOrder(Employee employee) { return new Order(employee); }

    public void addRow(Order order, String row) {
        String[] parts = row.split(";", -1);
        if (parts.length != 4) throw new IllegalArgumentException("Ожидаются 4 поля");
        double price = new BigDecimal(parts[2].strip()).doubleValue();
        int quantity = Integer.parseInt(parts[3].strip());
        order.addProduct(new Product(parts[0], parts[1], price), quantity);
    }

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length == 0 ? "data/sample.csv" : args[0]);
        List<String> rows = Files.readAllLines(file);
        if (rows.isEmpty() || !rows.get(0).replace("\uFEFF", "").equals("productId;name;price;quantity"))
            throw new IllegalArgumentException("Неверный заголовок CSV");
        OrderService service = new OrderService();
        Order order = service.createOrder(new Employee("E01", "Сотрудник отдела закупок"));
        for (int i = 1; i < rows.size(); i++) {
            try {
                service.addRow(order, rows.get(i));
            } catch (IllegalArgumentException ex) {
                System.out.println("Строка " + (i + 1) + " пропущена — " + ex.getMessage());
            }
        }
        if (order.getItems().isEmpty()) {
            System.out.println("Нет корректных позиций. Заказ оставлен в DRAFT.");
            return;
        }
        order.confirm();
        for (OrderItem item : order.getItems())
            System.out.println(item.getProduct().getId() + " × " + item.getQuantity() + " = " + item.cost());
        System.out.println(order.getStatus() + " | Итого " + order.total());
    }
}
