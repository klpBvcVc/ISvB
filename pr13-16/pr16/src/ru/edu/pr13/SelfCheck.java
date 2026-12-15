package ru.edu.pr13;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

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

    Document a = new Document("D1", 120, "PDF"), b = new Document("D2", -1, "TXT");
    var processor = new DocumentProcessor();
    BatchProcessor batch = new BatchProcessor(processor);
    check("поля", a.id().equals("D1") && a.sizeKb() == 120 && a.type().equals("PDF"));
    check(
        "контрольная сумма", processor.process(a).checksum() == (long) "D1".hashCode() * 31 + 120);
    reject("отрицательный размер", bad, () -> processor.process(b));
    BatchResult r = new BatchResult();
    for (int i = 0; i < 3; i++) r.registerSuccess();
    check("три успеха", r.successCount() == 3);
    r.registerError("A", "size");
    r.registerError("B", "id");
    check("две ошибки", r.errors().size() == 2);
    BatchResult counter = new BatchResult();
    var executor = Executors.newFixedThreadPool(4);
    try {
      List<Future<?>> futures = new ArrayList<>();
      for (int i = 0; i < 4; i++) futures.add(executor.submit(counter::registerSuccess));
      for (Future<?> f : futures) f.get();
    } finally {
      executor.shutdown();
    }
    check("четыре потока", counter.successCount() == 4);
    check(
        "минимум",
        BatchProcessor.boundedSize(0) == 1 && batch.processAll(List.of(a), 0).successCount() == 1);
    check(
        "максимум",
        BatchProcessor.boundedSize(20) == 8
            && batch.processAll(List.of(a), 20).successCount() == 1);
    check("пустая партия", batch.processAll(List.of(), 2).successCount() == 0);
    check("один документ", batch.processAll(List.of(a), 2).successCount() == 1);
    check("четыре документа", batch.processAll(Collections.nCopies(4, a), 2).successCount() == 4);
    var mixed = batch.processAll(List.of(a, b, a), 2);
    check("изоляция ошибки", mixed.successCount() == 2 && mixed.errors().containsKey("D2"));
    check("пул закрыт", batch.isShutdown());
    Document noId = new Document(null, 3, "PDF"), noType = new Document("D3", 4, " ");
    check("нет кода", batch.processAll(List.of(noId), 1).errors().size() == 1);
    check("100 документов", batch.processAll(Collections.nCopies(100, a), 8).successCount() == 100);
    check("PDF", processor.process(a).documentId().equals("D1"));
    check("UNKNOWN", processor.process(new Document("X", 1, "UNKNOWN")).documentId().equals("X"));
    check(
        "повторный вызов",
        batch.processAll(List.of(a), 2).errors().isEmpty() && mixed.errors().size() == 1);
    var all = batch.processAll(List.of(b, noId, noType, a), 3);
    check("три категории", all.categories().equals(Map.of("size", 1, "id", 1, "type", 1)));
    check("повтор id", batch.processAll(List.of(b, b), 2).errors().size() == 2);
    check(
        "две категории",
        addErrorByCategory(batch.processAll(List.of(b, noType), 2))
            .equals(Map.of("size", 1, "type", 1)));
    check("без ошибок", addErrorByCategory(batch.processAll(List.of(a), 1)).isEmpty());
    check(
        "баланс",
        addErrorByCategory(all).values().stream().mapToInt(Integer::intValue).sum()
            == all.errors().size());
  }

  public static ConcurrentMap<String, Integer> addErrorByCategory(BatchResult r) {
    return r.categories();
  }

  static BatchResult load(Path path, int pool) throws IOException {
    List<Document> docs = new ArrayList<>();
    List<String> lines = Files.readAllLines(path);
    for (int i = 1; i < lines.size(); i++) {
      String[] p = lines.get(i).split(";", -1);
      if (p.length != 3) throw new IllegalArgumentException("Строка " + (i + 1));
      int size;
      try {
        size = Integer.parseInt(p[1]);
      } catch (NumberFormatException ex) {
        size = -1;
      }
      docs.add(new Document(p[0], size, p[2]));
    }
    var result = new BatchProcessor(new DocumentProcessor()).processAll(docs, pool);
    System.out.println(
        "Успешно: " + result.successCount() + ", ошибки: " + new TreeMap<>(result.categories()));
    return result;
  }

  private static void interactive() throws Exception {
    Scanner in = new Scanner(System.in, "UTF-8");

    while (in.hasNextLine()) {
      String row = in.nextLine().strip();
      if (row.isEmpty() || row.equalsIgnoreCase("exit")) break;
      try {
        String[] p = row.split(";", -1);
        load(Path.of(p[0]), p.length == 1 ? 4 : Integer.parseInt(p[1]));
      } catch (Exception e) {
        System.out.println("Ошибка: " + e.getMessage());
      }
    }
  }

  private static void data(Path path) throws IOException {
    var r = load(path, 4);
    if (path.equals(Path.of("data/sample.csv"))) {
      check("data/успехи", r.successCount() == 5);
      check("data/категории", r.categories().equals(Map.of("size", 1, "type", 1, "id", 1)));
    }
  }
}
