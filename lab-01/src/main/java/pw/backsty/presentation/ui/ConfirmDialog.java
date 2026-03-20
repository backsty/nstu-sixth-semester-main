package pw.backsty.presentation.ui;

import org.kordamp.ikonli.javafx.FontIcon;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import pw.backsty.presentation.util.DialogHelper;

/**
 * Универсальный диалог подтверждения действия.
 *
 * <p>
 * Отображает иконку предупреждения, заголовок и текст вопроса.
 * Возвращает {@code true} если пользователь нажал «Подтвердить».
 *
 * <p>
 * Пример использования:
 *
 * <pre>
 * ConfirmDialog dialog = new ConfirmDialog(
 *         "Выдача книги",
 *         "Выдать «Алгебра 8 кл.» читателю Иванов И.И.?");
 * boolean confirmed = dialog.showAndWait().orElse(false);
 * </pre>
 */
public class ConfirmDialog extends Dialog<Boolean> {

    private static final ButtonType BTN_CONFIRM = new ButtonType("Подтвердить", ButtonData.OK_DONE);

    private static final ButtonType BTN_CANCEL = new ButtonType("Отмена", ButtonData.CANCEL_CLOSE);

    public ConfirmDialog(String title, String message) {
        setTitle(title);
        setResizable(false);

        DialogHelper.clearDialogHeader(this);
        DialogHelper.centerOnContent(this);

        getDialogPane().getButtonTypes().addAll(BTN_CONFIRM, BTN_CANCEL);
        getDialogPane().setContent(buildContent(message));

        // Возвращаем true только при нажатии «Подтвердить»
        setResultConverter(btn -> btn == BTN_CONFIRM);
    }

    // ── Построение контента ───────────────────────────────────────────────────

    private HBox buildContent(String message) {
        HBox root = new HBox(16);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(20));

        // Иконка предупреждения
        FontIcon icon = new FontIcon("mdi2a-alert-circle-outline");
        icon.setIconSize(22);
        icon.setStyle("-fx-icon-color: #E65100;");

        // Текст
        VBox textBox = new VBox(6);
        textBox.setFillWidth(true);

        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(360);
        messageLabel.setStyle("-fx-font-size: 13px;");

        Label hintLabel = new Label("Это действие нельзя отменить.");
        hintLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #9E9E9E;");

        textBox.getChildren().addAll(messageLabel, hintLabel);
        root.getChildren().addAll(icon, textBox);
        return root;
    }
}
