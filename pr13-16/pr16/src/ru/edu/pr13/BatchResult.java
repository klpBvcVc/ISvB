package ru.edu.pr13;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class BatchResult {
  private final AtomicInteger success = new AtomicInteger();
  private final ConcurrentMap<String, String> errors = new ConcurrentHashMap<>();
  private final ConcurrentMap<String, Integer> categories = new ConcurrentHashMap<>();

  public void registerSuccess() {
    success.incrementAndGet();
  }

  public synchronized void registerError(String id, String reason) {
    String key = id;
    int suffix = 1;
    while (errors.putIfAbsent(key, reason) != null) key = id + "#" + (++suffix);
    categories.merge(reason, 1, Integer::sum);
  }

  public int successCount() {
    return success.get();
  }

  public ConcurrentMap<String, String> errors() {
    return new ConcurrentHashMap<>(errors);
  }

  public ConcurrentMap<String, Integer> categories() {
    return new ConcurrentHashMap<>(categories);
  }
}
