package ru.edu.pr10;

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

    BookingRepository repo = new BookingRepository();
    BookingService service = new BookingService(repo);
    Booking b = new Booking("B", "A", at(0), at(60));
    check("длительность", b.duration().toMinutes() == 60);
    check(
        "поля",
        b.id().equals("B")
            && b.roomId().equals("A")
            && b.start().equals(at(0))
            && b.end().equals(at(60)));
    check("отдельно", !service.overlaps(b, at(80), at(100)));
    check("частичное", service.overlaps(b, at(40), at(80)));
    check("касание", !service.overlaps(b, at(60), at(90)));
    check("вложение", service.overlaps(b, at(5), at(35)));
    check("комната свободна", service.isAvailable("A", at(0), at(60)));
    Booking first = book(service, "A", 0, 60);
    check("запись", repo.findByRoom("A").equals(List.of(first)));
    check("комната занята", !service.isAvailable("A", at(5), at(50)));
    check("поиск только читает", repo.findByRoom("A").size() == 1);
    reject("конец равен началу", bad, () -> book(service, "B", 1, 1));
    reject("14 минут", bad, () -> book(service, "B", 0, 14));
    reject("9 часов", bad, () -> book(service, "B", 0, 540));
    check("15 минут", book(service, "B", 0, 15).duration().toMinutes() == 15);
    check("8 часов", book(service, "C", 0, 480).duration().toHours() == 8);
    reject("прошлое", bad, () -> service.book("X", "A", at(-5), at(90), at(0)));
    reject("пересечение", bad, () -> book(service, "A", 30, 90));
    reject("касание с буфером", bad, () -> book(service, "A", 60, 90));
    reject("зазор 5", bad, () -> book(service, "A", 65, 130));
    reject("зазор до брони 9", bad, () -> book(service, "A", -30, -9));
    check("зазор 10", book(service, "A", 70, 130).start().equals(at(70)));
    check("до начала 10", book(service, "A", -30, -10).end().equals(at(-10)));
    check("равные длительности", service.addLongestBooking("A").orElseThrow().equals(first));
    check("нет броней", service.addLongestBooking("Z").isEmpty());
    check("через полночь", book(service, "D", 770, 850).duration().toMinutes() == 80);
  }

  static LocalDateTime at(int minute) {
    return LocalDateTime.parse("2026-10-01T11:00").plusMinutes(minute);
  }

  static Booking book(BookingService s, String room, int start, int end) {
    return s.book(room + start, room, at(start), at(end), at(-180));
  }

  static Booking parse(BookingService s, String[] p, int id) {
    return s.book("B" + id, p[0], LocalDateTime.parse(p[1]), LocalDateTime.parse(p[2]), at(-180));
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");
    var service = new BookingService(new BookingRepository());
    int seq = 0;
    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        String[] p = row.split(";");
        if (p[0].equals("longest")) System.out.println(service.addLongestBooking(p[1]));
        else System.out.println(parse(service, p, ++seq));
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws Exception {
    var service = new BookingService(new BookingRepository());
    int seq = 0;
    int i = 0;
    for (String row : Files.readAllLines(path)) {
      if (++i == 1 || row.isBlank() || row.startsWith("#")) continue;
      String[] p = row.split(";", -1);
      String expected = p[p.length - 1];
      String actual;
      try {
        parse(service, p, ++seq);
        actual = "OK";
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
