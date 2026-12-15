package ru.edu.pr08;

import java.io.*;
import java.nio.file.*;

public final class ClientImporter {
  private final ClientRepository repository;
  private final ClientValidator validator = new ClientValidator();
  private final ClientCsvParser parser = new ClientCsvParser();

  public ClientImporter(ClientRepository repo) {
    repository = repo;
  }

  public ImportResult importFromFile(Path path) throws IOException {
    return importFile(path);
  }

  public ImportResult importFile(Path path) throws IOException {
    ImportResult result = new ImportResult();
    try (BufferedReader reader = Files.newBufferedReader(path)) {
      String header = reader.readLine();
      if (header == null || !header.replace("\uFEFF", "").equals("inn;name;email"))
        throw new IOException("Неверный заголовок");
      int number = 1;
      String line;
      while ((line = reader.readLine()) != null) {
        number++;
        try {
          ClientDraft draft = parser.parse(line, number);
          if (draft == null) continue;
          Client client = validator.requireValid(draft);
          if (repository.findByInn(client.inn()) != null)
            throw new IllegalArgumentException("Повтор ИНН");
          repository.save(client);
          result.addAccepted();
        } catch (IllegalArgumentException ex) {
          result.addError(new ImportError(number, "Строка " + number + ": " + ex.getMessage()));
        }
      }
    }
    return result;
  }
}
