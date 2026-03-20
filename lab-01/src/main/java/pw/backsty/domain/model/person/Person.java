package pw.backsty.domain.model.person;

import java.util.Objects;
import java.util.UUID;

/**
 * Абстрактный базовый класс для всех участников системы.
 * Содержит общие поля: идентификатор, ФИО, контактные данные.
 *
 * <p>
 * Наследники: {@link Student}, {@link Teacher},
 * {@link Librarian}, {@link ExternalPerson}.
 */
public abstract class Person {

    private final String id;
    private String firstName;
    private String lastName;
    private String patronymic;
    private String phone;
    private String email;

    protected Person(String firstName, String lastName) {
        this.id = UUID.randomUUID().toString();
        this.firstName = Objects.requireNonNull(firstName, "Имя не может быть null");
        this.lastName = Objects.requireNonNull(lastName, "Фамилия не может быть null");
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Возвращает полное ФИО.
     * Если отчество не указано — возвращает «Фамилия Имя».
     */
    public String getFullName() {
        if (patronymic != null && !patronymic.isBlank()) {
            return "%s %s %s".formatted(lastName, firstName, patronymic);
        }
        return "%s %s".formatted(lastName, firstName);
    }

    /**
     * Возвращает краткое представление: «Фамилия И.О.»
     */
    public String getShortName() {
        String result = lastName + " " + firstName.charAt(0) + ".";
        if (patronymic != null && !patronymic.isBlank()) {
            result += " " + patronymic.charAt(0) + ".";
        }
        return result;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String v) {
        this.firstName = Objects.requireNonNull(v);
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String v) {
        this.lastName = Objects.requireNonNull(v);
    }

    public String getPatronymic() {
        return patronymic;
    }

    public void setPatronymic(String v) {
        this.patronymic = v;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String v) {
        this.phone = v;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String v) {
        this.email = v;
    }

    // ── Object ────────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Person p))
            return false;
        return id.equals(p.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "%s{id='%s', name='%s'}".formatted(
                getClass().getSimpleName(), id, getFullName());
    }
}
