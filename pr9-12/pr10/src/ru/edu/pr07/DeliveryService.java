package ru.edu.pr07;

import java.util.List;

public class DeliveryService {
  private final DeliveryPolicyFactory factory;

  public DeliveryService(DeliveryPolicyFactory factory) {
    this.factory = factory;
  }

  public double calculate(DeliveryRequest r) {
    DeliveryPolicy policy = factory.get(r.type());
    if (!policy.supports(r)) throw new IllegalArgumentException("Unsupported delivery");
    return policy.calculateCost(r);
  }

  public static double addTotalDistance(List<DeliveryRequest> requests) {
    double km = 0;
    for (DeliveryRequest r : requests) km += r.distanceKm();
    return km;
  }
}
