package ru.edu.pr01;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Самопроверка OrderCalculator: исходная проверка из задания, граничные значения
 * и data-driven прогон data/sample.csv. На защите должны быть только PASS.
 */
public class SelfCheck {
    private static final String SAMPLE_FILE = "data/sample.csv";
    private static final double EPS = 0.001;
    private static final double VAT = 20.0;

    private static int total = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        checkStarterCase();
        checkTypical();
        checkQuantityBoundaries();
        checkPriceBoundaries();
        checkDiscountBoundaries();
        checkBadInput();
        checkRepeatAndFormat();
        checkVariant();
        runDataDriven();
        System.out.println(failed == 0 ? "PASS" : "FAIL");
        System.out.println("Итого: " + (total - failed) + "/" + total);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // исходная проверка из задания
    private static void checkStarterCase() {
        expect("base/1 2 * 100 = 200", OrderCalculator.calculateBase(2, 100.0) == 200.0);
        double sum = OrderCalculator.calculateTotal(2, 100.0, 10.0, 20.0);
        expect("base/2 (200 - 10%) + 20% НДС = 216", Math.abs(sum - 216.0) < EPS);
    }

    // корректное типовое значение
    private static void checkTypical() {
        double sum = OrderCalculator.calculateTotal(12, 2490.50, 5.0, VAT);
        expectNear("typical/1 12 x 2490.50, скидка 5%, НДС 20% = 34070.04", 34070.04, sum);
        expect("typical/2 isValid(12; 2490.50; 5)", OrderCalculator.isValid(12, 2490.50, 5.0));
    }

    // нижняя и верхняя граница количества: 1 и 10000 включены, 0 и 10001 нет
    private static void checkQuantityBoundaries() {
        expect("qty/1 1 допустимо", OrderCalculator.isValid(1, 100.0, 0.0));
        expect("qty/2 10000 допустимо", OrderCalculator.isValid(10_000, 100.0, 0.0));
        expect("qty/3 0 недопустимо", !OrderCalculator.isValid(0, 100.0, 0.0));
        expect("qty/4 10001 недопустимо", !OrderCalculator.isValid(10_001, 100.0, 0.0));
        expect("qty/5 -5 недопустимо", !OrderCalculator.isValid(-5, 100.0, 0.0));
    }

    // цена: строго больше 0, максимум 5000000 включительно
    private static void checkPriceBoundaries() {
        expect("price/1 0.01 допустимо", OrderCalculator.isValid(1, 0.01, 0.0));
        expect("price/2 0 недопустимо", !OrderCalculator.isValid(1, 0.0, 0.0));
        expect("price/3 -20 недопустимо", !OrderCalculator.isValid(1, -20.0, 0.0));
        expect("price/4 5000000 допустимо", OrderCalculator.isValid(1, 5_000_000.0, 0.0));
        expect("price/5 5000000.01 недопустимо", !OrderCalculator.isValid(1, 5_000_000.01, 0.0));
    }

    // скидка: 0 и 30 включены, 30.01 и -0.01 нет
    private static void checkDiscountBoundaries() {
        expect("discount/1 0 допустимо", OrderCalculator.isValid(1, 100.0, 0.0));
        expect("discount/2 30 допустимо", OrderCalculator.isValid(1, 100.0, 30.0));
        expect("discount/3 30.01 недопустимо", !OrderCalculator.isValid(1, 100.0, 30.01));
        expect("discount/4 -0.01 недопустимо", !OrderCalculator.isValid(1, 100.0, -0.01));
        expect("discount/5 NaN недопустимо", !OrderCalculator.isValid(1, 100.0, Double.NaN));
    }

    // пустое значение и неверный формат: контролируемая ошибка, а не исключение другого типа
    private static void checkBadInput() {
        expectQuantityError("input/1 пустое количество", "Ошибка: количество не введено", "  ");
        expectQuantityError("input/2 количество abc", "Ошибка: количество должно быть целым числом", "abc");
        expectQuantityError("input/3 дробное количество", "Ошибка: количество должно быть целым числом", "2.5");
        expectNumberError("input/4 пустая цена", "Ошибка: значение \"цена\" не введено", "");
        expectNumberError("input/5 цена 12x", "Ошибка: значение \"цена\" должно быть числом", "12x");
        expectNumberError("input/6 NaN как цена", "Ошибка: значение \"цена\" должно быть числом", "NaN");
    }

