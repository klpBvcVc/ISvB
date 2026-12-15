package ru.edu.pr13;

import java.util.*;
import java.util.concurrent.*;

public final class BatchProcessor {
  private final DocumentProcessor processor;
  private boolean shutdown;

  public BatchProcessor(DocumentProcessor processor) {
    this.processor = processor;
  }

  static int boundedSize(int requested) {
    return Math.max(1, Math.min(8, requested));
  }

  public boolean isShutdown() {
    return shutdown;
  }

  public BatchResult processAll(List<Document> docs, int poolSize) {
    BatchResult result = new BatchResult();
    ExecutorService pool = Executors.newFixedThreadPool(boundedSize(poolSize));
    shutdown = false;
    try {
      List<Future<ProcessingResult>> pending = new ArrayList<>();
      for (Document d : docs) pending.add(pool.submit(() -> processor.process(d)));
      for (int i = 0; i < pending.size(); i++) {
        try {
          pending.get(i).get();
          result.registerSuccess();
        } catch (ExecutionException ex) {
          Document d = docs.get(i);
          String key =
              (d == null || d.id() == null || d.id().isBlank()) ? "row-" + (i + 1) : d.id();
          result.registerError(key, Objects.toString(ex.getCause().getMessage(), "processing"));
        }
      }
      return result;
    } catch (InterruptedException e) {
      pool.shutdownNow();
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Обработка прервана", e);
    } finally {
      pool.shutdown();
      shutdown = pool.isShutdown();
    }
  }
}
