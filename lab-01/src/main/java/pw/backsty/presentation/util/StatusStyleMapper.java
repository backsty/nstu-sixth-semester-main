package pw.backsty.presentation.util;

import pw.backsty.domain.model.book.BookCopyStatus;
import pw.backsty.domain.model.lending.LibraryCardStatus;
import pw.backsty.domain.model.lending.LoanStatus;

/**
 * Утилита маппинга статусов доменных объектов в CSS-классы и цвета JavaFX.
 *
 * <p>
 * CSS-классы подключаются в {@code style.css}.
 * Все методы статические — класс не инстанцируется.
 */
public final class StatusStyleMapper {

    private StatusStyleMapper() {
    }

    // ── LoanStatus ────────────────────────────────────────────────────────────

    /**
     * CSS-класс строки таблицы для статуса абонемента.
     *
     * <pre>
     * ACTIVE   → "status-active"   (зелёный)
     * OVERDUE  → "status-overdue"  (красный)
     * RETURNED → "status-returned" (серый)
     * LOST     → "status-lost"     (тёмно-красный)
     * </pre>
     */
    public static String toCssClass(LoanStatus status) {
        if (status == null)
            return "";
        return switch (status) {
            case ACTIVE -> "status-active";
            case OVERDUE -> "status-overdue";
            case RETURNED -> "status-returned";
            case LOST -> "status-lost";
        };
    }

    /**
     * Hex-цвет для текста статуса абонемента (используется в ячейках таблицы).
     */
    public static String toHexColor(LoanStatus status) {
        if (status == null)
            return "#000000";
        return switch (status) {
            case ACTIVE -> "#2E7D32"; // тёмно-зелёный
            case OVERDUE -> "#C62828"; // тёмно-красный
            case RETURNED -> "#757575"; // серый
            case LOST -> "#4A148C"; // тёмно-фиолетовый
        };
    }

    // ── BookCopyStatus ────────────────────────────────────────────────────────

    /**
     * CSS-класс для статуса экземпляра книги.
     *
     * <pre>
     * AVAILABLE  → "copy-available"  (зелёный)
     * ISSUED     → "copy-issued"     (синий)
     * RESERVED   → "copy-reserved"   (оранжевый)
     * REPAIR     → "copy-repair"     (жёлтый)
     * WRITTEN_OFF → "copy-writtenoff" (серый)
     * </pre>
     */
    public static String toCssClass(BookCopyStatus status) {
        if (status == null)
            return "";
        return switch (status) {
            case AVAILABLE -> "copy-available";
            case ISSUED -> "copy-issued";
            case RESERVED -> "copy-reserved";
            case REPAIR -> "copy-repair";
            case WRITTEN_OFF -> "copy-writtenoff";
        };
    }

    /**
     * Hex-цвет для статуса экземпляра книги.
     */
    public static String toHexColor(BookCopyStatus status) {
        if (status == null)
            return "#000000";
        return switch (status) {
            case AVAILABLE -> "#2E7D32"; // зелёный
            case ISSUED -> "#1565C0"; // синий
            case RESERVED -> "#E65100"; // оранжевый
            case REPAIR -> "#F57F17"; // жёлтый
            case WRITTEN_OFF -> "#757575"; // серый
        };
    }

    // ── LibraryCardStatus ─────────────────────────────────────────────────────

    /**
     * CSS-класс для статуса читательского билета.
     *
     * <pre>
     * ACTIVE    → "card-active"    (зелёный)
     * BLOCKED   → "card-blocked"   (красный)
     * EXPIRED   → "card-expired"   (оранжевый)
     * CANCELLED → "card-cancelled" (серый)
     * </pre>
     */
    public static String toCssClass(LibraryCardStatus status) {
        if (status == null)
            return "";
        return switch (status) {
            case ACTIVE -> "card-active";
            case BLOCKED -> "card-blocked";
            case EXPIRED -> "card-expired";
            case CANCELLED -> "card-cancelled";
        };
    }

    /**
     * Алиас для {@link #toCssClass(LibraryCardStatus)}.
     *
     * <p>Используется в {@code LibraryCardController} для явного именования —
     * чтобы при чтении кода было понятно, что речь идёт о CSS-классе билета,
     * а не абонемента или экземпляра (все три перегружают одно имя {@code toCssClass}).
     */
    public static String toCardCssClass(LibraryCardStatus status) {
        return toCssClass(status);
    }

    /**
     * Hex-цвет для статуса читательского билета.
     */
    public static String toHexColor(LibraryCardStatus status) {
        if (status == null)
            return "#000000";
        return switch (status) {
            case ACTIVE -> "#2E7D32"; // зелёный
            case BLOCKED -> "#C62828"; // красный
            case EXPIRED -> "#E65100"; // оранжевый
            case CANCELLED -> "#757575"; // серый
        };
    }
}
