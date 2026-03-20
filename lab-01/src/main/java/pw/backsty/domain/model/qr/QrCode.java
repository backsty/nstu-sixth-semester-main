package pw.backsty.domain.model.qr;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * QR-код, привязанный к сущности системы.
 *
 * <p>
 * Используется для двух типов сущностей (см. {@link QrCodeType}):
 * <ul>
 * <li>Читательский билет ({@code LIBRARY_CARD})</li>
 * <li>Физический экземпляр книги ({@code BOOK_COPY})</li>
 * </ul>
 *
 * <p>
 * Поле {@code imageData} содержит PNG-изображение QR-кода в байтах —
 * генерируется через ZXing и сохраняется для последующей печати.
 */
public class QrCode {

    private final String id;
    private final String payload; // JSON-строка с данными сущности
    private final QrCodeType type;
    private final String entityId; // ID читательского билета или экземпляра
    private final LocalDateTime generatedAt;
    private byte[] imageData; // PNG-байты, заполняется после генерации

    public QrCode(String payload, QrCodeType type, String entityId) {
        this.id = UUID.randomUUID().toString();
        this.payload = Objects.requireNonNull(payload, "payload не может быть null");
        this.type = Objects.requireNonNull(type, "type не может быть null");
        this.entityId = Objects.requireNonNull(entityId, "entityId не может быть null");
        this.generatedAt = LocalDateTime.now();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }

    public QrCodeType getType() {
        return type;
    }

    public String getEntityId() {
        return entityId;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public byte[] getImageData() {
        return imageData;
    }

    public void setImageData(byte[] data) {
        this.imageData = data;
    }

    // ── Object ────────────────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof QrCode qr))
            return false;
        return id.equals(qr.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "QrCode{type=%s, entityId='%s', generatedAt=%s}"
                .formatted(type, entityId, generatedAt);
    }
}
