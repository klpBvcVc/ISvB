package ru.edu.pr08;

public final class ClientCsvParser {
  public ClientDraft parse(String line, int lineNumber) {
    if (line.isBlank()) return null;
    String[] p = line.split(";", -1);
    if (p.length != 3) throw new IllegalArgumentException("Ожидается 3 поля");
    return new ClientDraft(p[0].strip(), p[1].strip(), p[2].strip());
  }
}
