package pw.backsty.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pw.backsty.domain.model.book.BookCopy;
import pw.backsty.domain.model.book.BookCopyStatus;
import pw.backsty.domain.model.lending.LibraryCard;
import pw.backsty.domain.model.lending.LibraryCardStatus;
import pw.backsty.domain.model.lending.Loan;
import pw.backsty.domain.model.lending.LoanStatus;
import pw.backsty.domain.model.person.Person;
import pw.backsty.domain.repository.LibraryCardRepository;
import pw.backsty.domain.repository.LoanRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Сервис управления выдачей и приёмом литературы.
 */
public class LendingService {

    private static final Logger log = LoggerFactory.getLogger(LendingService.class);

    public static final int DEFAULT_LOAN_DAYS = 14;
    public static final int MAX_ACTIVE_LOANS  = 5;

    private final LoanRepository loanRepository;
    private final LibraryCardRepository cardRepository;
    private final NotificationService notificationService;

    public LendingService(LoanRepository loanRepository,
                          LibraryCardRepository cardRepository,
                          NotificationService notificationService) {
        this.loanRepository      = Objects.requireNonNull(loanRepository);
        this.cardRepository      = Objects.requireNonNull(cardRepository);
        this.notificationService = Objects.requireNonNull(notificationService);
    }

    // ── Выдача ────────────────────────────────────────────────────────────────

    public Loan issueCopy(BookCopy copy, LibraryCard card, int daysCount) {
        Objects.requireNonNull(copy, "Экземпляр книги не может быть null");
        Objects.requireNonNull(card, "Читательский билет не может быть null");

        validateCardForIssue(card);
        validateCopyForIssue(copy);
        validateActiveLoanLimit(card);

        int days = daysCount > 0 ? daysCount : DEFAULT_LOAN_DAYS;
        LocalDate today = LocalDate.now();
        LocalDate due   = today.plusDays(days);

        Loan loan = new Loan(copy, card.getHolder(), today, due);

        copy.setStatus(BookCopyStatus.ISSUED);
        card.addLoan(loan);

        loanRepository.save(loan);
        cardRepository.save(card);

        log.info("Выдача: инв.№{} («{}») → {} (до {})",
                copy.getInventoryNumber(), copy.getBook().getTitle(),
                card.getHolder().getShortName(), due);
        return loan;
    }

    // ── Возврат ───────────────────────────────────────────────────────────────

    /**
     * Принять возвращённую книгу.
     *
     * <p><b>Важно:</b> возврат книги НЕ снимает блокировку с билета автоматически.
     * Библиотекарь снимает блокировку вручную через {@link #unblockCard(LibraryCard)}.
     */
    public void returnCopy(Loan loan) {
        Objects.requireNonNull(loan, "Абонемент не может быть null");

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new IllegalStateException("Абонемент уже закрыт: " + loan.getId());
        }
        if (loan.getStatus() == LoanStatus.LOST) {
            throw new IllegalStateException("Нельзя вернуть утерянную книгу: " + loan.getId());
        }

        loan.returnBook(LocalDate.now());
        loan.getBookCopy().setStatus(BookCopyStatus.AVAILABLE);
        loanRepository.save(loan);

