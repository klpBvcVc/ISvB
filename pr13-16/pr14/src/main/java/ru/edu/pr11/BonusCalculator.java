package ru.edu.pr11;

public final class BonusCalculator {
  public static final double MAX_BONUS = 50000;

  public double calculate(EmployeePerformance p) {
    if (p == null || !Double.isFinite(p.salary()) || p.salary() < 0)
      throw new IllegalArgumentException("salary");
    if (!Double.isFinite(p.kpiPercent()) || p.kpiPercent() < 0 || p.kpiPercent() > 100)
      throw new IllegalArgumentException("kpi");
    if (p.rating() < 1 || p.rating() > 5) throw new IllegalArgumentException("rating");
    if (p.years() < 0) throw new IllegalArgumentException("years");
    int percent = p.kpiPercent() >= 80 ? 15 : 5;
    if (p.rating() == 5) percent += 5;
    if (p.years() > 5) percent += 2;
    return Math.min(MAX_BONUS, p.salary() * percent / 100.0);
  }
}
