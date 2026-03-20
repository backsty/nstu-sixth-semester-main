package pw.backsty.domain.model.book;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Библиографическое описание издания.
 *
 * <p>
 * Одна запись {@code Book} описывает издание как таковое (ISBN, название,
 * автор, раздел каталога). Физические копии хранятся в {@link BookCopy}.
 *
 * <p>
 * Книга может быть учебником — тогда заполнены {@code subject} и
 * {@code gradeLevel} и она попадает в рекомендованные по предмету.
 */
public class Book {

    private final String id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private int publishYear;
    private String subject; // учебный предмет (если учебник)
    private int gradeLevel; // класс (0 = не учебник, 1–11 = учебник)
    private CatalogSection section;

    private final List<BookCopy> copies = new ArrayList<>();

    public Book(String isbn, String title, String author) {
        this.id = UUID.randomUUID().toString();
        this.isbn = Objects.requireNonNull(isbn, "ISBN не может быть null");
        this.title = Objects.requireNonNull(title, "Название не может быть null");
        this.author = Objects.requireNonNull(author, "Автор не может быть null");
        this.section = CatalogSection.GENERAL;
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Добавить физический экземпляр в фонд библиотеки.
     */
    public void addCopy(BookCopy copy) {
        Objects.requireNonNull(copy, "Экземпляр не может быть null");
        copies.add(copy);
    }

    /**
     * Убрать экземпляр из фонда (списание).
     */
    public void removeCopy(BookCopy copy) {
        copies.remove(copy);
    }

    /**
     * Количество доступных для выдачи экземпляров.
     */
    public long getAvailableCopiesCount() {
        return copies.stream()
                .filter(c -> c.getStatus() == BookCopyStatus.AVAILABLE)
                .count();
    }

    /**
     * Общее количество экземпляров в фонде (включая выданные и на ремонте).
     */
    public int getTotalCopiesCount() {
        return copies.size();
    }

    /**
     * Является ли книга учебником (привязана к классу и предмету).
     */
    public boolean isTextbook() {
        return gradeLevel > 0;
    }

    /**
     * Краткое отображаемое описание: «Автор — Название (год)»
     */
    public String getDisplayInfo() {
        return publishYear > 0
                ? "%s — %s (%d)".formatted(author, title, publishYear)
                : "%s — %s".formatted(author, title);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String v) {
        this.isbn = Objects.requireNonNull(v);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String v) {
        this.title = Objects.requireNonNull(v);
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String v) {
        this.author = Objects.requireNonNull(v);
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String v) {
        this.publisher = v;
    }

    public int getPublishYear() {
        return publishYear;
    }

    public void setPublishYear(int v) {
        this.publishYear = v;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String v) {
        this.subject = v;
    }

    public int getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(int v) {
        this.gradeLevel = v;
    }

    public CatalogSection getSection() {
        return section;
    }

    public void setSection(CatalogSection v) {
        this.section = Objects.requireNonNull(v);
    }

    public List<BookCopy> getCopies() {
        return Collections.unmodifiableList(copies);
    }

    // ── Object ────────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Book b))
            return false;
        return id.equals(b.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Book{isbn='%s', title='%s', author='%s'}".formatted(isbn, title, author);
    }
}
