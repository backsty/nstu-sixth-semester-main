package pw.backsty.presentation.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import pw.backsty.domain.model.book.Book;
import pw.backsty.presentation.util.DialogHelper;

/**
 * Диалог добавления нового экземпляра к существующей книге.
 *
 * <p>
 * Запрашивает инвентарный номер и необязательное примечание.
 * Возвращает инвентарный номер при подтверждении или {@code null}
 * при отмене.
 */
public class AddCopyDialog extends Dialog<String> {

    private String notes = "";

    /**
     * Возвращает введённое примечание (может быть пустым).
     */
    public String getNotes() {
        return notes;
    }

    public AddCopyDialog(Book book) {
        setTitle("Добавить экземпляр");
        setResizable(false);

        DialogHelper.setDialogHeader(this, "mdi2p-plus-box-outline", "#6366f1", 22, "Добавление экземпляра");
        DialogHelper.centerOnContent(this);

        ButtonType btnAdd    = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancel = new ButtonType("Отмена",   ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().setAll(btnAdd, btnCancel);

        TextField invField   = new TextField();
        invField.setPromptText("Например: А8-006");
        invField.setPrefWidth(220);

        TextField notesField = new TextField();
        notesField.setPromptText("Состояние (необязательно)");
        notesField.setPrefWidth(220);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Книга:"),         0, 0);
        Label bookLabel = new Label(book.getTitle());
        bookLabel.setStyle("-fx-font-weight: bold;");
        grid.add(bookLabel,                   1, 0);

        grid.add(new Label("Автор:"),         0, 1);
        grid.add(new Label(book.getAuthor()), 1, 1);

        grid.add(new Label("Инв. номер: *"),  0, 2);
        grid.add(invField,                    1, 2);

        grid.add(new Label("Примечание:"),    0, 3);
        grid.add(notesField,                  1, 3);

        getDialogPane().setContent(grid);

        Button okBtn = (Button) getDialogPane().lookupButton(btnAdd);
        okBtn.setDisable(true);
        invField.textProperty().addListener((o, a, b) ->
                okBtn.setDisable(b.isBlank()));

        setResultConverter(btn -> {
            if (btn != btnAdd) return null;
            notes = notesField.getText().trim();
            return invField.getText().trim();
        });
    }
}
