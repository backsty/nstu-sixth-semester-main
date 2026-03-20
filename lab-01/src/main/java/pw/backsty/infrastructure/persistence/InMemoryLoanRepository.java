package pw.backsty.infrastructure.persistence;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import pw.backsty.domain.model.lending.Loan;
import pw.backsty.domain.model.lending.LoanStatus;
import pw.backsty.domain.repository.LoanRepository;

/**
 * In-memory реализация {@link LoanRepository}.
 *
 * <p>
 * Хранит абонементы в {@link ConcurrentHashMap}.
 * Используется в лабораторной работе вместо базы данных.
 */
public class InMemoryLoanRepository implements LoanRepository {

    private final Map<String, Loan> store = new ConcurrentHashMap<>();

    // ── Запись ───────────────────────────────────────────────────────────────

    @Override
    public void save(Loan loan) {
        store.put(loan.getId(), loan);
    }

    // ── Чтение ───────────────────────────────────────────────────────────────

    @Override
    public Optional<Loan> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Loan> findAll() {
        return new ArrayList<>(store.values());
    }

    // ── Поиск ────────────────────────────────────────────────────────────────

    @Override
    public List<Loan> findByBorrowerId(String personId) {
        return store.values().stream()
                .filter(l -> l.getBorrower().getId().equals(personId))
                .toList();
    }

    @Override
    public List<Loan> findActiveByBorrowerId(String personId) {
        return store.values().stream()
                .filter(l -> l.getBorrower().getId().equals(personId))
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE
                        || l.getStatus() == LoanStatus.OVERDUE)
                .toList();
    }

    @Override
    public List<Loan> findByBookCopyId(String bookCopyId) {
        return store.values().stream()
                .filter(l -> l.getBookCopy().getId().equals(bookCopyId))
                .toList();
    }

    @Override
    public List<Loan> findByStatus(LoanStatus status) {
        return store.values().stream()
                .filter(l -> l.getStatus() == status)
                .toList();
    }

    @Override
    public List<Loan> findOverdue(LocalDate asOf) {
        return store.values().stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE
                        || l.getStatus() == LoanStatus.OVERDUE)
                .filter(l -> l.getReturnedDate() == null)
                .filter(l -> l.getDueDate().isBefore(asOf))
                .toList();
    }
}
