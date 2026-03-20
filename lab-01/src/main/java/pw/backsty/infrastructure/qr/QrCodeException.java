package pw.backsty.infrastructure.qr;

/**
 * Исключение при генерации или декодировании QR-кода.
 */
public class QrCodeException extends RuntimeException {

    public QrCodeException(String message) {
        super(message);
    }

    public QrCodeException(String message, Throwable cause) {
        super(message, cause);
    }
}
