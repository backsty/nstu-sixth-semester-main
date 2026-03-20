package pw.backsty.domain.repository;

import java.util.List;
import java.util.Optional;

import pw.backsty.domain.model.lending.LibraryCard;
import pw.backsty.domain.model.lending.LibraryCardStatus;

/**
 * Репозиторий читательских билетов.
 *
 * <p>
 * Интерфейс принадлежит слою domain — реализации находятся
 * в {@code infrastructure.persistence}.
 */
public interface LibraryCardRepository {

    // ── Запись ───────────────────────────────────────────────────────────────

    /** Сохранить новый билет или обновить существующий. */
    void save(LibraryCard card);

    /** Удалить билет по идентификатору. */
    void delete(String id);

    // ── Чтение ───────────────────────────────────────────────────────────────

    /** Найти по внутреннему ID. */
    Optional<LibraryCard> findById(String id);

    /** Вернуть все читательские билеты. */
    List<LibraryCard> findAll();

    // ── Поиск ────────────────────────────────────────────────────────────────

    /**
     * Найти билет по его номеру.
     * Используется при ручном вводе номера билета.
     */
    Optional<LibraryCard> findByCardNumber(String cardNumber);

    /**
     * Найти билет по ID владельца.
     * У каждого читателя может быть только один активный билет.
     */
    Optional<LibraryCard> findByHolderId(String personId);

    /**
     * Все билеты с указанным статусом.
     * Используется для отображения заблокированных или истёкших.
     */
    List<LibraryCard> findByStatus(LibraryCardStatus status);

    /**
     * Все билеты у которых есть просроченные книги.
     * Используется на экране просрочек.
     */
    List<LibraryCard> findWithOverdueLoans();
}
