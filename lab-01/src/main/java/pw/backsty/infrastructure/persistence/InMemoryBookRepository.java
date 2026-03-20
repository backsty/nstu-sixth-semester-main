package pw.backsty.infrastructure.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import pw.backsty.domain.model.book.Book;
import pw.backsty.domain.model.book.CatalogSection;
import pw.backsty.domain.repository.BookRepository;

/**
 * In-memory реализация {@link BookRepository}.
 *
 * <p>
 * Хранит книги в {@link ConcurrentHashMap}.
 * Используется в лабораторной работе вместо базы данных.
 */
public class InMemoryBookRepository implements BookRepository {

    private final Map<String, Book> store = new ConcurrentHashMap<>();

    // ── Запись ───────────────────────────────────────────────────────────────

    @Override
    public void save(Book book) {
        store.put(book.getId(), book);
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    // ── Чтение ───────────────────────────────────────────────────────────────

    @Override
    public Optional<Book> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return store.values().stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .findFirst();
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(store.values());
    }

    // ── Поиск ────────────────────────────────────────────────────────────────

    @Override
    public List<Book> findByTitleContaining(String title) {
        String lc = title.toLowerCase();
        return store.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lc))
                .toList();
    }

    @Override
    public List<Book> findByAuthorContaining(String author) {
        String lc = author.toLowerCase();
        return store.values().stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(lc))
                .toList();
    }

    @Override
    public List<Book> findBySection(CatalogSection section) {
        return store.values().stream()
                .filter(b -> b.getSection() == section)
                .toList();
    }

    @Override
    public List<Book> findTextbooksByGradeLevel(int gradeLevel) {
        return store.values().stream()
                .filter(b -> b.getGradeLevel() == gradeLevel)
                .toList();
    }

    @Override
    public List<Book> findTextbooksBySubject(String subject) {
        String lc = subject.toLowerCase();
        return store.values().stream()
                .filter(b -> b.getSubject() != null
                        && b.getSubject().toLowerCase().contains(lc))
                .toList();
    }
}
