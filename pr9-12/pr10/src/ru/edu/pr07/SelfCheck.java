package ru.edu.pr07;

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

    var factory = new DeliveryPolicyFactory();
    var service = new DeliveryService(factory);
    var p = factory.get(DeliveryType.PICKUP);
    var s = factory.get(DeliveryType.STANDARD);
    var e = factory.get(DeliveryType.EXPRESS);
    var a = req("STANDARD", 12, 4.5);
    var b = req("EXPRESS", 5, 1.2);
    check("самовывоз доступен", p.supports(a));
    check("самовывоз бесплатен", p.calculateCost(a) == 0);
    check("обычная 15 кг", s.supports(req("STANDARD", 5, 15)));
    check("чужой тип", !s.supports(b));
    check("25 кг", !s.supports(req("STANDARD", 5, 25)));
    check("12 км", s.calculateCost(a) == 600);
    check("минимум", s.calculateCost(req("STANDARD", 5, 2)) == 500);
    check("экспресс 5 кг", e.supports(req("EXPRESS", 5, 5)));
    check("экспресс 15 кг", !e.supports(req("EXPRESS", 5, 15)));
    check("экспресс 5 км", e.calculateCost(b) == 800);
    check("экспресс 20 км", e.calculateCost(req("EXPRESS", 20, 5)) == 1600);
    check("фабрика STANDARD", s instanceof StandardCourierPolicy);
    check("фабрика EXPRESS", e instanceof ExpressPolicy);
    check("фабрика PICKUP", p instanceof PickupPolicy);
    check("сервис", service.calculate(a) == 600);
    reject("перевес", bad, () -> service.calculate(req("STANDARD", 10, 25)));
    check("сервис PICKUP", service.calculate(req("PICKUP", 0, 10)) == 0);
    check("сервис EXPRESS", service.calculate(b) == 800);
    check("10 кг", e.supports(req("EXPRESS", 5, 10)));
    check("20 кг", s.supports(req("STANDARD", 5, 20)));
    check(
        "нет процента заказа",
        service.calculate(new DeliveryRequest(DeliveryType.EXPRESS, 10, 5, 99000)) == 800);
    check("выше минимума", service.calculate(req("EXPRESS", 11, 2)) == 880);
    check("пустой список", DeliveryService.addTotalDistance(List.of()) == 0);
    check("километраж", DeliveryService.addTotalDistance(List.of(a, b)) == 17);
  }

  static DeliveryRequest req(String type, double km, double kg) {
    return new DeliveryRequest(DeliveryType.valueOf(type), km, kg, 10000);
  }

  static DeliveryRequest parse(String[] p) {
    return new DeliveryRequest(
        DeliveryType.valueOf(p[0]),
        Double.parseDouble(p[1]),
        Double.parseDouble(p[2]),
        Double.parseDouble(p[3]));
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");
    DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        System.out.println(service.calculate(parse(row.split(";", -1))));
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws Exception {
    DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
    int i = 0;
    for (String row : Files.readAllLines(path)) {
      if (++i == 1 || row.isBlank() || row.startsWith("#")) continue;
      String[] p = row.split(";", -1);
      String expected = p[p.length - 1];
      String actual;
      try {
        actual = "OK:cost=" + service.calculate(parse(p));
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
