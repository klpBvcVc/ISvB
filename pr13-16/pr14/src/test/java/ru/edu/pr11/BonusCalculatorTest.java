package ru.edu.pr11;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BonusCalculatorTest {
  private final BonusCalculator calc = new BonusCalculator();

  double bonus(double salary, double kpi, int rating, int years) {
    return calc.calculate(new EmployeePerformance(salary, kpi, rating, years));
  }

  @Test
  void negativeSalaryMustBeRejected() {
    assertThrows(IllegalArgumentException.class, () -> bonus(-1, 80, 4, 0));
  }

  @Test
  void negativeKpiMustBeRejected() {
    assertThrows(IllegalArgumentException.class, () -> bonus(100, -1, 4, 0));
  }

  @Test
  void kpiAboveMaximumMustBeRejected() {
    assertThrows(IllegalArgumentException.class, () -> bonus(100, 101, 4, 0));
  }

  @Test
  void ratingBelowMinimumMustBeRejected() {
    assertThrows(IllegalArgumentException.class, () -> bonus(100, 80, 0, 0));
  }

  @Test
  void ratingAboveMaximumMustBeRejected() {
    assertThrows(IllegalArgumentException.class, () -> bonus(100, 80, 6, 0));
  }

  @Test
  void negativeYearsMustBeRejected() {
    assertThrows(IllegalArgumentException.class, () -> bonus(100, 80, 4, -1));
  }

  @ParameterizedTest
  @CsvSource({"0,5000", "79.99,5000", "80,15000", "100,15000"})
  void boundaryAtEightyPercent(double kpi, double expected) {
    assertEquals(expected, bonus(100000, kpi, 4, 2), 0.001);
  }

  @Test
  void zeroSalary() {
    assertEquals(0, bonus(0, 90, 5, 8));
  }

  @Test
  void ratingBonus() {
    assertEquals(20000, bonus(100000, 80, 5, 5));
  }

  @Test
  void seniorBonus() {
    assertEquals(17000, bonus(100000, 80, 4, 6));
  }

  @Test
  void addCompositionTest() {
    assertAll(
        () -> assertEquals(22000, bonus(100000, 80, 5, 6)),
        () -> assertEquals(12000, bonus(100000, 79, 5, 6)));
  }

  @Test
  void noCapBelowLimit() {
    assertEquals(49999, bonus(249995, 80, 5, 1));
  }

  @Test
  void exactlyAtLimit() {
    assertEquals(50000, bonus(250000, 80, 5, 1));
  }

  @Test
  void capAfterComposition() {
    assertEquals(50000, bonus(300000, 80, 5, 6));
  }

  @Test
  void nonFiniteSalary() {
    assertThrows(IllegalArgumentException.class, () -> bonus(Double.NaN, 90, 5, 1));
  }
}
