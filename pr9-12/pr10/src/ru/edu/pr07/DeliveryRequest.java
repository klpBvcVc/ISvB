package ru.edu.pr07;

public record DeliveryRequest(
    DeliveryType type, double distanceKm, double weightKg, double orderAmount) {
  public DeliveryRequest {
    if (type == null
        || !Double.isFinite(distanceKm)
        || !Double.isFinite(weightKg)
        || !Double.isFinite(orderAmount)
        || distanceKm < 0
        || weightKg < 0
        || orderAmount < 0) throw new IllegalArgumentException("Проверьте параметры доставки");
  }
}
