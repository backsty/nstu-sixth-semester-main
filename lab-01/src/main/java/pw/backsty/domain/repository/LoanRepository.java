package pw.backsty.domain.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import pw.backsty.domain.model.lending.Loan;
import pw.backsty.domain.model.lending.LoanStatus;

/**
 * Репозиторий абонементов (записей о выдаче книг).
 *
 * <p>
 * Интерфейс принадлежит слою domain — реализации находятся
 * в {@code infrastructure.persistence}.
 */
public interface LoanRepository {

    // ── Запись ───────────────────────────────────────────────────────────────

    /** Сохранить новый абонемент или обновить существующий. */
    void save(Loan loan);

    // ── Чтение ───────────────────────────────────────────────────────────────

    /** Найти по внутреннему ID. */
    Optional<Loan> findById(String id);

    /** Вернуть все абонементы. */
    List<Loan> findAll();

    // ── Поиск ────────────────────────────────────────────────────────────────

    /**
     * Все абонементы конкретного читателя.
     * Используется для отображения формуляра.
     */
    List<Loan> findByBorrowerId(String personId);

    /**
     * Активные абонементы конкретного читателя (ACTIVE + OVERDUE).
     * Используется для проверки лимита выданных книг.
     */
    List<Loan> findActiveByBorrowerId(String personId);

    /**
     * Все абонементы по конкретному экземпляру книги.
     * Используется для истории конкретного экземпляра.
     */
    List<Loan> findByBookCopyId(String bookCopyId);

    /**
     * Все абонементы с указанным статусом.
     */
    List<Loan> findByStatus(LoanStatus status);

    /**
     * Просроченные абонементы на указанную дату.
     * Возвращает ACTIVE-абонементы у которых dueDate < asOf.
     * Используется сервисом при ежедневной проверке просрочек.
     */
    List<Loan> findOverdue(LocalDate asOf);
}
