package pw.backsty.domain.model.book;

import java.util.Objects;
import java.util.UUID;

import pw.backsty.domain.model.qr.QrCode;

/**
 * Физический экземпляр книги в фонде библиотеки.
 *
 * <p>
 * Каждый экземпляр имеет уникальный инвентарный номер и QR-код.
 * Статус меняется при выдаче, возврате, ремонте и списании
 * (см. {@link BookCopyStatus}).
 */
public class BookCopy {

    private final String id;
    private final String inventoryNumber; // уникальный инв. номер фонда
    private final Book book; // к какому изданию относится
    private BookCopyStatus status;
    private QrCode qrCode;
    private String notes; // заметки о состоянии экземпляра

    public BookCopy(String inventoryNumber, Book book) {
        this.id = UUID.randomUUID().toString();
        this.inventoryNumber = Objects.requireNonNull(inventoryNumber, "Инв. номер не может быть null");
        this.book = Objects.requireNonNull(book, "Книга не может быть null");
        this.status = BookCopyStatus.AVAILABLE;
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Доступен ли экземпляр для выдачи.
     */
    public boolean isAvailable() {
        return status == BookCopyStatus.AVAILABLE;
    }

    /**
     * Краткое отображаемое описание: «Инв.№001 — Алгебра 8 кл. [Доступен]»
     */
    public String getDisplayInfo() {
        return "Инв.№%s — %s [%s]".formatted(
                inventoryNumber, book.getTitle(), status.getDisplayName());
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public Book getBook() {
        return book;
    }

    public BookCopyStatus getStatus() {
        return status;
    }

    public void setStatus(BookCopyStatus v) {
        this.status = Objects.requireNonNull(v, "Статус не может быть null");
    }

    public QrCode getQrCode() {
        return qrCode;
    }

    public void setQrCode(QrCode v) {
        this.qrCode = v;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String v) {
        this.notes = v;
    }

    // ── Object ────────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof BookCopy bc))
            return false;
        return id.equals(bc.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "BookCopy{inv='%s', title='%s', status=%s}"
                .formatted(inventoryNumber, book.getTitle(), status);
    }
}
