package pw.backsty.domain.model.education;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import pw.backsty.domain.model.person.Student;
import pw.backsty.domain.model.person.Teacher;

/**
 * Учебный класс школы, идентифицируемый номером и литерой (например, 8А, 11Б).
 *
 * <p>
 * Хранит список учеников и ссылку на классного руководителя.
 * Используется в {@link pw.backsty.domain.model.person.Student} и
 * {@link TextbookSet}.
 */
public class SchoolClass {

    private final String id;
    private int gradeNumber; // номер класса: 1–11
    private String letter; // литера: А, Б, В...
    private Teacher classTeacher; // классный руководитель
    private final List<Student> students = new ArrayList<>();

    public SchoolClass(int gradeNumber, String letter) {
        this.id = UUID.randomUUID().toString();
        this.gradeNumber = gradeNumber;
        this.letter = Objects.requireNonNull(letter, "Литера не может быть null");
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Отображаемое название класса: «8А», «11Б».
     */
    public String getDisplayName() {
        return gradeNumber + letter;
    }

    /**
     * Добавить ученика в класс.
     * Один и тот же ученик не добавляется дважды.
     */
    public void addStudent(Student student) {
        Objects.requireNonNull(student, "Ученик не может быть null");
        if (!students.contains(student)) {
            students.add(student);
        }
    }

    /**
     * Убрать ученика из класса (перевод, отчисление).
     */
    public void removeStudent(Student student) {
        students.remove(student);
    }

    /**
     * Количество учеников в классе.
     */
    public int getStudentCount() {
        return students.size();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public int getGradeNumber() {
        return gradeNumber;
    }

    public void setGradeNumber(int v) {
        this.gradeNumber = v;
    }

    public String getLetter() {
        return letter;
    }

    public void setLetter(String v) {
        this.letter = Objects.requireNonNull(v);
    }

    public Teacher getClassTeacher() {
        return classTeacher;
    }

    public void setClassTeacher(Teacher v) {
        this.classTeacher = v;
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    // ── Object ────────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof SchoolClass sc))
            return false;
        return id.equals(sc.id);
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
