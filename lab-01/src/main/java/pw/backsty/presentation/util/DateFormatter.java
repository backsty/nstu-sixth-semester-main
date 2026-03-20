package pw.backsty.presentation.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Утилита форматирования дат для отображения в UI.
 *
 * <p>
 * Все методы статические — класс не инстанцируется.
 */
public final class DateFormatter {

    private static final Locale RU = Locale.of("ru", "RU");

    private static final DateTimeFormatter DATE_FULL = DateTimeFormatter.ofPattern("d MMMM yyyy", RU); // «21 февраля
                                                                                                       // 2025»

    private static final DateTimeFormatter DATE_SHORT = DateTimeFormatter.ofPattern("dd.MM.yyyy", RU); // «21.02.2025»

    private static final DateTimeFormatter DATETIME_SHORT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", RU); // «21.02.2025
                                                                                                                 // 14:30»

    private DateFormatter() {
    }

    // ── LocalDate ─────────────────────────────────────────────────────────────

    /**
     * Полный формат: «21 февраля 2025».
     * Используется в заголовках и диалогах.
     */
    public static String formatFull(LocalDate date) {
        if (date == null)
            return "—";
        return date.format(DATE_FULL);
    }

    /**
     * Краткий формат: «21.02.2025».
     * Используется в таблицах.
     */
    public static String formatShort(LocalDate date) {
        if (date == null)
            return "—";
        return date.format(DATE_SHORT);
    }

    /**
     * Дата возврата с индикатором просрочки.
     * Если dueDate в прошлом и книга не возвращена — добавляет «(просрочено N
     * дн.)».
     *
     * @param dueDate      срок возврата
     * @param returnedDate фактическая дата возврата (null если ещё не вернули)
     */
    public static String formatDueDate(LocalDate dueDate, LocalDate returnedDate) {
        if (dueDate == null)
            return "—";

        String base = formatShort(dueDate);
        if (returnedDate != null)
            return base;

        long overdueDays = LocalDate.now().toEpochDay() - dueDate.toEpochDay();
        if (overdueDays > 0) {
            return "%s (просрочено %d дн.)".formatted(base, overdueDays);
        }
        return base;
    }

    // ── LocalDateTime ─────────────────────────────────────────────────────────

    /**
     * Формат даты и времени: «21.02.2025 14:30».
     * Используется в формуляре (история абонемента).
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null)
            return "—";
        return dateTime.format(DATETIME_SHORT);
    }
}
