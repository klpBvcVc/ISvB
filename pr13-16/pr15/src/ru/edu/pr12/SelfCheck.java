package ru.edu.pr12;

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

    var factory = new ChannelFactory();
    var service = new NotificationService(factory);
    var email = new EmailChannel();
    var sms = new SmsChannel();
    var internal = new InternalChannel();
    var e = mail("user@example.com");
    var s = new NotificationRequest(ChannelType.SMS, "+79990000000", "OK");
    var i = new NotificationRequest(ChannelType.INTERNAL, "u-100", "OK");
    var blank = new NotificationRequest(ChannelType.INTERNAL, " ", "OK");
    var wrong = new NotificationRequest(ChannelType.SMS, "89990000000", "OK");
    check(
        "поля",
        e.type() == ChannelType.EMAIL
            && e.recipient().equals("user@example.com")
            && e.message().equals("OK"));
    check("почта", email.supports(e));
    check("без @", !email.supports(mail("user")));
    check("отправка email", email.send(e).success());
    check("телефон", sms.supports(s));
    check("без плюса", !sms.supports(wrong));
    check("отправка SMS", sms.send(s).success());
    check("внутренний", internal.supports(i));
    check("пустой адресат", !internal.supports(blank));
    check("фабрика email", factory.get(ChannelType.EMAIL) instanceof EmailChannel);
    check("фабрика sms", factory.get(ChannelType.SMS) instanceof SmsChannel);
    check("фабрика internal", factory.get(ChannelType.INTERNAL) instanceof InternalChannel);
    check("сервис", service.notify(e).success());
    check(
        "отказ SMS",
        service.notify(wrong).equals(new NotificationResult(false, "invalid recipient")));
    check("отказ internal", !service.notify(blank).success());
    reject("нет канала", bad, () -> service.notify(new NotificationRequest(null, "X", "Y")));
    check(
        "нет текста",
        !service.notify(new NotificationRequest(ChannelType.INTERNAL, "usr", " ")).success());
    ChannelFactory fake =
        new ChannelFactory() {
          public NotificationChannel get(ChannelType type) {
            return new InternalChannel();
          }
        };
    check(
        "подмена фабрики",
        new NotificationService(fake).notify(mail("x")).details().equals("internal"));
    check("ab", !email.supports(mail("ab@example.com")));
    check("abc", email.supports(mail("abc@example.com")));
    check("длина 3", addEmailLocalPartTest("abc@example.com") == 3);
    check("нет разделителя", addEmailLocalPartTest("user") == -1);
    check("короткий адрес", addEmailLocalPartTest("ab@example.com") == -1);
    check(
        "буква в телефоне",
        !sms.supports(new NotificationRequest(ChannelType.SMS, "+7999A000000", "ok")));
  }

  static NotificationRequest mail(String recipient) {
    return new NotificationRequest(ChannelType.EMAIL, recipient, "OK");
  }

  public static int addEmailLocalPartTest(String email) {
    return new EmailChannel().supports(mail(email)) ? email.indexOf('@') : -1;
  }

  static NotificationRequest parse(String[] p) {
    return new NotificationRequest(ChannelType.valueOf(p[0]), p[1], p[2]);
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");
    var service = new NotificationService(new ChannelFactory());
    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        System.out.println(service.notify(parse(row.split(";", -1))));
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws Exception {
    var service = new NotificationService(new ChannelFactory());
    int i = 0;
    for (String row : Files.readAllLines(path)) {
      if (++i == 1 || row.isBlank() || row.startsWith("#")) continue;
      String[] p = row.split(";", -1);
      String expected = p[p.length - 1];
      String actual;
      try {
        actual = service.notify(parse(p)).details();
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
