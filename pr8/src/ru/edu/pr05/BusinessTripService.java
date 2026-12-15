package ru.edu.pr05;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class BusinessTripService {
    private final Map<String, BusinessTrip> trips = new LinkedHashMap<>();

    public BusinessTrip create(String id, LocalDate start, LocalDate end) {
        BusinessTrip trip = new BusinessTrip(id, start, end);
        if (trips.putIfAbsent(trip.getId(), trip) != null)
            throw new IllegalArgumentException("Код заявки уже занят");
        return trip;
    }

    public List<BusinessTrip> findByStatus(TripStatus status) {
        return trips.values().stream().filter(t -> t.getStatus() == status).toList();
    }

    public BusinessTrip applyRow(String row) {
        String[] parts = row.split(";", -1);
        if (parts.length != 4) throw new IllegalArgumentException("Ожидаются 4 поля");
        String id = parts[0].strip();
        LocalDate start = LocalDate.parse(parts[1].strip());
        LocalDate end = LocalDate.parse(parts[2].strip());
        BusinessTrip trip = trips.get(id);
        boolean fresh = trip == null;
        if (fresh) trip = new BusinessTrip(id, start, end);
        else if (!trip.getStart().equals(start) || !trip.getEnd().equals(end))
            throw new IllegalArgumentException("Даты не совпадают с исходной заявкой");

        String[] command = parts[3].strip().split(":", 2);
        String action = command[0].strip().toUpperCase(Locale.ROOT);
        String value = command.length == 2 ? command[1].strip() : "";
        if (command.length == 2 && !action.equals("REJECT") && !action.equals("COMPLETE"))
            throw new IllegalArgumentException("Лишний аргумент команды");
        switch (action) {
            case "SUBMIT" -> trip.submit();
            case "APPROVE" -> trip.approve();
            case "REJECT" -> trip.reject(value);
            case "CANCEL" -> trip.cancel();
            case "COMPLETE" -> trip.complete(LocalDate.parse(value));
            default -> throw new IllegalArgumentException("Неизвестная команда " + action);
        }
        // Ошибочная первая команда не оставляет в реестре черновик.
        if (fresh) trips.put(id, trip);
        return trip;
    }

    public static void main(String[] args) throws IOException {
        Path path = Path.of(args.length == 0 ? "data/sample.csv" : args[0]);
        List<String> rows = Files.readAllLines(path);
        if (rows.isEmpty() || !rows.get(0).replace("\uFEFF", "").equals("id;start;end;action"))
            throw new IllegalArgumentException("Неверный заголовок CSV");
        BusinessTripService service = new BusinessTripService();
        for (int i = 1; i < rows.size(); i++) {
            try {
                BusinessTrip trip = service.applyRow(rows.get(i));
                System.out.println(trip.getId() + " → " + trip.getStatus());
            } catch (IllegalArgumentException | IllegalStateException | DateTimeParseException ex) {
                System.out.println("Строка " + (i + 1) + " пропущена — " + ex.getMessage());
            }
        }
    }
}
