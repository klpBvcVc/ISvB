package ru.edu.pr06;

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

    StockItem a = item("NB", 12);
    check("начальный остаток", a.getQuantity() == 12);
    reject("отрицательный остаток", bad, () -> item("X", -1));
    reject("пустой код", bad, () -> item(" ", 0));
    a.increase(5);
    check("приход", a.getQuantity() == 17);
    reject("нулевой приход", bad, () -> a.increase(0));
    a.decrease(5);
    check("расход", a.getQuantity() == 12);
    reject("перерасход", bad, () -> a.decrease(13));
    Warehouse w = new Warehouse();
    w.addItem(a);
    check("карточка", w.itemsCount() == 1);
    reject("дубль", bad, () -> w.addItem(a));
    reject("null", bad, () -> w.addItem(null));
    w.receive("NB", 5);
    check("журнал прихода", w.getMovements().size() == 1 && balance(w) == 17);
    w.issue("NB", 5);
    check(
        "журнал выдачи", w.getMovements().get(1).type() == MovementType.ISSUE && balance(w) == 12);
    reject("нет товара", bad, () -> w.receive("Z", 1));
    reject("выдача неизвестного", bad, () -> w.issue("Z", 1));
    reject("недостаточно", bad, () -> w.issue("NB", 13));
    check("ошибка без записи", w.getMovements().size() == 2);
    var copy = w.findByCategory(Category.COMPUTER);
    copy.get(0).decrease(1);
    copy.clear();
    check("копия", balance(w) == 12);
    check("нет категории", w.findByCategory(Category.NETWORK).isEmpty());
    w.addItem(new StockItem("MN", "Monitor", Category.DISPLAY, 7));
    w.addItem(new StockItem("KB", "Keys", Category.PERIPHERAL, 20));
    check(
        "сводка",
        w.totalsByCategory()
            .equals(Map.of(Category.COMPUTER, 12, Category.DISPLAY, 7, Category.PERIPHERAL, 20)));
    w.receive("NB", 1000);
    check("партия 1000", balance(w) == 1012);
    reject("приход 1001", bad, () -> w.receive("NB", 1001));
    reject("выдача 1001", bad, () -> w.issue("NB", 1001));
    w.issue("NB", 1000);
    check("выдача 1000", balance(w) == 12);
    w.receive("NB", 100);
    check("100 не крупная", Warehouse.addLargeMovements(w).size() == 2);
    w.receive("NB", 101);
    check("101 крупная", Warehouse.addLargeMovements(w).size() == 3);
  }

  static StockItem item(String id, int q) {
    return new StockItem(id, "Notebook", Category.COMPUTER, q);
  }

  static int balance(Warehouse w) {
    return w.totalsByCategory().get(Category.COMPUTER);
  }

  static StockItem parse(String[] p, int i) {
    return new StockItem(p[i], p[i + 1], Category.valueOf(p[i + 2]), Integer.parseInt(p[i + 3]));
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");
    Warehouse w = new Warehouse();
    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        String[] p = row.split("\\s+");
        switch (p[0]) {
          case "add" -> w.addItem(parse(p, 1));
          case "receive" -> w.receive(p[1], Integer.parseInt(p[2]));
          case "issue" -> w.issue(p[1], Integer.parseInt(p[2]));
          case "find" -> System.out.println(w.findByCategory(Category.valueOf(p[1])));
          case "large" -> System.out.println(Warehouse.addLargeMovements(w));
          case "totals" -> {}
          default -> throw new IllegalArgumentException("Неизвестная команда");
        }
        System.out.println(w.totalsByCategory());
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws Exception {
    Warehouse w = new Warehouse();
    int i = 0;
    for (String row : Files.readAllLines(path)) {
      if (++i == 1 || row.isBlank() || row.startsWith("#")) continue;
      String[] p = row.split(";", -1);
      String expected = p[p.length - 1];
      String actual;
      try {
        StockItem item = parse(p, 0);
        w.addItem(item);
        actual = "OK:qty=" + item.getQuantity();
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
