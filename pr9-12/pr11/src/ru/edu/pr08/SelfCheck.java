package ru.edu.pr08;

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

    var parser = new ClientCsvParser();
    var v = new ClientValidator();
    String line = "1234567890;Alpha;abc@example.com";
    check("разбор", parser.parse(line, 1).inn().equals("1234567890"));
    reject("два поля", bad, () -> parser.parse("A;B", 2));
    check("пустая строка", parser.parse(" ", 3) == null);
    check("10 цифр", v.requireValid(draft("1234567890", "a@b")) != null);
    check("12 цифр", v.requireValid(draft("123456789012", "a@b")) != null);
    reject("11 цифр", bad, () -> v.requireValid(draft("12345678901", "a@b")));
    reject("буква в ИНН", bad, () -> v.requireValid(draft("123456789x", "a@b")));
    check("email", v.validate(draft("1234567890", "abc@a")).isEmpty());
    reject("нет @", bad, () -> v.requireValid(draft("1234567890", "x")));
    reject("слева пусто", bad, () -> v.requireValid(draft("1234567890", "@b")));
    reject("справа пусто", bad, () -> v.requireValid(draft("1234567890", "a@")));
    reject("два @", bad, () -> v.requireValid(draft("1234567890", "a@@b")));
    String second = "0123456789;Beta;beta@example.com", third = "012345678901;Gamma;g@example.com";
    ImportResult good = run(line, second, third);
    check("три клиента", good.accepted() == 3 && good.rejected() == 0);
    ImportResult mixed = run("a;b", line, "c");
    check("две ошибки", mixed.accepted() == 1 && mixed.rejected() == 2);
    check(
        "номера",
        mixed.errors().get(0).lineNumber() == 2 && mixed.errors().get(1).lineNumber() == 4);
    reject("нет файла", IOException.class, () -> load(Path.of("data", "missing-file.csv")));
    check("заголовок", run(line, second).accepted() == 2);
    check("дубликат", run(line, line).rejected() == 1);
    check("пропуск пустой", run("", line, " ").rejected() == 0);
    check("причина", mixed.errors().get(0).message().startsWith("Строка 2:"));
    check("буквы двух алфавитов", ClientValidator.addNameLettersOnly("Ёж Alpha"));
    check("цифры в имени", !ClientValidator.addNameLettersOnly("Компания 2"));
    check("пустое имя", !ClientValidator.addNameLettersOnly("  "));
    check("дефис", !ClientValidator.addNameLettersOnly("Big-Bank"));
    check("после ошибки", run("1234567890;A1;a@b", line).accepted() == 1);
  }

  static ClientDraft draft(String inn, String email) {
    return new ClientDraft(inn, "Beta", email);
  }

  static ImportResult load(Path path) throws IOException {
    return new ClientImporter(new ClientRepository()).importFile(path);
  }

  static ImportResult run(String... lines) throws IOException {
    Path file = Files.createTempFile("clients", ".csv");
    try {
      Files.writeString(file, "inn;name;email\n" + String.join("\n", lines));
      return load(file);
    } finally {
      Files.deleteIfExists(file);
    }
  }

  static void print(ImportResult r) {
    System.out.println("Принято: " + r.accepted() + ", отклонено: " + r.rejected());
    for (ImportError e : r.errors()) System.out.println(e.message());
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");

    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        print(load(Path.of(row)));
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws Exception {
    ImportResult r = load(path);
    print(r);
    if (path.equals(Path.of("data/sample.csv"))) {
      check("data/приняты", r.accepted() == 3);
      check("data/отклонены", r.rejected() == 5);
      check(
          "data/номера",
          r.errors().stream().map(ImportError::lineNumber).toList().equals(List.of(3, 5, 6, 7, 9)));
    }
  }
}
