package ru.edu.pr04;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class SelfCheck {
  private static int passed;

  private static void check(String label, boolean ok) {
    if (!ok) throw new AssertionError("FAIL " + label);
    System.out.println("PASS " + label);
    passed++;
  }

  private static void reject(String label, Class<? extends Exception> type, Action action)
      throws Exception {
    try {
      action.run();
    } catch (Exception e) {
      if (!type.isInstance(e)) throw e;
      check(label, true);
      return;
    }
    throw new AssertionError("FAIL " + label + " / " + type.getSimpleName());
  }

  @FunctionalInterface
  interface Action {
    void run() throws Exception;
  }

  public static void main(String[] args) throws Exception {
    if (args.length > 0 && args[0].equals("--interactive")) {
      interactive();
      return;
    }
    test();
    data(args.length == 0 ? Path.of("data/sample.csv") : Path.of(args[0]));
    System.out.println("Пройдено проверок: " + passed);
  }

  private static void test() throws Exception {
    var bad = IllegalArgumentException.class;
    var state = IllegalStateException.class;

    Product a = new Product("P", "Mouse", 1000), b = new Product("B", "Keys", 250);
    check("цена", a.getPrice() == 1000);
    reject("id null", bad, () -> new Product(null, "Mouse", 1));
    reject("пустой id", bad, () -> new Product(" ", "Mouse", 1));
    reject("нет имени", bad, () -> new Product("A", null, 1));
    reject("нулевая цена", bad, () -> new Product("A", "X", 0));
    reject("отрицательная цена", bad, () -> new Product("A", "X", -1));
    reject("нет сотрудника", NullPointerException.class, () -> new Order(null));
    OrderItem item = new OrderItem(a, 2);
    check("строка", item.getLineTotal() == 2000);
    reject("0 штук", bad, () -> new OrderItem(a, 0));
    reject("101 штука", bad, () -> new OrderItem(a, 101));
    check("1 штука", new OrderItem(a, 1).getQuantity() == 1);
    check("100 штук", new OrderItem(a, 100).getQuantity() == 100);
    item.increase(3);
    check("2 + 3", item.getQuantity() == 5);
    Order order = create();
    reject("пустой заказ", state, order::confirm);
    order.addProduct(a, 1);
    order.addProduct(a, 2);
    check(
        "объединение", order.getItems().size() == 1 && order.getItems().get(0).getQuantity() == 3);
    order.addProduct(b, 2);
    check("два кода", order.getItems().size() == 2);
    check("сумма", order.total() == 3500);
    order.removeProduct("B");
    check("удаление", order.total() == 3000);
    order.confirm();
    check("подтверждение", order.getStatus() == OrderStatus.CONFIRMED);
    reject("после confirm", state, () -> order.addProduct(a, 1));
    reject("удаление после confirm", state, () -> order.removeProduct("P"));
    reject("повтор confirm", state, order::confirm);
    order.getItems().get(0).increase(1);
    check("копия", order.total() == 3000);
    reject("защита списка", UnsupportedOperationException.class, () -> order.getItems().clear());
    Order limit = create();
    limit.addProduct(a, 100);
    check("ровно 100000", limit.getStatus() == OrderStatus.DRAFT);
    limit.addProduct(b, 1);
    check("выше 100000", limit.getStatus() == OrderStatus.CONFIRMED);
    check("значение порога", Order.addAutoConfirmThreshold() == 100000);
    check("сравнение с порогом", limit.total() > Order.addAutoConfirmThreshold());
    Order merged = create();
    Product big = new Product("X", "X", 51000);
    merged.addProduct(big, 1);
    merged.addProduct(big, 1);
    check("подтверждение после слияния", merged.getStatus() == OrderStatus.CONFIRMED);
  }

  static Order create() {
    return new OrderService().createOrder(new Employee("E1", "Сотрудник"));
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");
    Order o = create();
    OrderService service = new OrderService();
    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        service.addRow(o, row);
        System.out.println(o.getItems().size() + " поз. / " + o.total() + " / " + o.getStatus());
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws Exception {
    Order o = create();
    OrderService service = new OrderService();
    int i = 0;
    for (String row : Files.readAllLines(path)) {
      if (++i == 1 || row.isBlank() || row.startsWith("#")) continue;
      String[] p = row.split(";", -1);
      String expected = p[p.length - 1];
      String actual;
      try {
        service.addRow(o, row);
        actual =
            "OK:qty="
                + o.getItems().stream()
                    .filter(x -> x.getProduct().getId().equals(p[0]))
                    .findFirst()
                    .orElseThrow()
                    .getQuantity();
      } catch (IllegalStateException ex) {
        actual = "ERROR:ISE";
      } catch (IllegalArgumentException | java.time.DateTimeException ex) {
        actual = "ERROR:IAE";
      }
      check("data/" + i + " " + actual, expected.equals(actual));
    }
    if (i < 2) throw new IllegalArgumentException("CSV пуст");
  }
}
