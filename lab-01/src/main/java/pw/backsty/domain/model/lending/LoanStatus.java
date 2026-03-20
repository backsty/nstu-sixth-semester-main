package pw.backsty.domain.model.lending;

/**
 * Статус абонемента (записи о выдаче книги).
 */
public enum LoanStatus {

    ACTIVE   ("Активен"),
    OVERDUE  ("Просрочен"),
    RETURNED ("Возвращена"),
    LOST     ("Утеряна");

    private final String displayName;

    LoanStatus(String displayName) {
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
