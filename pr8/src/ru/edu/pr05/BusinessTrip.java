package ru.edu.pr05;

import java.time.LocalDate;

public final class BusinessTrip {
  private LocalDate completionDate;
  public static final int MIN_REASON_LENGTH = 10;
  private final String id;
  private final LocalDate start;
  private final LocalDate end;
  private TripStatus status = TripStatus.DRAFT;
  private String rejectionReason;

  public BusinessTrip(String id, LocalDate start, LocalDate end) {
    if (id == null || id.isBlank()) throw new IllegalArgumentException("Пустой код заявки");
    if (start == null || end == null || end.isBefore(start))
      throw new IllegalArgumentException("Проверьте даты начала и окончания");

    this.id = id.strip();
    this.start = start;
    this.end = end;
  }

  private void require(TripStatus expected) {
    if (status != expected)
      throw new IllegalStateException(
          "Для операции нужен статус " + expected + ", текущий " + status);
  }

  public void submit() {
    require(TripStatus.DRAFT);
    status = TripStatus.SUBMITTED;
  }

  public void approve() {
    require(TripStatus.SUBMITTED);
    status = TripStatus.APPROVED;
  }

  public void reject(String reason) {
    require(TripStatus.SUBMITTED);
    String text = reason == null ? "" : reason.strip();
    if (text.codePointCount(0, text.length()) < MIN_REASON_LENGTH)
      throw new IllegalArgumentException("Укажите причину от " + MIN_REASON_LENGTH + " символов");
    rejectionReason = text;
    status = TripStatus.REJECTED;
  }

  public void cancel() {
    cancel(LocalDate.now());
  }

  public void cancel(LocalDate today) {
    if (status == TripStatus.COMPLETED && completionDate.equals(today)) {
      status = TripStatus.CANCELLED;
      return;
    }
    if (status != TripStatus.DRAFT
        && status != TripStatus.SUBMITTED
        && status != TripStatus.APPROVED)
      throw new IllegalStateException("Отмена невозможна в состоянии " + status);
    status = TripStatus.CANCELLED;
  }

  public void complete(LocalDate today) {
    require(TripStatus.APPROVED);
    if (today == null) throw new IllegalArgumentException("Не задана текущая дата");
    if (today.isBefore(end)) throw new IllegalStateException("Дата окончания ещё не наступила");
    completionDate = today;
    status = TripStatus.COMPLETED;
  }

  public static LocalDate addCompletionDate(BusinessTrip trip) {
    return trip.completionDate;
  }

  public String getId() {
    return id;
  }

  public LocalDate getStart() {
    return start;
  }

  public LocalDate getEnd() {
    return end;
  }

  public TripStatus getStatus() {
    return status;
  }

  public String getRejectionReason() {
    return rejectionReason;
  }
}
