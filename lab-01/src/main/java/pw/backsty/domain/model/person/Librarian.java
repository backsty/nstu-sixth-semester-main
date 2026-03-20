package pw.backsty.domain.model.person;

import java.util.Objects;

/**
 * Библиотекарь — сотрудник библиотеки, оператор системы.
 * Имеет логин для входа и флаг административных прав.
 */
public class Librarian extends Person {

    private String login;
    private String passwordHash; // хранится хэш, не открытый пароль
    private boolean admin; // true → расширенные права (настройки, списание)

    public Librarian(String firstName, String lastName, String login) {
        super(firstName, lastName);
        this.login = Objects.requireNonNull(login, "Логин не может быть null");
    }

    // ── Бизнес-методы ────────────────────────────────────────────────────────

    /**
     * Возвращает строку вида: «Сидорова С.С. [admin]» или «Сидорова С.С.»
     */
    public String getDisplayInfo() {
        return admin
                ? "%s [admin]".formatted(getShortName())
                : getShortName();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getLogin() {
        return login;
    }

    public void setLogin(String v) {
        this.login = Objects.requireNonNull(v);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String v) {
        this.passwordHash = v;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean v) {
        this.admin = v;
    }
}
