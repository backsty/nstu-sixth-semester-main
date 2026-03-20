package pw.backsty.domain.model.qr;

/**
 * Тип сущности, к которой привязан QR-код.
 */
public enum QrCodeType {

    LIBRARY_CARD ("Читательский билет"),
    BOOK_COPY    ("Экземпляр книги");

    private final String displayName;

    QrCodeType(String displayName) {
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
