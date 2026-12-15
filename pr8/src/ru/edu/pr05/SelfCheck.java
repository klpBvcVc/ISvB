package ru.edu.pr05;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class SelfCheck {
    private static int passed;

    private static void check(String label, boolean ok) {
        if (!ok) throw new AssertionError(label);
        System.out.println("PASS " + label);
        passed++;
    }

    private static void expect(String label, Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            if (!type.isInstance(ex)) throw ex;
            check(label, true);
            return;
        }
        throw new AssertionError(label + " — ожидалось исключение " + type.getSimpleName());
    }

    private static final LocalDate DATE = LocalDate.of(2026, 10, 10);

    private static BusinessTrip at(TripStatus status) {
        BusinessTrip t = new BusinessTrip("T", DATE, DATE);
        if (status == TripStatus.DRAFT) return t;
        t.submit();
        switch (status) {
            case REJECTED -> t.reject("Нет бюджета");
            case APPROVED -> t.approve();
            case CANCELLED -> t.cancel();
            case COMPLETED -> { t.approve(); t.complete(DATE.plusDays(1)); }
            default -> { }
        }
        return t;
    }

    private static void transitions() {
        // Столбцы соответствуют submit, approve, reject, cancel, complete.
        TripStatus s = TripStatus.SUBMITTED, a = TripStatus.APPROVED, r = TripStatus.REJECTED;
        TripStatus c = TripStatus.CANCELLED, f = TripStatus.COMPLETED;
        TripStatus[][] targets = {
            {s, null, null, c, null},
            {null, a, r, c, null},
            {null, null, null, c, f},
            new TripStatus[5], new TripStatus[5], new TripStatus[5]
        };
        String[] names = {"submit", "approve", "reject", "cancel", "complete"};
        for (TripStatus from : TripStatus.values()) {
            for (int i = 0; i < names.length; i++) {
                BusinessTrip t = at(from);
                Runnable[] commands = {t::submit, t::approve, () -> t.reject("Нет бюджета"),
                                       t::cancel, () -> t.complete(DATE.plusDays(1))};
                TripStatus target = targets[from.ordinal()][i];
                String label = from + " → " + names[i];
                try {
                    commands[i].run();
                    check(label, target != null && t.getStatus() == target);
                } catch (IllegalStateException ex) {
                    check(label + " запрещено", target == null && t.getStatus() == from);
                }
            }
        }
    }

    public static void main(String[] args) {
        var bad = IllegalArgumentException.class;
        expect("пустой id", bad, () -> new BusinessTrip(" ", DATE, DATE));
        expect("нет даты", bad, () -> new BusinessTrip("T", null, DATE));
        expect("даты наоборот", bad, () -> new BusinessTrip("T", DATE, DATE.minusDays(1)));
        check("один день", at(TripStatus.DRAFT).getStatus() == TripStatus.DRAFT);
        check("35 дней", new BusinessTrip("T", DATE, DATE.plusDays(34)).getStatus() == TripStatus.DRAFT);
        expect("36 дней", bad, () -> new BusinessTrip("T", DATE, DATE.plusDays(35)));
        BusinessTrip t = at(TripStatus.SUBMITTED);
        expect("нет причины", bad, () -> t.reject(null));
        expect("9 символов с пробелами по краям", bad, () -> t.reject(" 123456789 "));
        check("ошибка не меняет заявку", t.getRejectionReason() == null && t.getStatus() == TripStatus.SUBMITTED);
        t.reject(" 1234567890 ");
        check("10 символов", "1234567890".equals(t.getRejectionReason()) && t.getStatus() == TripStatus.REJECTED);
        BusinessTrip a = at(TripStatus.APPROVED);
        expect("в последний день", IllegalStateException.class, () -> a.complete(DATE));
        a.complete(DATE.plusDays(1));
        check("на следующий день", a.getStatus() == TripStatus.COMPLETED);
        transitions();
        BusinessTripService service = new BusinessTripService();
        String prefix = "A;2026-10-10;2026-10-11;";
        expect("ошибочная дата", DateTimeParseException.class, () -> service.applyRow("A;2026-02-30;2026-03-01;SUBMIT"));
        expect("неизвестная команда", bad, () -> service.applyRow(prefix + "SET"));
        check("нет лишних черновиков", service.findByStatus(TripStatus.DRAFT).isEmpty());
        service.applyRow(prefix + "SUBMIT");
        expect("повторный id", bad, () -> service.create("A", DATE, DATE));
        expect("смена дат", bad, () -> service.applyRow("A;2026-10-10;2026-10-15;APPROVE"));
        service.applyRow(prefix + "APPROVE");
        check("цепочка CSV", service.applyRow(prefix + "COMPLETE:2026-10-12").getStatus() == TripStatus.COMPLETED);
        System.out.println("Итого пройдено " + passed);
    }
}
