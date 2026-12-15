package ru.edu.pr08;

import java.util.*;

public final class ClientValidator {
  public static boolean addNameLettersOnly(String name) {
    return name != null && !name.isBlank() && name.matches("[a-zA-Zа-яА-ЯёЁ ]+");
  }

  public List<String> validate(ClientDraft d) {
    List<String> errors = new ArrayList<>();
    if (d.inn() == null || !d.inn().matches("[0-9]+"))
      errors.add("ИНН должен содержать только цифры");
    else if (d.inn().length() != 10 && d.inn().length() != 12)
      errors.add("ИНН должен содержать 10 или 12 цифр");
    if (!addNameLettersOnly(d.name())) errors.add("В имени допустимы только буквы и пробелы");
    String email = d.email();
    if (email == null || !email.contains("@") || email.indexOf('@') != email.lastIndexOf('@'))
      errors.add("Нужен один символ @");
    else if (email.startsWith("@")) errors.add("Пустая левая часть email");
    else if (email.endsWith("@")) errors.add("Пустая правая часть email");
    return List.copyOf(errors);
  }

  public Client requireValid(ClientDraft d) {
    var errors = validate(d);
    if (!errors.isEmpty()) throw new IllegalArgumentException(String.join(", ", errors));
    return new Client(d.inn(), d.name(), d.email());
  }
}
