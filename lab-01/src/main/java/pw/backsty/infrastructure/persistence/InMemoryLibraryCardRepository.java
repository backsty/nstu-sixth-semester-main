package pw.backsty.infrastructure.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import pw.backsty.domain.model.lending.LibraryCard;
import pw.backsty.domain.model.lending.LibraryCardStatus;
import pw.backsty.domain.repository.LibraryCardRepository;

/**
 * In-memory реализация {@link LibraryCardRepository}.
 *
 * <p>
 * Хранит читательские билеты в {@link ConcurrentHashMap}.
 * Используется в лабораторной работе вместо базы данных.
 */
public class InMemoryLibraryCardRepository implements LibraryCardRepository {

    private final Map<String, LibraryCard> store = new ConcurrentHashMap<>();

    // ── Запись ───────────────────────────────────────────────────────────────

    @Override
    public void save(LibraryCard card) {
        store.put(card.getId(), card);
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    // ── Чтение ───────────────────────────────────────────────────────────────

    @Override
    public Optional<LibraryCard> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<LibraryCard> findAll() {
        return new ArrayList<>(store.values());
    }

    // ── Поиск ────────────────────────────────────────────────────────────────

    @Override
    public Optional<LibraryCard> findByCardNumber(String cardNumber) {
        return store.values().stream()
                .filter(c -> c.getCardNumber().equalsIgnoreCase(cardNumber))
                .findFirst();
    }

    @Override
    public Optional<LibraryCard> findByHolderId(String personId) {
        return store.values().stream()
                .filter(c -> c.getHolder().getId().equals(personId))
                .findFirst();
    }

    @Override
    public List<LibraryCard> findByStatus(LibraryCardStatus status) {
        return store.values().stream()
                .filter(c -> c.getStatus() == status)
                .toList();
    }

    @Override
    public List<LibraryCard> findWithOverdueLoans() {
        return store.values().stream()
                .filter(LibraryCard::hasOverdueLoans)
                .toList();
    }
}
