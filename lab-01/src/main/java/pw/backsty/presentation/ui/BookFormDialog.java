package pw.backsty.presentation.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import pw.backsty.domain.model.book.Book;
import pw.backsty.domain.model.book.CatalogSection;
import pw.backsty.presentation.util.DialogHelper;

/**
 * Модальный диалог для добавления и редактирования книги.
 *
 * <p>
 * Передайте {@code null} для режима добавления или существующую
 * {@link Book} для режима редактирования — поля будут заполнены
 * текущими значениями.
 *
 * <p>
 * Возвращает {@link Book} при нажатии «Сохранить» / «Добавить»
 * или {@code null} при отмене.
 */
public class BookFormDialog extends Dialog<Book> {

    public BookFormDialog(Book existing) {
        boolean editMode = existing != null;
        setTitle(editMode ? "Редактировать книгу" : "Добавить книгу");
        setResizable(true);

        DialogHelper.centerOnContent(this);

        // ── Иконка и заголовок ───────────────────────────────────────────────
        DialogHelper.setDialogHeader(this,
            editMode ? "mdi2p-pencil" : "mdi2b-book-plus",
            "#6366f1",
            24,
            editMode ? "Редактирование книги" : "Добавление новой книги");

        ButtonType btnSave   = new ButtonType(
                editMode ? "Сохранить" : "Добавить", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancel = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().setAll(btnSave, btnCancel);

        // ── Поля ────────────────────────────────────────────────────────────
        TextField isbnField      = new TextField();
        TextField titleField     = new TextField();
        TextField authorField    = new TextField();
        TextField publisherField = new TextField();
        TextField yearField      = new TextField();
        ComboBox<CatalogSection> sectionBox = new ComboBox<>();
        TextField subjectField   = new TextField();
        Spinner<Integer> gradeSpinner = new Spinner<>(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 11, 0));

        isbnField.setPromptText("978-5-12345-678-9");
        titleField.setPromptText("Название книги");
        authorField.setPromptText("Фамилия Имя Отчество");
        publisherField.setPromptText("Просвещение");
        yearField.setPromptText("2023");
        yearField.setMaxWidth(100);
        subjectField.setPromptText("Математика (только для учебников)");
        gradeSpinner.setEditable(true);
        gradeSpinner.setPrefWidth(90);
        gradeSpinner.setMaxWidth(90);

        sectionBox.getItems().addAll(CatalogSection.values());
        sectionBox.setValue(CatalogSection.GENERAL);
        sectionBox.setMaxWidth(Double.MAX_VALUE);

        // Pre-fill for edit mode
        if (existing != null) {
            isbnField.setText(nvl(existing.getIsbn()));
            titleField.setText(nvl(existing.getTitle()));
            authorField.setText(nvl(existing.getAuthor()));
            if (existing.getPublisher() != null) publisherField.setText(existing.getPublisher());
            if (existing.getPublishYear() > 0)   yearField.setText(String.valueOf(existing.getPublishYear()));
            if (existing.getSection() != null)   sectionBox.setValue(existing.getSection());
            if (existing.getSubject() != null)   subjectField.setText(existing.getSubject());
            gradeSpinner.getValueFactory().setValue(existing.getGradeLevel());
        }

        // ── Компоновка ───────────────────────────────────────────────────────
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 24, 16, 24));

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setMinWidth(120);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col0, col1);

        int row = 0;
        grid.add(new Label("ISBN: *"),         0, row); grid.add(isbnField,      1, row++);
        grid.add(new Label("Название: *"),     0, row); grid.add(titleField,     1, row++);
        grid.add(new Label("Автор: *"),        0, row); grid.add(authorField,    1, row++);
        grid.add(new Label("Издательство:"),   0, row); grid.add(publisherField, 1, row++);
        grid.add(new Label("Год издания:"),    0, row); grid.add(yearField,      1, row++);
        grid.add(new Label("Раздел:"),         0, row); grid.add(sectionBox,     1, row++);

        Separator sep = new Separator();
        grid.add(sep, 0, row, 2, 1); row++;

        Label textbookHint = new Label("Заполните поля ниже только для учебников:");
        textbookHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #9E9E9E;");
        grid.add(textbookHint, 0, row, 2, 1); row++;

        grid.add(new Label("Предмет:"),        0, row); grid.add(subjectField,   1, row++);
        grid.add(new Label("Класс (0=нет):"), 0, row); grid.add(gradeSpinner,   1, row++);

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(520);

        // ── Валидация ────────────────────────────────────────────────────────
        Button okBtn = (Button) getDialogPane().lookupButton(btnSave);
        Runnable validate = () -> okBtn.setDisable(
                isbnField.getText().isBlank()
                || titleField.getText().isBlank()
                || authorField.getText().isBlank());
        validate.run();
        isbnField.textProperty().addListener((o, a, b) -> validate.run());
        titleField.textProperty().addListener((o, a, b) -> validate.run());
        authorField.textProperty().addListener((o, a, b) -> validate.run());

        // ── Конвертер результата ─────────────────────────────────────────────
        setResultConverter(btn -> {
            if (btn != btnSave) return null;

            String isbn   = nvl(isbnField.getText());
            String title  = nvl(titleField.getText());
            String author = nvl(authorField.getText());

            Book book = existing != null
                    ? existing
                    : new Book(isbn, title, author);

            if (existing != null) {
                book.setIsbn(isbn);
                book.setTitle(title);
                book.setAuthor(author);
            }

            final TextField pubField = publisherField;
            String pub = nvl(pubField.getText());
            book.setPublisher(pub.isBlank() ? null : pub);

            final TextField yrField = yearField;
            String yearStr = nvl(yrField.getText());
            book.setPublishYear(yearStr.matches("\\d{4}") ? Integer.parseInt(yearStr) : 0);

            book.setSection(sectionBox.getValue() != null
                    ? sectionBox.getValue() : CatalogSection.GENERAL);

            final TextField subjField = subjectField;
            String subj = nvl(subjField.getText());
            book.setSubject(subj.isBlank() ? null : subj);

            book.setGradeLevel(gradeSpinner.getValue());

            return book;
        });
    }

    /** Null-safe trim helper. */
    private static String nvl(String s) {
        return s == null ? "" : s.trim();
    }
}
