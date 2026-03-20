package pw.backsty.presentation.ui;

import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import pw.backsty.domain.model.book.BookCopy;
import pw.backsty.domain.model.book.BookCopyStatus;
import pw.backsty.presentation.util.StatusStyleMapper;

/**
 * Кастомная ячейка списка для отображения {@link BookCopy}.
 *
 * <p>
 * Показывает:
 * <ul>
 * <li>иконку статуса (Ikonli MDI2)</li>
 * <li>инвентарный номер и название книги</li>
 * <li>статус цветом через CSS</li>
 * </ul>
 *
 * <p>
 * Пример использования в контроллере:
 *
 * <pre>
 * listView.setCellFactory(lv -> new BookCopyCell());
 * </pre>
 */
public class BookCopyCell extends ListCell<BookCopy> {

    @Override
    protected void updateItem(BookCopy copy, boolean empty) {
        super.updateItem(copy, empty);

        if (empty || copy == null) {
            setGraphic(null);
            setText(null);
            return;
        }

        setGraphic(buildCellContent(copy));
        setText(null); // текст управляется через graphic
    }

    // ── Построение контента ───────────────────────────────────────────────────

    private HBox buildCellContent(BookCopy copy) {
        HBox row = new HBox(10);
        row.setStyle("-fx-alignment: center-left; -fx-padding: 4 0 4 0;");

        // Иконка статуса
        FontIcon icon = buildStatusIcon(copy.getStatus());

        // Текстовая часть
        VBox textBox = new VBox(2);

        Label titleLabel = new Label(
                "Инв.№%s — %s".formatted(
                        copy.getInventoryNumber(),
                        copy.getBook().getTitle()));
        titleLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");

        Label statusLabel = new Label(copy.getStatus().getDisplayName());
        statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: %s;"
                .formatted(StatusStyleMapper.toHexColor(copy.getStatus())));

        // Заметки (если есть)
        if (copy.getNotes() != null && !copy.getNotes().isBlank()) {
            Label notesLabel = new Label(copy.getNotes());
            notesLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #9E9E9E;");
            textBox.getChildren().addAll(titleLabel, statusLabel, notesLabel);
        } else {
            textBox.getChildren().addAll(titleLabel, statusLabel);
        }

        row.getChildren().addAll(icon, textBox);
        return row;
    }

    private FontIcon buildStatusIcon(BookCopyStatus status) {
        String iconLiteral = switch (status) {
            case AVAILABLE -> "mdi2b-book-check";
            case ISSUED -> "mdi2b-book-arrow-right";
            case RESERVED -> "mdi2b-book-clock";
            case REPAIR -> "mdi2b-book-cog";
            case WRITTEN_OFF -> "mdi2b-book-remove";
        };

        FontIcon icon = new FontIcon(iconLiteral);
        icon.setIconSize(20);
        icon.setStyle("-fx-icon-color: %s;".formatted(
                StatusStyleMapper.toHexColor(status)));
        return icon;
    }
}
