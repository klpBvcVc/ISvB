package ru.edu.pr12;

public class ChannelFactory {
  public NotificationChannel get(ChannelType type) {
    if (type == null) throw new IllegalArgumentException("Канал не задан");
    return switch (type) {
      case EMAIL -> new EmailChannel();
      case SMS -> new SmsChannel();
      case INTERNAL -> new InternalChannel();
    };
  }
}
