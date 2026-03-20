package pw.backsty.domain.model.person;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import pw.backsty.domain.model.education.Subject;

/**
 * Преподаватель школы.
 * Может вести один или несколько учебных предметов.
 */
public class Teacher extends Person {

    private String position; // должность: «учитель», «завуч» и т.д.
    private final List<Subject> subjects = new ArrayList<>();

    public Teacher(String firstName, String lastName) {
        super(firstName, lastName);
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Добавить учебный предмет преподавателю.
     */
    public void addSubject(Subject subject) {
        if (subject != null && !subjects.contains(subject)) {
            subjects.add(subject);
        }
    }

    /**
     * Убрать учебный предмет.
     */
    public void removeSubject(Subject subject) {
        subjects.remove(subject);
    }

    /**
     * Возвращает строку вида: «Петров П.П. — Математика, Физика»
     */
    public String getDisplayInfo() {
        if (subjects.isEmpty()) {
            return getShortName();
        }
        String subjectNames = subjects.stream()
                .map(Subject::getName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
        return "%s — %s".formatted(getShortName(), subjectNames);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getPosition() {
        return position;
    }

    public void setPosition(String v) {
        this.position = v;
    }

    public List<Subject> getSubjects() {
        return Collections.unmodifiableList(subjects);
    }
}
