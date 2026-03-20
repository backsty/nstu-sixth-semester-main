package pw.backsty.presentation.util;

import java.io.InputStream;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import org.kordamp.ikonli.javafx.FontIcon;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Утилита для центрирования диалоговых окон в контентной области приложения.
 *
 * <p>
 * Располагает диалог по центру правой части окна (за вычетом sidebar 232px).
 * Позиционирование динамическое — учитывает текущее расположение и размер
 * главного окна на момент показа.
 *
 * <p>
 * Использует {@code opacity(0)} → центрирование → {@code opacity(1)} для
 * предотвращения видимого «передёргивания» окна при открытии.
 */
public final class DialogHelper {

    private static final String IKONLI_CSS = resolveStylesheet(
        "/org/kordamp/ikonli/materialdesign2/javafx/materialdesign2.css");
    private static final double SIDEBAR_WIDTH = 232.0;
    private static final String MAIN_TITLE_PREFIX = "Школьная библиотека";
    private static final Image APP_ICON = loadAppIcon();

    private DialogHelper() {
    }

    /**
     * Настраивает центрирование диалога в контентной области главного окна.
     * Также подключает CSS иконлей (Ikonli MDI2) к Scene диалога.
     *
     * <p>Вызывайте сразу после создания диалога, до {@code showAndWait()}.
     *
     * @param dialog любой Dialog или Alert
     */
    public static void centerOnContent(Dialog<?> dialog) {
        Stage main = findMainStage();
        if (main != null && dialog.getOwner() == null) {
            try {
                dialog.initOwner(main);
            } catch (IllegalStateException ignored) {
                // Диалог уже мог быть привязан ранее.
            }
        }

        dialog.setOnShown(e -> {
            var scene = dialog.getDialogPane().getScene();
            Window w = scene.getWindow();

            // Скрываем окно до завершения позиционирования
            w.setOpacity(0);
            applyWindowIcon(w);

            // Подключаем CSS иконлей к Scene диалога
            if (IKONLI_CSS != null && !scene.getStylesheets().contains(IKONLI_CSS)) {
                scene.getStylesheets().add(IKONLI_CSS);
            }
            dialog.getDialogPane().applyCss();
            dialog.getDialogPane().layout();
            alignButtons(dialog.getDialogPane());

            // Центрируем после layout-паса (когда размеры окна известны)
            Platform.runLater(() -> {
                dialog.getDialogPane().applyCss();
                alignButtons(dialog.getDialogPane());
                centerInContentArea(w);
                w.setOpacity(1);
            });
        });
    }

    /**
     * Создаёт и назначает заголовок диалога с одной иконкой слева от текста.
     */
    public static void setDialogHeader(
            Dialog<?> dialog,
            String iconLiteral,
            String iconColor,
            int iconSize,
            String titleText) {
        FontIcon icon = new FontIcon(iconLiteral);
        icon.setIconSize(iconSize);
        icon.setStyle("-fx-icon-color: %s;".formatted(iconColor));

        Label title = new Label(titleText);
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        HBox header = new HBox(12, icon, title);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(6, 18, 6, 18));

        dialog.getDialogPane().setGraphic(null);
        dialog.getDialogPane().setHeaderText(null);
        dialog.getDialogPane().setHeader(header);
    }

    /**
     * Убирает кастомную шапку и иконку у диалога.
     */
    public static void clearDialogHeader(Dialog<?> dialog) {
        dialog.getDialogPane().setGraphic(null);
        dialog.getDialogPane().setHeaderText(null);
        dialog.getDialogPane().setHeader(null);
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private static void centerInContentArea(Window w) {
        Stage main = findMainStage();

        if (main != null) {
            double contentX = main.getX() + SIDEBAR_WIDTH;
            double contentW = main.getWidth() - SIDEBAR_WIDTH;
            w.setX(contentX + (contentW - w.getWidth()) / 2.0);
            w.setY(main.getY() + (main.getHeight() - w.getHeight()) / 2.0);
        } else {
            Rectangle2D screen = Screen.getPrimary().getVisualBounds();
            w.setX((screen.getWidth() - w.getWidth()) / 2.0);
            w.setY((screen.getHeight() - w.getHeight()) / 2.0);
        }
    }

    private static Stage findMainStage() {
        return Window.getWindows().stream()
                .filter(win -> win instanceof Stage stg
                        && stg.getTitle() != null
                        && stg.getTitle().startsWith(MAIN_TITLE_PREFIX)
                        && win.isShowing())
                .map(win -> (Stage) win)
                .findFirst().orElse(null);
    }

    private static void applyWindowIcon(Window window) {
        if (APP_ICON == null || !(window instanceof Stage stage) || !stage.getIcons().isEmpty()) {
            return;
        }
        stage.getIcons().add(APP_ICON);
    }

    private static String resolveStylesheet(String resourcePath) {
        var url = DialogHelper.class.getResource(resourcePath);
        return url != null ? url.toExternalForm() : null;
    }

    private static Image loadAppIcon() {
        try (InputStream is = DialogHelper.class.getResourceAsStream("/images/app-icon-1.png")) {
            return is != null ? new Image(is) : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static void alignButtons(DialogPane dialogPane) {
        Node node = dialogPane.lookup(".button-bar");
        if (node instanceof ButtonBar buttonBar) {
            buttonBar.setPadding(new Insets(12, 6, 14, 18));
        }
    }
}
