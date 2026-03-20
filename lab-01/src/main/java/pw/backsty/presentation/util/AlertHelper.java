package pw.backsty.presentation.util;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Утилита для показа стандартных диалоговых окон JavaFX.
 *
 * <p>
 * Упрощает вызов {@link Alert} до одной строки в контроллерах.
 * Все Alert центрируются в контентной области (правее sidebar)
 * через {@link DialogHelper}.
 */
public final class AlertHelper {

    private AlertHelper() {
    }

    // ── Информационные ────────────────────────────────────────────────────────

    /**
     * Показать информационное сообщение (OK).
     *
     * @param title   заголовок окна
     * @param message текст сообщения
     */
    public static void showInfo(String title, String message) {
        show(AlertType.INFORMATION, title, message);
    }

    /**
     * Показать сообщение об успешной операции.
     */
    public static void showSuccess(String message) {
        show(AlertType.INFORMATION, "Успешно", message);
    }

    // ── Предупреждения ────────────────────────────────────────────────────────

    /**
     * Показать предупреждение.
     *
     * @param title   заголовок окна
     * @param message текст предупреждения
     */
    public static void showWarning(String title, String message) {
        show(AlertType.WARNING, title, message);
    }

    // ── Ошибки ────────────────────────────────────────────────────────────────

    /**
     * Показать сообщение об ошибке.
     *
     * @param title   заголовок окна
     * @param message текст ошибки
     */
    public static void showError(String title, String message) {
        show(AlertType.ERROR, title, message);
    }

    /**
     * Показать сообщение об ошибке с подробностями исключения.
     *
     * @param title     заголовок окна
     * @param message   краткое описание ошибки
     * @param exception исключение — его сообщение добавляется к тексту
     */
    public static void showError(String title, String message, Exception exception) {
        String full = exception.getMessage() != null
                ? "%s\n\nПодробности: %s".formatted(message, exception.getMessage())
                : message;
        show(AlertType.ERROR, title, full);
    }

    // ── Подтверждение ─────────────────────────────────────────────────────────

    /**
     * Показать диалог подтверждения (ОК / Отмена).
     *
     * @param title   заголовок окна
     * @param message вопрос для подтверждения
     * @return {@code true} если пользователь нажал ОК
     */
    public static boolean showConfirm(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.getDialogPane().setContent(buildAlertContent("mdi2a-alert-circle-outline", "#D97706", message, null));
        DialogHelper.clearDialogHeader(alert);
        DialogHelper.centerOnContent(alert);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private static void show(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        applyAlertContent(alert, title, message);
        DialogHelper.clearDialogHeader(alert);
        DialogHelper.centerOnContent(alert);
        alert.showAndWait();
    }

    private static void applyAlertContent(Alert alert, String title, String message) {
        switch (alert.getAlertType()) {
            case INFORMATION -> {
                String color = "Успешно".equals(title) ? "#16A34A" : "#2563EB";
                alert.getDialogPane().setContent(buildAlertContent("mdi2i-information-outline", color, message, null));
            }
            case WARNING -> alert.getDialogPane().setContent(buildAlertContent("mdi2a-alert-circle-outline", "#D97706", message, null));
            case ERROR -> alert.getDialogPane().setContent(buildAlertContent("mdi2a-alert-circle-outline", "#DC2626", message, null));
            case CONFIRMATION -> alert.getDialogPane().setContent(buildAlertContent("mdi2a-alert-circle-outline", "#D97706", message, null));
            default -> alert.getDialogPane().setContent(buildAlertContent("mdi2i-information-outline", "#2563EB", message, null));
        }
    }

    private static HBox buildAlertContent(String iconLiteral, String iconColor, String message, String hint) {
        FontIcon icon = new FontIcon(iconLiteral);
        icon.setIconSize(20);
        icon.setStyle("-fx-icon-color: %s;".formatted(iconColor));

        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(380);
        messageLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");

        VBox textBox = new VBox(4);
        textBox.setAlignment(Pos.CENTER_LEFT);
        textBox.getChildren().add(messageLabel);

        if (hint != null && !hint.isBlank()) {
            Label hintLabel = new Label(hint);
            hintLabel.setWrapText(true);
            hintLabel.setMaxWidth(380);
            hintLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");
            textBox.getChildren().add(hintLabel);
        }

        HBox root = new HBox(12, icon, textBox);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(10, 18, 6, 18));
        return root;
    }
}
