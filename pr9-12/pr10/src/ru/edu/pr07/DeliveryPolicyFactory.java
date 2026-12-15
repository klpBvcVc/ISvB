package ru.edu.pr07;

public class DeliveryPolicyFactory {
  public DeliveryPolicy get(DeliveryType type) {
    if (type == null) throw new IllegalArgumentException("Не указан способ доставки");
    return switch (type) {
      case PICKUP -> new PickupPolicy();
      case STANDARD -> new StandardCourierPolicy();
      case EXPRESS -> new ExpressPolicy();
    };
  }
}
