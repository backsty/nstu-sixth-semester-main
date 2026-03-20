package pw.backsty.presentation.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import pw.backsty.domain.model.qr.QrCode;
import pw.backsty.presentation.util.DialogHelper;

import java.io.ByteArrayInputStream;

/**
 * Диалог отображения QR-кода.
 *
 * <p>
 * Показывает PNG-изображение QR-кода с подписью.
 * Используется при создании читательского билета или регистрации экземпляра
 * книги.
 *
 * <p>
 * Пример использования:
 *
 * <pre>
 * QrCodeDialog dialog = new QrCodeDialog(qrCode, "Читательский билет №001");
 * dialog.showAndWait();
 * </pre>
 */
public class QrCodeDialog extends Dialog<Void> {

    private static final int QR_SIZE = 250; // px — размер отображения в диалоге

    public QrCodeDialog(QrCode qrCode, String subtitle) {
        setTitle("QR-код");
        setResizable(false);

        DialogHelper.clearDialogHeader(this);
        DialogHelper.centerOnContent(this);

        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        getDialogPane().setContent(buildContent(qrCode, subtitle));
    }

    // ── Построение контента ───────────────────────────────────────────────────

    private VBox buildContent(QrCode qrCode, String subtitle) {
        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        // Изображение QR-кода
        ImageView imageView = buildQrImageView(qrCode);

        // Подпись под QR-кодом
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        // Подсказка
        Label hintLabel = new Label("Отсканируйте QR-код для быстрой идентификации");
        hintLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #757575;");

        root.getChildren().addAll(imageView, subtitleLabel, hintLabel);
        return root;
    }

    private ImageView buildQrImageView(QrCode qrCode) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(QR_SIZE);
        imageView.setFitHeight(QR_SIZE);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        byte[] imageData = qrCode.getImageData();
        if (imageData != null && imageData.length > 0) {
            Image image = new Image(new ByteArrayInputStream(imageData));
            imageView.setImage(image);
        } else {
            // Заглушка если PNG не сгенерирован
            imageView.setStyle("-fx-background-color: #F5F5F5;");
        }

        return imageView;
    }
}
