package ru.edu.pr12;

public class SmsChannel implements NotificationChannel {
  public boolean supports(NotificationRequest r) {
    String to = r.recipient();
    return to != null && !to.isBlank() && to.matches("[+][0-9]{10,}");
  }

  public NotificationResult send(NotificationRequest r) {
    return new NotificationResult(true, "sms");
  }
}
