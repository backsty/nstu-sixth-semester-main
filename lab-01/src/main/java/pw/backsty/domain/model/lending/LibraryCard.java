package pw.backsty.domain.model.lending;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import pw.backsty.domain.model.person.Person;
import pw.backsty.domain.model.qr.QrCode;

/**
 * Читательский билет — документ, дающий право пользования библиотекой.
 *
 * <p>
 * Каждый билет имеет уникальный номер и QR-код для быстрой
 * идентификации при выдаче и приёме книг.
 *
 * <p>
 * Хранит полную историю всех выдач ({@link Loan}) — это и есть
 * «формуляр читателя».
 *
 * <p>
 * Жизненный цикл:
 *
 * <pre>
 *   ACTIVE → BLOCKED    (есть просроченные книги или нарушение)
 *   ACTIVE → EXPIRED    (истёк срок действия)
 *   BLOCKED → ACTIVE    (книги возвращены, блокировка снята)
 *   EXPIRED → ACTIVE    (продление срока)
 *   ACTIVE / BLOCKED → CANCELLED (читатель выбыл)
 * </pre>
 */
public class LibraryCard {

    private final String id;
    private final String cardNumber;
    private final Person holder;
    private final LocalDate issuedDate;
    private LocalDate expiryDate;
    private LibraryCardStatus status;
    private QrCode qrCode;

    private final List<Loan> loanHistory = new ArrayList<>();

    public LibraryCard(String cardNumber, Person holder, LocalDate issuedDate) {
        this.id = UUID.randomUUID().toString();
        this.cardNumber = Objects.requireNonNull(cardNumber, "Номер билета не может быть null");
        this.holder = Objects.requireNonNull(holder, "Владелец не может быть null");
        this.issuedDate = Objects.requireNonNull(issuedDate, "Дата выдачи не может быть null");
        this.expiryDate = issuedDate.plusYears(1);
        this.status = LibraryCardStatus.ACTIVE;
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Добавить абонемент в историю читателя.
     */
    public void addLoan(Loan loan) {
        loanHistory.add(Objects.requireNonNull(loan, "Абонемент не может быть null"));
    }

    /**
     * Список активных (не закрытых) абонементов.
     */
    public List<Loan> getActiveLoans() {
        return loanHistory.stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE
                        || l.getStatus() == LoanStatus.OVERDUE)
                .toList();
    }

    /**
     * Есть ли хотя бы одна просроченная книга.
     */
    public boolean hasOverdueLoans() {
        return loanHistory.stream().anyMatch(Loan::isOverdue);
    }

    /**
     * Количество книг, сейчас на руках у читателя.
     */
    public int getBooksOnHandCount() {
        return getActiveLoans().size();
    }

    /**
     * Истёк ли срок действия билета на сегодняшний день.
     */
    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    /**
     * Заблокирован ли билет для новых выдач.
     * Блокировка — если статус BLOCKED, EXPIRED или CANCELLED.
     */
    public boolean isBlocked() {
        return status != LibraryCardStatus.ACTIVE;
    }

    /**
     * Продлить срок действия билета на 1 год.
     *
     * <p>Логика продления:
     * <ul>
     *   <li>Если билет ещё действует — прибавляем 1 год к текущему {@code expiryDate}.
     *       Пример: срок до 2027-03-01, продлеваем сегодня (2026-02-28) → 2028-03-01.</li>
     *   <li>Если срок уже истёк — прибавляем 1 год к сегодняшней дате.</li>
     * </ul>
     * Таким образом читатель не теряет уже оплаченное время.
     */
    public void renew() {
        LocalDate base = expiryDate.isBefore(LocalDate.now())
                ? LocalDate.now()  // истёк — считаем от сегодня
                : expiryDate;      // ещё действует — добавляем к текущему сроку
        this.expiryDate = base.plusYears(1);

        if (status == LibraryCardStatus.EXPIRED) {
            this.status = LibraryCardStatus.ACTIVE;
        }
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public Person getHolder() {
        return holder;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate v) {
        this.expiryDate = Objects.requireNonNull(v);
    }

    public LibraryCardStatus getStatus() {
        return status;
    }

    public void setStatus(LibraryCardStatus v) {
        this.status = Objects.requireNonNull(v);
    }

    public QrCode getQrCode() {
        return qrCode;
    }

    public void setQrCode(QrCode v) {
        this.qrCode = v;
    }

    public List<Loan> getLoanHistory() {
        return Collections.unmodifiableList(loanHistory);
    }

    // ── Object ────────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof LibraryCard lc))
            return false;
        return id.equals(lc.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "LibraryCard{cardNumber='%s', holder='%s', status=%s}".formatted(
                cardNumber, holder.getShortName(), status);
    }
}
