package ru.edu.pr12;

public final class NotificationService {
  private final ChannelFactory factory;

  public NotificationService(ChannelFactory factory) {
    this.factory = factory;
  }

  public NotificationResult notify(NotificationRequest r) {
    if (r == null || r.type() == null) throw new IllegalArgumentException("Канал не задан");
    if (r.message() == null || r.message().isBlank())
      return new NotificationResult(false, "empty message");
    NotificationChannel channel = factory.get(r.type());
    if (!channel.supports(r)) return new NotificationResult(false, "invalid recipient");
    return channel.send(r);
  }
}
