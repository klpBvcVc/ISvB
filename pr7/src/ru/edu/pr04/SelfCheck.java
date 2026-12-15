package ru.edu.pr04;

import java.util.List;

public final class SelfCheck {
    private static int passed;

    private static void check(String label, boolean ok) {
        if (!ok) throw new AssertionError(label);
        System.out.println("PASS " + label);
        passed++;
    }

    private static void expect(String label, Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            if (!type.isInstance(ex)) throw ex;
            check(label, true);
            return;
        }
        throw new AssertionError(label + " — ожидалось исключение " + type.getSimpleName());
    }

    public static void main(String[] args) {
        var bad = IllegalArgumentException.class;
        var state = IllegalStateException.class;
        OrderService service = new OrderService();
        Order order = service.createOrder(new Employee("E", "Сотрудник"));
        Product mouse = new Product("P1", "Mouse", 1000);
        check("цена товара", mouse.getPrice() == 1000);
        expect("пустой id", bad, () -> new Product(" ", "Mouse", 1));
        expect("нет названия", bad, () -> new Product("M", null, 1));
        expect("цена 0", bad, () -> new Product("M", "Mouse", 0));
        expect("цена NaN", bad, () -> new Product("M", "Mouse", Double.NaN));
        expect("нет сотрудника", bad, () -> new Order(null));
        expect("пустой заказ", state, order::confirm);
        expect("нулевое количество", bad, () -> order.addProduct(mouse, 0));
        expect("101 штука", bad, () -> order.addProduct(mouse, 101));
        order.addProduct(mouse, 100);
        check("новая строка из 100 штук", order.total() == 100000);
        order.removeProduct("P1");
        check("удаление по id", order.total() == 0);
        expect("повторное удаление", bad, () -> order.removeProduct("P1"));
        order.addProduct(mouse, 1);
        check("одна штука", order.total() == 1000);
        order.addProduct(new Product("P1", "Mouse", 1000), 34);
        check("1 + 34 в одной строке", order.getItems().size() == 1 && order.total() == 35000);
        expect("35 + 1", bad, () -> order.addProduct(mouse, 1));
        expect("смена цены", bad, () -> order.addProduct(new Product("P1", "Mouse", 2), 1));
        expect("отрицательная добавка", bad, () -> order.addProduct(mouse, -1));
        check("при ошибке сумма прежняя", order.total() == 35000);
        expect("неверное число", bad, () -> service.addRow(order, "K;Keys;abc;3"));
        service.addRow(order, "K;Keys;0.1;3");
        check("дробная цена", order.total() == 35000.3);
        order.confirm();
        check("подтверждение", order.getStatus() == OrderStatus.CONFIRMED);
        List<OrderItem> snapshot = order.getItems();
        expect("список нельзя очистить", UnsupportedOperationException.class, snapshot::clear);
        snapshot.get(1).increase(1);
        check("изменение копии не меняет заказ", order.getItems().get(1).getQuantity() == 3);
        expect("добавление после confirm", state, () -> order.addProduct(mouse, 1));
        expect("удаление после confirm", state, () -> order.removeProduct("P1"));
        expect("повторное подтверждение", state, order::confirm);
        System.out.println("Итого пройдено " + passed);
    }
}
