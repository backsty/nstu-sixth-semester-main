package pw.backsty.domain.model.lending;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import pw.backsty.domain.model.book.BookCopy;
import pw.backsty.domain.model.person.Person;

/**
 * Абонемент — факт выдачи физического экземпляра книги читателю.
 *
 * <p>
 * Хранит полную историю изменений статуса через список
 * {@link LoanHistoryEntry} — это и есть «формуляр» по данной выдаче.
 *
 * <p>
 * Жизненный цикл:
 *
 * <pre>
 *   ACTIVE → RETURNED   (возврат в срок или с просрочкой)
 *   ACTIVE → OVERDUE    (автоматически при проверке просрочек)
 *   OVERDUE → RETURNED  (возврат после просрочки)
 *   ACTIVE / OVERDUE → LOST (утеря)
 * </pre>
 */
public class Loan {

    private final String id;
    private final BookCopy bookCopy;
    private final Person borrower;
    private final LocalDate issuedDate;
    private LocalDate dueDate;
    private LocalDate returnedDate;
    private LoanStatus status;

    private final List<LoanHistoryEntry> history = new ArrayList<>();

    public Loan(BookCopy bookCopy, Person borrower,
            LocalDate issuedDate, LocalDate dueDate) {
        this.id = UUID.randomUUID().toString();
        this.bookCopy = Objects.requireNonNull(bookCopy, "Экземпляр не может быть null");
        this.borrower = Objects.requireNonNull(borrower, "Читатель не может быть null");
        this.issuedDate = Objects.requireNonNull(issuedDate, "Дата выдачи не может быть null");
        this.dueDate = Objects.requireNonNull(dueDate, "Срок возврата не может быть null");
        this.status = LoanStatus.ACTIVE;

        addHistoryEntry("Выдача: «%s»".formatted(bookCopy.getBook().getTitle()));
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Зафиксировать возврат книги.
     *
     * @param returnDate фактическая дата возврата
     */
    public void returnBook(LocalDate returnDate) {
        Objects.requireNonNull(returnDate, "Дата возврата не может быть null");
        this.returnedDate = returnDate;
        this.status = LoanStatus.RETURNED;

        boolean late = returnDate.isAfter(dueDate);
        addHistoryEntry(late
                ? "Возврат с просрочкой (срок был: %s)".formatted(dueDate)
                : "Своевременный возврат");
    }

    /**
     * Продлить срок выдачи.
     *
     * @param newDueDate новый срок возврата
     * @throws IllegalStateException если абонемент уже закрыт
     */
    public void extend(LocalDate newDueDate) {
        Objects.requireNonNull(newDueDate, "Новый срок не может быть null");
        if (status == LoanStatus.RETURNED || status == LoanStatus.LOST) {
            throw new IllegalStateException(
                    "Нельзя продлить закрытый абонемент (статус: %s)".formatted(status));
        }
        LocalDate old = this.dueDate;
        this.dueDate = newDueDate;
        this.status = LoanStatus.ACTIVE;
        addHistoryEntry("Срок продлён: %s → %s".formatted(old, newDueDate));
    }

    /**
     * Пометить абонемент как просроченный.
     * Вызывается сервисом при автоматической проверке.
     */
    public void markOverdue() {
        if (status != LoanStatus.ACTIVE)
            return;
        this.status = LoanStatus.OVERDUE;
        addHistoryEntry("Зафиксирована просрочка (срок: %s)".formatted(dueDate));
    }

    /**
     * Пометить книгу как утерянную.
     */
    public void markLost() {
        this.status = LoanStatus.LOST;
        addHistoryEntry("Книга признана утерянной");
    }

    /**
     * Просрочен ли абонемент на сегодняшний день.
     */
    public boolean isOverdue() {
        return returnedDate == null && LocalDate.now().isAfter(dueDate);
    }

    /**
     * Количество дней просрочки (0 если нет просрочки).
     */
    public long getOverdueDays() {
        if (!isOverdue())
            return 0;
        LocalDate end = returnedDate != null ? returnedDate : LocalDate.now();
        return ChronoUnit.DAYS.between(dueDate, end);
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private void addHistoryEntry(String note) {
        history.add(new LoanHistoryEntry(LocalDateTime.now(), status, note));
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public BookCopy getBookCopy() {
        return bookCopy;
    }

    public Person getBorrower() {
        return borrower;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Установить срок возврата напрямую.
     * Используется только в {@link pw.backsty.DataInitializer} для создания
     * демонстрационных просроченных абонементов с реальными прошедшими датами.
     */
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = Objects.requireNonNull(dueDate, "Срок возврата не может быть null");
    }

    public LocalDate getReturnedDate() {
        return returnedDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public List<LoanHistoryEntry> getHistory() {
        return Collections.unmodifiableList(history);
    }

    // ── Object ────────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Loan l))
            return false;
        return id.equals(l.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Loan{id='%s', borrower='%s', book='%s', status=%s}".formatted(
                id, borrower.getShortName(),
                bookCopy.getBook().getTitle(), status);
    }
}
