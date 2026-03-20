package pw.backsty.infrastructure.qr;

/**
 * Интерфейс низкоуровневой генерации и декодирования QR-кодов.
 *
 * <p>
 * Реализация: {@link ZxingQrCodeGenerator} через библиотеку ZXing.
 */
public interface QrCodeGenerator {

    /**
     * Сгенерировать QR-код из строки payload.
     *
     * @param payload строка для кодирования (JSON с данными сущности)
     * @return PNG-изображение QR-кода в виде массива байт
     * @throws QrCodeException если генерация не удалась
     */
    byte[] generate(String payload);

    /**
     * Декодировать QR-код из PNG-изображения.
     *
     * @param imageData PNG-байты изображения
     * @return декодированная строка payload
     * @throws QrCodeException если декодирование не удалось
     */
    String decode(byte[] imageData);
}
