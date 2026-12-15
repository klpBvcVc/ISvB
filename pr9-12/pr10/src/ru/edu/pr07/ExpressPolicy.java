package ru.edu.pr07;

public class ExpressPolicy implements DeliveryPolicy {
  public boolean supports(DeliveryRequest r) {
    return r.type() == DeliveryType.EXPRESS && r.weightKg() <= 10;
  }

  public double calculateCost(DeliveryRequest r) {
    return Math.max(800, r.distanceKm() * 80);
  }
}
