package ru.edu.pr01;

import java.util.Locale;
import java.util.Scanner;

/**
 * Расчёт стоимости заказа отдела закупок (практическая работа №3-4).
 *
 * Порядок расчёта: базовая сумма = количество * цена, затем скидка в процентах
 * от базовой суммы, затем НДС на сумму ПОСЛЕ скидки. Каждый денежный шаг
 * округляется до копеек, поэтому погрешность double не накапливается.
 */
public class OrderCalculator {
    // ставка НДС по умолчанию, проценты
    private static final double VAT_RATE = 20.0;

    private static final int MIN_QUANTITY = 1;
    private static final int MAX_QUANTITY = 10_000;
    private static final double MAX_UNIT_PRICE = 5_000_000.0;
    private static final double MIN_DISCOUNT_PERCENT = 0.0;
    private static final double MAX_DISCOUNT_PERCENT = 30.0;
    private static final double MAX_VAT_PERCENT = 100.0;

    // Индивидуальный вариант (в одном месте): порог бесплатной обработки, руб.
    public static final double FREE_HANDLING_THRESHOLD = 35_000.0;
    private static final double HANDLING_FEE = 500.0;

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        try {
            System.out.print("Количество (1..10000): ");
            int quantity = parseQuantity(in.nextLine());
            System.out.print("Цена за единицу, руб. (больше 0, до 5000000): ");
            double unitPrice = parseNumber("цена", in.nextLine());
            System.out.print("Скидка, % (0..30): ");
            double discount = parseNumber("скидка", in.nextLine());
            System.out.print("Ставка НДС, % (пусто = " + VAT_RATE + "): ");
            double vat = parseVat(in.nextLine());
            printResult(quantity, unitPrice, discount, vat);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (java.util.NoSuchElementException e) {
            System.out.println("Ошибка: ввод прерван, не все значения введены");
        }
    }

    /** Все проверки диапазонов в одном месте. Возвращает null, если данные корректны. */
    public static String describeError(int quantity, double unitPrice, double discountPercent) {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            return "Ошибка: количество должно быть от " + MIN_QUANTITY + " до " + MAX_QUANTITY + ", получено " + quantity;
        }
        if (!(unitPrice > 0.0) || unitPrice > MAX_UNIT_PRICE) {
            return "Ошибка: цена должна быть больше 0 и не больше " + format(MAX_UNIT_PRICE) + ", получено " + unitPrice;
        }
        if (!(discountPercent >= MIN_DISCOUNT_PERCENT) || discountPercent > MAX_DISCOUNT_PERCENT) {
            return "Ошибка: скидка должна быть от 0 до 30 процентов, получено " + discountPercent;
        }
        return null;
    }

    public static boolean isValid(int quantity, double unitPrice, double discountPercent) {
        return describeError(quantity, unitPrice, discountPercent) == null;
    }

    public static double calculateBase(int quantity, double unitPrice) {
        return roundToKopecks(quantity * unitPrice);
    }

    /** Скидка задаётся в процентах от базовой суммы. Возвращает сумму после скидки. */
    public static double applyDiscount(double base, double discountPercent) {
        return roundToKopecks(base * (1.0 - discountPercent / 100.0));
    }

    /** НДС начисляется на сумму после скидки. Возвращает размер налога, а не итог. */
    public static double calculateVat(double discounted, double vatPercent) {
        return roundToKopecks(discounted * vatPercent / 100.0);
    }

    public static double calculateTotal(int quantity, double unitPrice, double discountPercent, double vatPercent) {
        String error = describeError(quantity, unitPrice, discountPercent);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        if (!(vatPercent >= 0.0) || vatPercent > MAX_VAT_PERCENT) {
            throw new IllegalArgumentException("Ошибка: ставка НДС должна быть от 0 до 100 процентов, получено " + vatPercent);
        }
        double discounted = applyDiscount(calculateBase(quantity, unitPrice), discountPercent);
        return roundToKopecks(discounted + calculateVat(discounted, vatPercent));
    }

    /** Вариант: обработка бесплатна, если сумма после скидки не меньше порога. */
    public static double calculateHandlingFee(double discounted) {
        return discounted >= FREE_HANDLING_THRESHOLD ? 0.0 : HANDLING_FEE;
    }

    // ---------- разбор ввода ----------

    public static int parseQuantity(String text) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: количество не введено");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ошибка: количество должно быть целым числом, получено \"" + value + "\"");
        }
    }

    public static double parseNumber(String name, String text) {
        String value = text == null ? "" : text.trim().replace(',', '.');
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: значение \"" + name + "\" не введено");
        }
        try {
            double number = Double.parseDouble(value);
            if (Double.isNaN(number) || Double.isInfinite(number)) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ошибка: значение \"" + name + "\" должно быть числом, получено \"" + value + "\"");
        }
    }

    private static double parseVat(String text) {
        return text.trim().isEmpty() ? VAT_RATE : parseNumber("ставка НДС", text);
    }

    // ---------- вывод ----------

    private static void printResult(int quantity, double unitPrice, double discount, double vat) {
        double total = calculateTotal(quantity, unitPrice, discount, vat);
        double base = calculateBase(quantity, unitPrice);
        double discounted = applyDiscount(base, discount);
        double fee = calculateHandlingFee(discounted);
        System.out.println("Базовая сумма:    " + format(base) + " руб.");
        System.out.println("После скидки:     " + format(discounted) + " руб.");
        System.out.println("НДС:              " + format(calculateVat(discounted, vat)) + " руб.");
        System.out.println("Итого:            " + format(total) + " руб.");
        System.out.println("Обработка:        " + (fee == 0.0 ? "бесплатно" : format(fee) + " руб."));
    }

    static String format(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static double roundToKopecks(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
