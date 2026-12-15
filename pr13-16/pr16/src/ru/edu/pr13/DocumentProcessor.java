package ru.edu.pr13;

public class DocumentProcessor {
  public ProcessingResult process(Document d) {
    if (d == null || d.id() == null || d.id().isBlank()) throw new IllegalArgumentException("id");
    if (d.sizeKb() < 0) throw new IllegalArgumentException("size");
    if (d.type() == null || d.type().isBlank()) throw new IllegalArgumentException("type");
    return new ProcessingResult(d.id(), (long) d.id().hashCode() * 31 + d.sizeKb());
  }
}
