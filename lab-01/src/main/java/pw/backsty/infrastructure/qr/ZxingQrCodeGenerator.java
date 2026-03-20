package pw.backsty.infrastructure.qr;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;

/**
 * Реализация {@link QrCodeGenerator} на основе библиотеки ZXing.
 *
 * <p>
 * Генерирует QR-код размером {@value SIZE}×{@value SIZE} пикселей в формате
 * PNG.
 */
public class ZxingQrCodeGenerator implements QrCodeGenerator {

    private static final Logger log = LoggerFactory.getLogger(ZxingQrCodeGenerator.class);
    private static final int SIZE = 300; // px — достаточно для печати и сканирования

    // ── QrCodeGenerator ───────────────────────────────────────────────────────

    @Override
    public byte[] generate(String payload) {
        try {
            BitMatrix matrix = new MultiFormatWriter()
                    .encode(payload, BarcodeFormat.QR_CODE, SIZE, SIZE);

            BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", out);

            log.debug("QR-код сгенерирован: payload='{}', size={}px", payload, SIZE);
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Ошибка генерации QR-кода: payload='{}'", payload, e);
            throw new QrCodeException(
                    "Не удалось сгенерировать QR-код для: " + payload, e);
        }
    }

    @Override
    public String decode(byte[] imageData) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));

            if (image == null) {
                throw new QrCodeException("Не удалось прочитать изображение QR-кода");
            }

            BinaryBitmap bitmap = new BinaryBitmap(
                    new HybridBinarizer(new BufferedImageLuminanceSource(image)));

            String result = new MultiFormatReader().decode(bitmap).getText();
            log.debug("QR-код декодирован: payload='{}'", result);
            return result;

        } catch (QrCodeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Ошибка декодирования QR-кода", e);
            throw new QrCodeException("Не удалось декодировать QR-код", e);
        }
    }
}
