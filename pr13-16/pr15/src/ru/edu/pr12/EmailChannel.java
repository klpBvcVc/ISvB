package ru.edu.pr12;

public class EmailChannel implements NotificationChannel {
  public boolean supports(NotificationRequest r) {
    String to = r.recipient();
    return to != null
        && !to.isBlank()
        && to.indexOf('@') >= 3
        && to.indexOf('@') == to.lastIndexOf('@')
        && !to.endsWith("@")
        && !to.contains(" ");
  }

  public NotificationResult send(NotificationRequest r) {
    return new NotificationResult(true, "email");
  }
}