    // повтор данных и запись с запятой: результат тот же
    private static void checkRepeatAndFormat() {
        double first = OrderCalculator.calculateTotal(3, 99.99, 10.0, VAT);
        double second = OrderCalculator.calculateTotal(3, 99.99, 10.0, VAT);
        expect("repeat/1 повторный расчёт даёт то же", first == second);
        expect("repeat/2 запятая как разделитель", OrderCalculator.parseNumber("цена", "99,99") == 99.99);
    }

    // индивидуальный вариант: порог бесплатной обработки
    private static void checkVariant() {
        double threshold = OrderCalculator.FREE_HANDLING_THRESHOLD;
        expect("variant/1 ровно на пороге бесплатно", OrderCalculator.calculateHandlingFee(threshold) == 0.0);
        expect("variant/2 на копейку ниже порога платно", OrderCalculator.calculateHandlingFee(threshold - 0.01) > 0.0);
    }

    // ---------- вспомогательные методы ----------

    private static void expect(String name, boolean ok) {
        total++;
        if (!ok) {
            failed++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + name);
    }

    private static void expectNear(String name, double expected, double actual) {
        total++;
        boolean ok = Math.abs(expected - actual) < EPS;
        if (!ok) {
            failed++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + name + (ok ? "" : ": получено " + actual));
    }

    private static void expectQuantityError(String name, String expectedStart, String text) {
        String message = null;
        try {
            OrderCalculator.parseQuantity(text);
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        }
        reportError(name, expectedStart, message);
    }

    private static void expectNumberError(String name, String expectedStart, String text) {
        String message = null;
        try {
            OrderCalculator.parseNumber("цена", text);
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        }
        reportError(name, expectedStart, message);
    }

    private static void reportError(String name, String expectedStart, String message) {
        total++;
        boolean ok = message != null && message.startsWith(expectedStart);
        if (!ok) {
            failed++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + name + (ok ? "" : ": сообщение " + message));
    }

    // ---------- data-driven ----------

    /** Формат строки: quantity;unitPrice;discountPercent;expected (OK:сумма или ERROR). */
    private static void runDataDriven() {
        List<String> lines;
        try {
            lines = Files.readAllLines(Paths.get(SAMPLE_FILE), StandardCharsets.UTF_8);
        } catch (IOException e) {
            expect("data/файл " + SAMPLE_FILE + " читается", false);
            return;
        }
        int number = 0;
        for (String line : lines) {
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("quantity;")) {
                continue;
            }
            number++;
            String problem = checkDataLine(line);
            total++;
            if (problem != null) {
                failed++;
            }
            System.out.println((problem == null ? "PASS" : "FAIL") + " data/" + number + (problem == null ? "" : ": " + problem));
        }
    }

    private static String checkDataLine(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            return "ожидалось 4 значения, получено " + parts.length;
        }
        String expected = parts[3];
        try {
            int quantity = OrderCalculator.parseQuantity(parts[0]);
            double price = OrderCalculator.parseNumber("цена", parts[1]);
            double discount = OrderCalculator.parseNumber("скидка", parts[2]);
            double sum = OrderCalculator.calculateTotal(quantity, price, discount, VAT);
            if (!expected.startsWith("OK:")) {
                return "ожидалась ошибка, получено " + OrderCalculator.format(sum);
            }
            return OrderCalculator.format(sum).equals(expected.substring(3)) ? null
                    : "ожидалось " + expected.substring(3) + ", получено " + OrderCalculator.format(sum);
        } catch (IllegalArgumentException e) {
            return expected.equals("ERROR") ? null : "неожиданная ошибка: " + e.getMessage();
        }
    }
}
