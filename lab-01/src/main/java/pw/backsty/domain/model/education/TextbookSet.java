package pw.backsty.domain.model.education;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import pw.backsty.domain.model.book.Book;

/**
 * Комплект учебников для конкретного класса на учебный год.
 *
 * <p>
 * Формируется библиотекарем в начале учебного года на основе
 * учебной программы. Содержит список книг-учебников, рекомендованных
 * ученикам данного класса.
 */
public class TextbookSet {

    private final String id;
    private SchoolClass schoolClass;
    private int academicYear; // начальный год: например 2024 → год 2024/2025
    private final List<Book> textbooks = new ArrayList<>();

    public TextbookSet(SchoolClass schoolClass, int academicYear) {
        this.id = UUID.randomUUID().toString();
        this.schoolClass = Objects.requireNonNull(schoolClass, "Класс не может быть null");
        this.academicYear = academicYear;
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Добавить учебник в комплект.
     * Один и тот же учебник не добавляется дважды.
     */
    public void addTextbook(Book book) {
        Objects.requireNonNull(book, "Учебник не может быть null");
        if (!textbooks.contains(book)) {
            textbooks.add(book);
        }
    }

    /**
     * Убрать учебник из комплекта.
     */
    public void removeTextbook(Book book) {
        textbooks.remove(book);
    }

    /**
     * Количество учебников в комплекте.
     */
    public int getTextbookCount() {
        return textbooks.size();
    }

    /**
     * Отображаемое название: «Комплект 8А — 2024/2025»
     */
    public String getDisplayName() {
        return "Комплект %s — %d/%d".formatted(
                schoolClass.getDisplayName(), academicYear, academicYear + 1);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public SchoolClass getSchoolClass() {
        return schoolClass;
    }

    public void setSchoolClass(SchoolClass v) {
        this.schoolClass = Objects.requireNonNull(v);
    }

    public int getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(int v) {
        this.academicYear = v;
    }

    public List<Book> getTextbooks() {
        return Collections.unmodifiableList(textbooks);
    }

    // ── Object ────────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof TextbookSet ts))
            return false;
        return id.equals(ts.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
