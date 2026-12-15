package ru.edu.pr09;

import java.util.*;
import java.util.stream.Collectors;

public final class SalesAnalyticsService {
  public static final double LARGE_SALE = 150000;
  private static final Comparator<Sale> ORDER =
      Comparator.comparingDouble(Sale::amount).reversed().thenComparing(Sale::manager);

  public List<Sale> topSales(List<Sale> sales, int limit) {
    return topSales(sales, LARGE_SALE, limit);
  }

  public List<Sale> topSales(List<Sale> sales, double min, int limit) {
    return sales.stream().filter(s -> s.amount() >= min).sorted(ORDER).limit(limit).toList();
  }

  public Optional<Sale> maxSale(List<Sale> sales) {
    return sales.stream().max(Comparator.comparingDouble(Sale::amount));
  }

  public Map<String, Double> totalsByManager(List<Sale> sales) {
    return sales.stream()
        .collect(
            Collectors.groupingBy(
                Sale::manager, TreeMap::new, Collectors.summingDouble(Sale::amount)));
  }

  public double averageByRegion(List<Sale> sales, String region) {
    return sales.stream()
        .filter(s -> s.region().equals(region))
        .mapToDouble(Sale::amount)
        .average()
        .orElse(0);
  }

  public List<Sale> salesInAmountRange(List<Sale> sales, double min, double max) {
    return sales.stream().filter(s -> s.amount() >= min && s.amount() <= max).toList();
  }
}
