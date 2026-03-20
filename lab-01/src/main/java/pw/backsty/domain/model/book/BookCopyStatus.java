package pw.backsty.domain.model.book;

/**
 * Статус физического экземпляра книги в фонде библиотеки.
 */
public enum BookCopyStatus {

    AVAILABLE    ("Доступен"),
    ISSUED       ("Выдан"),
    RESERVED     ("Зарезервирован"),
    REPAIR       ("На ремонте"),
    WRITTEN_OFF  ("Списан");

    private final String displayName;

    BookCopyStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
