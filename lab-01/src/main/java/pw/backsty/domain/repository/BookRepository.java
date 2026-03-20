package pw.backsty.domain.repository;

import java.util.List;
import java.util.Optional;

import pw.backsty.domain.model.book.Book;
import pw.backsty.domain.model.book.CatalogSection;

/**
 * Репозиторий книг (библиографических описаний).
 *
 * <p>
 * Интерфейс принадлежит слою domain — реализации находятся
 * в {@code infrastructure.persistence}.
 */
public interface BookRepository {

    // ── Запись ───────────────────────────────────────────────────────────────

    /** Сохранить новую книгу или обновить существующую. */
    void save(Book book);

    /** Удалить книгу по идентификатору. */
    void delete(String id);

    // ── Чтение ───────────────────────────────────────────────────────────────

    /** Найти по внутреннему ID. */
    Optional<Book> findById(String id);

    /** Найти по ISBN. */
    Optional<Book> findByIsbn(String isbn);

    /** Вернуть все книги. */
    List<Book> findAll();

    // ── Поиск ────────────────────────────────────────────────────────────────

    /**
     * Поиск по фрагменту названия (регистронезависимо).
     * Используется для алфавитного каталога.
     */
    List<Book> findByTitleContaining(String title);

    /**
     * Поиск по фрагменту имени автора (регистронезависимо).
     * Используется для алфавитного каталога.
     */
    List<Book> findByAuthorContaining(String author);

    /**
     * Все книги из указанного раздела систематического каталога.
     */
    List<Book> findBySection(CatalogSection section);

    /**
     * Учебники для указанного класса.
     * Возвращает книги у которых {@code gradeLevel == gradeLevel}.
     */
    List<Book> findTextbooksByGradeLevel(int gradeLevel);

    /**
     * Учебники по указанному предмету.
     * Возвращает книги у которых {@code subject} совпадает (регистронезависимо).
     */
    List<Book> findTextbooksBySubject(String subject);
}
