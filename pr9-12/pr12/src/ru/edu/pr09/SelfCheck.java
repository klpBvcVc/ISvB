package ru.edu.pr09;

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

    var a = new SalesAnalyticsService();
    Sale s1 = new Sale("S1", "Ivanov", "Moscow", 150000),
        s2 = new Sale("S2", "Petrova", "SPb", 92000),
        s3 = new Sale("S3", "Ivanov", "Moscow", 240000),
        s4 = new Sale("S4", "Lee", "Kazan", 45000);
    List<Sale> rows = new ArrayList<>(List.of(s1, s2, s3, s4));
    var saved = List.copyOf(rows);
    check("первые три", a.topSales(rows, 50000, 3).equals(List.of(s3, s1, s2)));
    check("нет продаж", a.topSales(List.of(), 2).isEmpty());
    check("все ниже порога", a.topSales(rows, 300000, 4).isEmpty());
    check("лимит 2", a.topSales(rows, 0, 2).size() == 2);
    check("список прежний", rows.equals(saved));
    check("максимум", a.maxSale(rows).orElseThrow().equals(s3));
    check("нет максимума", a.maxSale(List.of()).isEmpty());
    check("единственная", a.maxSale(List.of(s2)).orElseThrow().equals(s2));
    check(
        "агрегация",
        a.totalsByManager(rows).get("Ivanov") == 390000 && a.totalsByManager(rows).size() == 3);
    check("пустая сводка", a.totalsByManager(List.of()).isEmpty());
    check("один менеджер", a.totalsByManager(List.of(s1, s3)).size() == 1);
    check("среднее", a.averageByRegion(rows, "Moscow") == 195000);
    check("нет региона", a.averageByRegion(rows, "N") == 0);
    check("нет данных", a.averageByRegion(List.of(), "Moscow") == 0);
    check("первый максимум", a.topSales(rows, 0, 1).get(0) == s3);
    Sale equal = new Sale("S5", "A", "Kazan", 150000);
    check("имя при равенстве", a.topSales(List.of(s1, equal), 2).get(0) == equal);
    check("независимая выборка", a.topSales(rows, 0, 4) != rows);
    check("нулевой лимит", a.topSales(rows, 0, 0).isEmpty());
    check("включая 150000", a.topSales(rows, 4).equals(List.of(s3, s1)));
    check("ниже границы", a.topSales(List.of(new Sale("S", "A", "B", 149999.99)), 1).isEmpty());
    check("диапазон", a.salesInAmountRange(rows, 92000, 150000).equals(List.of(s1, s2)));
    check("равные границы", a.salesInAmountRange(rows, 150000, 150000).equals(List.of(s1)));
    check("промежуток без сделок", a.salesInAmountRange(rows, 1, 10).isEmpty());
  }

  static Sale parse(String[] p) {
    double amount = Double.parseDouble(p[3]);
    if (amount < 0 || !Double.isFinite(amount)) throw new IllegalArgumentException("Сумма");
    return new Sale(p[0], p[1], p[2], amount);
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");
    var a = new SalesAnalyticsService();
    List<Sale> sales = new ArrayList<>();
    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        String[] p = row.split(";", -1);
        switch (p[0]) {
          case "top" -> System.out.println(a.topSales(sales, Integer.parseInt(p[1])));
          case "max" -> System.out.println(a.maxSale(sales));
          case "totals" -> System.out.println(a.totalsByManager(sales));
          case "avg" -> System.out.println(a.averageByRegion(sales, p[1]));
          case "range" ->
              System.out.println(
                  a.salesInAmountRange(sales, Double.parseDouble(p[1]), Double.parseDouble(p[2])));
          default -> {
            sales.add(parse(p));
            System.out.println(sales.size());
          }
        }
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws Exception {
    var a = new SalesAnalyticsService();
    List<Sale> sales = new ArrayList<>();
    int i = 0;
    for (String row : Files.readAllLines(path)) {
      if (++i == 1 || row.isBlank() || row.startsWith("#")) continue;
      String[] p = row.split(";", -1);
      String expected = p[p.length - 1];
      String actual;
      try {
        Sale sale = parse(p);
        sales.add(sale);
        actual = a.topSales(List.of(sale), 1).isEmpty() ? "SMALL" : "LARGE";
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
