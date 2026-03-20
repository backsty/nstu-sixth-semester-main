package pw.backsty.domain.model.person;

import java.util.Objects;

import pw.backsty.domain.model.education.SchoolClass;

/**
 * Ученик школы — основной тип читателя библиотеки.
 */
public class Student extends Person {

    private SchoolClass schoolClass;
    private int admissionYear; // год поступления в школу

    public Student(String firstName, String lastName, SchoolClass schoolClass) {
        super(firstName, lastName);
        this.schoolClass = Objects.requireNonNull(schoolClass, "Класс не может быть null");
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Возвращает строку вида: «Иванов Иван — 8А»
     */
    public String getDisplayInfo() {
        return "%s — %s".formatted(getShortName(), schoolClass.getDisplayName());
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public SchoolClass getSchoolClass() {
        return schoolClass;
    }

    public void setSchoolClass(SchoolClass v) {
        this.schoolClass = Objects.requireNonNull(v);
    }

    public int getAdmissionYear() {
        return admissionYear;
    }

    public void setAdmissionYear(int v) {
        this.admissionYear = v;
    }
}
