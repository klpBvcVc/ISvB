package ru.edu.pr10;

import java.time.*;
import java.util.*;

public final class BookingService {
  private final BookingRepository repo;
  private static final Duration BUFFER = Duration.ofMinutes(10);

  public BookingService(BookingRepository repo) {
    this.repo = repo;
  }

  public Booking book(
      String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
    if (id == null
        || id.isBlank()
        || room == null
        || room.isBlank()
        || start == null
        || end == null
        || now == null) throw new IllegalArgumentException("Пустые поля");
    if (!end.isAfter(start)) throw new IllegalArgumentException("R1: end must be after start");
    Duration duration = Duration.between(start, end);
    if (duration.compareTo(Duration.ofMinutes(15)) < 0
        || duration.compareTo(Duration.ofHours(8)) > 0)
      throw new IllegalArgumentException("R2: duration must be between 15 minutes and 8 hours");
    if (start.isBefore(now))
      throw new IllegalArgumentException("R5: booking cannot start in the past");
    if (!isAvailable(room, start, end))
      throw new IllegalArgumentException("R3: room is not available");
    Booking b = new Booking(id, room, start, end);
    repo.save(b);
    return b;
  }

  public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
    if (!end.isAfter(start)) return false;
    for (Booking b : repo.findByRoom(room)) {
      if (overlaps(b, start, end)) return false;
      Duration gap =
          !start.isBefore(b.end())
              ? Duration.between(b.end(), start)
              : Duration.between(end, b.start());
      if (gap.compareTo(BUFFER) < 0) return false;
    }
    return true;
  }

  public boolean overlaps(Booking b, LocalDateTime start, LocalDateTime end) {
    return start.isBefore(b.end()) && b.start().isBefore(end);
  }

  public Optional<Booking> addLongestBooking(String room) {
    Booking longest = null;
    for (Booking b : repo.findByRoom(room))
      if (longest == null || b.duration().compareTo(longest.duration()) > 0) longest = b;
    return Optional.ofNullable(longest);
  }
}
