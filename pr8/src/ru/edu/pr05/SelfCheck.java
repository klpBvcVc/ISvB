package ru.edu.pr05;

import java.io.*;
import java.nio.file.*;
import java.time.*;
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

    LocalDate day = LocalDate.of(2026, 10, 12);
    BusinessTrip t = trip();
    check("черновик", t.getStatus() == TripStatus.DRAFT);
    reject("id null", bad, () -> new BusinessTrip(null, day, day));
    reject("пустой id", bad, () -> new BusinessTrip("", day, day));
    reject("нет даты", bad, () -> new BusinessTrip("T", null, day));
    reject("обратные даты", bad, () -> new BusinessTrip("T", day, day.minusDays(1)));
    reject("согласование черновика", state, t::approve);
    reject("отклонение черновика", state, () -> t.reject("Нет бюджета"));
    t.submit();
    check("подача", t.getStatus() == TripStatus.SUBMITTED);
    reject("повторная подача", state, t::submit);
    reject("завершение до согласования", state, () -> t.complete(day));
    reject("короткая причина", bad, () -> t.reject("нет"));
    reject("девять символов", bad, () -> t.reject(" 123456789 "));
    t.reject("1234567890");
    check("отклонение", t.getStatus() == TripStatus.REJECTED);
    check("причина", t.getRejectionReason().equals("1234567890"));
    reject("отмена отказа", state, t::cancel);
    BusinessTrip d = trip();
    d.cancel();
    check("отмена черновика", d.getStatus() == TripStatus.CANCELLED);
    BusinessTrip s = trip();
    s.submit();
    s.cancel();
    check("отмена подачи", s.getStatus() == TripStatus.CANCELLED);
    BusinessTrip a = approved();
    check("согласование", a.getStatus() == TripStatus.APPROVED);
    check("нет даты завершения", BusinessTrip.addCompletionDate(a) == null);
    reject("раньше срока", state, () -> a.complete(day.minusDays(1)));
    a.complete(day);
    check("граничная дата", a.getStatus() == TripStatus.COMPLETED);
    check("дата завершения", BusinessTrip.addCompletionDate(a).equals(day));
    reject("через день", state, () -> a.cancel(day.plusDays(1)));
    a.cancel(day);
    check("льготная отмена", a.getStatus() == TripStatus.CANCELLED);
    BusinessTrip b = approved();
    b.complete(day.plusDays(3));
    check(
        "фактическая дата отдельно от плановой",
        BusinessTrip.addCompletionDate(b).equals(day.plusDays(3)));
    reject("до завершения", state, () -> b.cancel(day));
  }

  static BusinessTrip trip() {
    return new BusinessTrip("T", LocalDate.of(2026, 10, 10), LocalDate.of(2026, 10, 12));
  }

  static BusinessTrip approved() {
    BusinessTrip a = trip();
    a.submit();
    a.approve();
    return a;
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");
    BusinessTripService service = new BusinessTripService();
    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        System.out.println(
            service
                .applyRow(row.contains(";") ? row : "T;2026-10-10;2026-10-12;" + row)
                .getStatus());
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws Exception {
    BusinessTripService service = new BusinessTripService();
    int i = 0;
    for (String row : Files.readAllLines(path)) {
      if (++i == 1 || row.isBlank() || row.startsWith("#")) continue;
      String[] p = row.split(";", -1);
      String expected = p[p.length - 1];
      String actual;
      try {
        actual = "OK:status=" + service.applyRow(row).getStatus();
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
