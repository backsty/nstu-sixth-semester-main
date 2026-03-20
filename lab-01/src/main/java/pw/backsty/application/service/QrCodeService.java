package pw.backsty.application.service;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pw.backsty.domain.model.book.BookCopy;
import pw.backsty.domain.model.lending.LibraryCard;
import pw.backsty.domain.model.qr.QrCode;
import pw.backsty.domain.model.qr.QrCodeType;
import pw.backsty.infrastructure.qr.QrCodeGenerator;

/**
 * Сервис генерации и декодирования QR-кодов.
 *
 * <p>
 * Оркестрирует создание {@link QrCode}: формирует payload,
 * вызывает {@link QrCodeGenerator} для получения PNG-байт,
 * привязывает QR-код к сущности.
 *
 * <p>
 * Зависимости:
 * <ul>
 * <li>{@link QrCodeGenerator} — низкоуровневая генерация/декодирование
 * (ZXing)</li>
 * </ul>
 *
 */
public class QrCodeService {

    private static final Logger log = LoggerFactory.getLogger(QrCodeService.class);

    private final QrCodeGenerator generator;

    public QrCodeService(QrCodeGenerator generator) {
        this.generator = Objects.requireNonNull(generator, "QrCodeGenerator не может быть null");
    }

    // ── Генерация ─────────────────────────────────────────────────────────────

    /**
     * Сгенерировать QR-код для читательского билета и привязать его.
     *
     * <p>
     * Payload формата:
     *
     * <pre>
     * {"type":"LIBRARY_CARD","id":"uuid","cardNumber":"001"}
     * </pre>
     *
     * @param card читательский билет
     * @return сгенерированный и привязанный QR-код
     */
    public QrCode generateForLibraryCard(LibraryCard card) {
        Objects.requireNonNull(card, "Читательский билет не может быть null");

        String payload = buildLibraryCardPayload(card);
        QrCode qr = new QrCode(payload, QrCodeType.LIBRARY_CARD, card.getId());

        qr.setImageData(generator.generate(payload));
        card.setQrCode(qr);

        log.info("QR-код сгенерирован для билета №{} ({})",
                card.getCardNumber(), card.getHolder().getShortName());
        return qr;
    }

    /**
     * Сгенерировать QR-код для физического экземпляра книги и привязать его.
     *
     * <p>
     * Payload формата:
     *
     * <pre>
     * {"type":"BOOK_COPY","id":"uuid","inv":"001","isbn":"978-..."}
     * </pre>
     *
     * @param copy физический экземпляр книги
     * @return сгенерированный и привязанный QR-код
     */
    public QrCode generateForBookCopy(BookCopy copy) {
        Objects.requireNonNull(copy, "Экземпляр книги не может быть null");

        String payload = buildBookCopyPayload(copy);
        QrCode qr = new QrCode(payload, QrCodeType.BOOK_COPY, copy.getId());

        qr.setImageData(generator.generate(payload));
        copy.setQrCode(qr);

        log.info("QR-код сгенерирован для экземпляра инв.№{} («{}»)",
                copy.getInventoryNumber(), copy.getBook().getTitle());
        return qr;
    }

    // ── Декодирование ─────────────────────────────────────────────────────────

    /**
     * Декодировать QR-код из PNG-байт и вернуть payload-строку.
     *
     * @param imageData PNG-байты изображения QR-кода
     * @return payload JSON-строка
     */
    public String decode(byte[] imageData) {
        Objects.requireNonNull(imageData, "imageData не может быть null");
        String payload = generator.decode(imageData);
        log.debug("QR-код декодирован: '{}'", payload);
        return payload;
    }

    /**
     * Определить тип сущности по декодированному payload.
     *
     * @param payload JSON-строка из QR-кода
     * @return тип QR-кода или {@code null} если формат не распознан
     */
    public QrCodeType detectType(String payload) {
        if (payload == null)
            return null;
        if (payload.contains("\"type\":\"LIBRARY_CARD\""))
            return QrCodeType.LIBRARY_CARD;
        if (payload.contains("\"type\":\"BOOK_COPY\""))
            return QrCodeType.BOOK_COPY;
        return null;
    }

    /**
     * Извлечь ID сущности из payload.
     *
     * <p>
     * Ищет значение поля {@code "id":"..."} в JSON-строке.
     *
     * @param payload JSON-строка из QR-кода
     * @return ID сущности или {@code null} если не найден
     */
    public String extractEntityId(String payload) {
        if (payload == null)
            return null;
        int start = payload.indexOf("\"id\":\"");
        if (start == -1)
            return null;
        start += 6;
        int end = payload.indexOf('"', start);
        if (end == -1)
            return null;
        return payload.substring(start, end);
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private String buildLibraryCardPayload(LibraryCard card) {
        return "{\"type\":\"LIBRARY_CARD\",\"id\":\"%s\",\"cardNumber\":\"%s\"}"
                .formatted(card.getId(), card.getCardNumber());
    }

    private String buildBookCopyPayload(BookCopy copy) {
        return "{\"type\":\"BOOK_COPY\",\"id\":\"%s\",\"inv\":\"%s\",\"isbn\":\"%s\"}"
                .formatted(copy.getId(),
                        copy.getInventoryNumber(),
                        copy.getBook().getIsbn());
    }
}
