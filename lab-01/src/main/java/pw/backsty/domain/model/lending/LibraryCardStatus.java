package pw.backsty.domain.model.lending;

/**
 * Статус читательского билета.
 */
public enum LibraryCardStatus {

    ACTIVE    ("Действует"),
    BLOCKED   ("Заблокирован"),
    EXPIRED   ("Истёк"),
    CANCELLED ("Аннулирован");

    private final String displayName;

    LibraryCardStatus(String displayName) {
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