        log.info("Возврат: инв.№{} («{}») от {}",
                loan.getBookCopy().getInventoryNumber(),
                loan.getBookCopy().getBook().getTitle(),
                loan.getBorrower().getShortName());
    }

    // ── Продление абонемента ──────────────────────────────────────────────────

    public void extendLoan(Loan loan, int additionalDays) {
        Objects.requireNonNull(loan, "Абонемент не может быть null");
        if (additionalDays <= 0) {
            throw new IllegalArgumentException("Количество дней должно быть > 0");
        }
        if (loan.getStatus() == LoanStatus.OVERDUE) {
            throw new IllegalStateException(
                    "Нельзя продлить просроченный абонемент: сначала верните книгу");
        }

        LocalDate newDue = loan.getDueDate().plusDays(additionalDays);
        loan.extend(newDue);
        loanRepository.save(loan);

        log.info("Продление абонемента: инв.№{} до {}",
                loan.getBookCopy().getInventoryNumber(), newDue);
    }

    // ── Просрочки ─────────────────────────────────────────────────────────────

    public List<Loan> processOverdueLoans() {
        List<Loan> overdue = loanRepository.findOverdue(LocalDate.now());

        overdue.forEach(loan -> {
            loan.markOverdue();
            loanRepository.save(loan);
            notificationService.sendOverdueNotification(loan);

            cardRepository.findByHolderId(loan.getBorrower().getId())
                    .ifPresent(card -> {
                        if (card.getStatus() == LibraryCardStatus.ACTIVE) {
                            card.setStatus(LibraryCardStatus.BLOCKED);
                            cardRepository.save(card);
                            log.warn("Билет заблокирован за просрочку: {} ({})",
                                    card.getCardNumber(), card.getHolder().getShortName());
                        }
                    });
        });

        log.info("Обработка просрочек: {} абонементов", overdue.size());
        return overdue;
    }

    // ── Читательские билеты ───────────────────────────────────────────────────

    public LibraryCard issueLibraryCard(Person person, String cardNumber) {
        Objects.requireNonNull(person,     "Читатель не может быть null");
        Objects.requireNonNull(cardNumber, "Номер билета не может быть null");

        // Проверяем уникальность номера билета
        cardRepository.findByCardNumber(cardNumber).ifPresent(existing -> {
            throw new IllegalStateException(
                    "Билет с номером «%s» уже существует (владелец: %s)"
                            .formatted(cardNumber, existing.getHolder().getShortName()));
        });

        // Проверяем, нет ли уже активного билета у этого читателя
        cardRepository.findByHolderId(person.getId()).ifPresent(existing -> {
            if (existing.getStatus() != LibraryCardStatus.CANCELLED) {
                throw new IllegalStateException(
                        "У читателя уже есть билет: " + existing.getCardNumber());
            }
        });

        LibraryCard card = new LibraryCard(cardNumber, person, LocalDate.now());
        cardRepository.save(card);

        log.info("Оформлен билет №{} для {}", cardNumber, person.getShortName());
        return card;
    }

    /**
     * Продлить срок действия читательского билета.
     *
     * <p>Продление добавляет 1 год к текущему сроку действия
     * (не к сегодняшней дате). Пример: срок до 2027-03-01 → станет 2028-03-01.
     */
    public void renewLibraryCard(LibraryCard card) {
        Objects.requireNonNull(card, "Читательский билет не может быть null");

        LocalDate before = card.getExpiryDate();
        card.renew();
        cardRepository.save(card);

        log.info("Билет №{} продлён: {} → {}",
                card.getCardNumber(), before, card.getExpiryDate());
    }

    /**
     * Продлить срок действия читательского билета до указанной даты.
     *
     * <p>Перегрузка с явной датой — используется когда библиотекарь
     * выбирает срок вручную через диалог с DatePicker.
     *
     * @param card      читательский билет
     * @param newExpiry новая дата истечения (должна быть в будущем)
     * @throws IllegalArgumentException если newExpiry раньше завтрашнего дня
     */
    public void renewLibraryCard(LibraryCard card, LocalDate newExpiry) {
        Objects.requireNonNull(card,      "Читательский билет не может быть null");
        Objects.requireNonNull(newExpiry, "Новый срок не может быть null");

        if (!newExpiry.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Новый срок должен быть не раньше завтрашнего дня: " + newExpiry);
        }

        LocalDate before = card.getExpiryDate();
        card.setExpiryDate(newExpiry);
        if (card.getStatus() == LibraryCardStatus.EXPIRED) {
            card.setStatus(LibraryCardStatus.ACTIVE);
        }
        cardRepository.save(card);

        log.info("Билет №{} продлён вручную: {} → {}",
                card.getCardNumber(), before, newExpiry);
    }

    /**
     * Пометить книгу по абонементу как утерянную.
     *
     * <p>Абонемент переводится в статус {@code LOST},
     * экземпляр — в статус {@code WRITTEN_OFF} (списан с фонда).
     *
     * @param loan активный или просроченный абонемент
     * @throws IllegalStateException если абонемент уже закрыт или уже утерян
     */
    public void markLost(Loan loan) {
        Objects.requireNonNull(loan, "Абонемент не может быть null");

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new IllegalStateException(
                    "Нельзя отметить как утерянную: абонемент уже закрыт (RETURNED)");
        }
        if (loan.getStatus() == LoanStatus.LOST) {
            throw new IllegalStateException(
                    "Абонемент уже отмечен как утерянный");
        }

        loan.markLost();
        loan.getBookCopy().setStatus(BookCopyStatus.WRITTEN_OFF);
        loanRepository.save(loan);

        log.warn("Книга признана утерянной: инв.№{} («{}») — {}",
                loan.getBookCopy().getInventoryNumber(),
                loan.getBookCopy().getBook().getTitle(),
                loan.getBorrower().getShortName());
    }

    /**
     * Аннулировать читательский билет (читатель выбыл).
     *
     * @throws IllegalStateException если есть невозвращённые книги
     */
    public void cancelLibraryCard(LibraryCard card) {
        Objects.requireNonNull(card, "Читательский билет не может быть null");

        if (!card.getActiveLoans().isEmpty()) {
            throw new IllegalStateException(
                    "Нельзя аннулировать билет: есть невозвращённые книги (%d шт.)"
                            .formatted(card.getActiveLoans().size()));
        }

        card.setStatus(LibraryCardStatus.CANCELLED);
        cardRepository.save(card);

        log.info("Билет №{} аннулирован ({})",
                card.getCardNumber(), card.getHolder().getShortName());
    }

    /**
     * Снять блокировку с читательского билета вручную (решение библиотекаря).
     *
     * <p>Можно разблокировать только билет со статусом BLOCKED.
     * Статусы EXPIRED и CANCELLED не разблокируются этим методом.
     *
     * @throws IllegalStateException если билет не заблокирован
     */
    public void unblockCard(LibraryCard card) {
        Objects.requireNonNull(card, "Читательский билет не может быть null");

        if (card.getStatus() != LibraryCardStatus.BLOCKED) {
            throw new IllegalStateException(
                    "Билет не заблокирован (статус: %s)".formatted(card.getStatus()));
        }

        card.setStatus(LibraryCardStatus.ACTIVE);
        cardRepository.save(card);

        log.info("Блокировка снята вручную: билет №{} ({})",
                card.getCardNumber(), card.getHolder().getShortName());
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private void validateCardForIssue(LibraryCard card) {
        if (card.isBlocked()) {
            throw new IllegalStateException(
                    "Читательский билет недействителен (статус: %s): %s"
                            .formatted(card.getStatus(), card.getCardNumber()));
        }
        if (card.isExpired()) {
            card.setStatus(LibraryCardStatus.EXPIRED);
            cardRepository.save(card);
            throw new IllegalStateException(
                    "Срок действия билета истёк %s: продлите билет"
                            .formatted(card.getExpiryDate()));
        }
    }

    private void validateCopyForIssue(BookCopy copy) {
        if (!copy.isAvailable()) {
            throw new IllegalStateException(
                    "Экземпляр недоступен для выдачи (статус: %s): инв.№%s"
                            .formatted(copy.getStatus(), copy.getInventoryNumber()));
        }
    }

    private void validateActiveLoanLimit(LibraryCard card) {
        int active = loanRepository.findActiveByBorrowerId(card.getHolder().getId()).size();
        if (active >= MAX_ACTIVE_LOANS) {
            throw new IllegalStateException(
                    "Превышен лимит книг на руках: %d из %d"
                            .formatted(active, MAX_ACTIVE_LOANS));
        }
    }
}
