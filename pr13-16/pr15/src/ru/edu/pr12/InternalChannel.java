package ru.edu.pr12;

public class InternalChannel implements NotificationChannel {
  public boolean supports(NotificationRequest r) {
    String to = r.recipient();
    return to != null && !to.isBlank();
  }

  public NotificationResult send(NotificationRequest r) {
    return new NotificationResult(true, "internal");
  }
}
