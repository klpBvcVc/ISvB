package ru.edu.pr11;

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

    check("79.99", bonus(100000, 79.99, 4, 2) == 5000);
    check("80.00", bonus(100000, 80, 4, 2) == 15000);
    check("KPI 0", bonus(100000, 0, 4, 0) == 5000);
    check("KPI 100", bonus(100000, 100, 4, 0) == 15000);
    check("рейтинг 5", bonus(100000, 80, 5, 2) == 20000);
    check("стаж 6", bonus(100000, 80, 4, 6) == 17000);
    check("стаж 5", bonus(100000, 80, 4, 5) == 15000);
    check("композиция", bonus(100000, 80, 5, 6) == 22000);
    reject("оклад", bad, () -> bonus(-1, 80, 4, 1));
    reject("KPI ниже 0", bad, () -> bonus(1, -1, 4, 1));
    reject("KPI выше 100", bad, () -> bonus(1, 101, 4, 1));
    reject("низкий рейтинг", bad, () -> bonus(1, 80, 0, 1));
    reject("высокий рейтинг", bad, () -> bonus(1, 80, 6, 1));
    reject("стаж", bad, () -> bonus(1, 80, 4, -1));
    check("нулевой оклад", bonus(0, 80, 4, 1) == 0);
    check("рейтинг 1", bonus(100000, 80, 1, 1) == 15000);
    reject("NaN", bad, () -> bonus(Double.NaN, 80, 4, 1));
    reject("бесконечность", bad, () -> bonus(1, Double.POSITIVE_INFINITY, 4, 1));
    check("перед лимитом", bonus(249995, 80, 5, 1) == 49999);
    check("на лимите", bonus(250000, 80, 5, 1) == 50000);
    check("выше лимита", bonus(300000, 80, 5, 6) == 50000);
    addCompositionTest();
  }

  static double bonus(double salary, double kpi, int rating, int years) {
    return new BonusCalculator().calculate(new EmployeePerformance(salary, kpi, rating, years));
  }

  static double parse(String[] p) {
    return bonus(
        Double.parseDouble(p[0]),
        Double.parseDouble(p[1]),
        Integer.parseInt(p[2]),
        Integer.parseInt(p[3]));
  }

  static void addCompositionTest() {
    check("5 + 5 + 2", bonus(100000, 70, 5, 6) == 12000);
    check("15 + 5 + 2", bonus(100000, 80, 5, 6) == 22000);
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");

    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        if (row.contains(";")) System.out.println(parse(row.split(";", -1)));
        else data(Path.of(row));
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws Exception {

    int i = 0;
    for (String row : Files.readAllLines(path)) {
      if (++i == 1 || row.isBlank() || row.startsWith("#")) continue;
      String[] p = row.split(";", -1);
      String expected = p[p.length - 1];
      String actual;
      try {
        actual = String.valueOf(parse(p));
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
