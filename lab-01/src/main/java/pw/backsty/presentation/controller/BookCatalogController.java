package pw.backsty.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pw.backsty.domain.model.book.Book;
import pw.backsty.domain.model.book.BookCopy;
import pw.backsty.domain.model.book.CatalogSection;
import pw.backsty.domain.repository.BookRepository;
import pw.backsty.presentation.ui.AddCopyDialog;
import pw.backsty.presentation.ui.BookCopyCell;
import pw.backsty.presentation.ui.BookFormDialog;
import pw.backsty.presentation.ui.ConfirmDialog;
import pw.backsty.presentation.util.AlertHelper;

import java.util.List;

/**
 * Контроллер экрана каталога книг.
 *
 * <p>
 * Отображает таблицу книг с поиском по названию/автору
 * и фильтром по разделу каталога.
 * При выборе строки показывает экземпляры книги.
 *
 * <p>
 * Связан с {@code /fxml/BookCatalogView.fxml}.
 */
public class BookCatalogController {

    private static final Logger log = LoggerFactory.getLogger(BookCatalogController.class);

    // ── FXML-поля ─────────────────────────────────────────────────────────────
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<CatalogSection> sectionFilter;
    @FXML
    private TableView<Book> booksTable;
    @FXML
    private TableColumn<Book, String> colTitle;
    @FXML
    private TableColumn<Book, String> colAuthor;
    @FXML
    private TableColumn<Book, String> colIsbn;
    @FXML
    private TableColumn<Book, String> colSection;
    @FXML
    private TableColumn<Book, String> colAvailable;
    @FXML
    private ListView<BookCopy> copiesListView;
    @FXML
    private Label totalBooksLabel;
    @FXML
    private Label selectedBookInfoLabel;

    // ── Зависимости ───────────────────────────────────────────────────────────
    private final BookRepository bookRepository = AppContext.getInstance().getBookRepository();

    private final ObservableList<Book> booksList = FXCollections.observableArrayList();

    // ── Инициализация ─────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        setupTable();
        setupSectionFilter();
        setupCopiesList();
        setupSelectionListener();
        loadAllBooks();
        log.debug("Каталог книг инициализирован");
    }

    // ── Обработчики кнопок ────────────────────────────────────────────────────

    @FXML
    public void onSearch() {
        String query = searchField.getText().trim();
        CatalogSection section = sectionFilter.getValue();

        List<Book> result;

        if (!query.isBlank()) {
            // Поиск по названию + по автору — объединяем
            List<Book> byTitle = bookRepository.findByTitleContaining(query);
            List<Book> byAuthor = bookRepository.findByAuthorContaining(query);

            java.util.ArrayList<Book> merged = new java.util.ArrayList<>(byTitle);
            byAuthor.stream()
                    .filter(b -> !merged.contains(b))
                    .forEach(merged::add);

            // Применяем фильтр по разделу, если выбран
            if (section != null) {
                final CatalogSection selectedSection = section;
                result = merged.stream()
                        .filter(b -> b.getSection() == selectedSection)
                        .toList();
            } else {
                result = merged;
            }
        } else if (section != null) {
            result = bookRepository.findBySection(section);
        } else {
            result = bookRepository.findAll();
        }

        booksList.setAll(result);
        updateTotalLabel();
        log.debug("Поиск '{}': найдено {} книг", query, result.size());
    }

    @FXML
    public void onClearSearch() {
        searchField.clear();
        sectionFilter.setValue(null);
        loadAllBooks();
    }

    // ── CRUD обработчики ─────────────────────────────────────────────────────

    /**
     * Открыть диалог добавления новой книги в каталог.
     */
    @FXML
    public void onAddBook() {
        new BookFormDialog(null).showAndWait().ifPresent(book -> {
            bookRepository.save(book);
            loadAllBooks();
            log.info("Добавлена книга: {} / {}", book.getTitle(), book.getIsbn());
            AlertHelper.showSuccess("Книга «%s» добавлена в каталог".formatted(book.getTitle()));
        });
    }

    /**
     * Открыть диалог редактирования выбранной книги.
     */
    @FXML
    public void onEditBook() {
        Book book = getSelectedBook("Редактирование");
        if (book == null) return;

        new BookFormDialog(book).showAndWait().ifPresent(updated -> {
            bookRepository.save(updated);
            booksTable.refresh();
            showCopies(updated);
            log.info("Отредактирована книга: {} / {}", updated.getTitle(), updated.getIsbn());
            AlertHelper.showSuccess("Книга «%s» обновлена".formatted(updated.getTitle()));
        });
    }

    /**
     * Удалить выбранную книгу из каталога.
     * <p>Предупреждает если есть невозвращённые экземпляры.
     */
    @FXML
    public void onDeleteBook() {
        Book book = getSelectedBook("Удаление");
        if (book == null) return;

        long notAvailable = book.getCopies().stream()
                .filter(c -> !c.isAvailable()).count();
        if (notAvailable > 0) {
            AlertHelper.showWarning("Удаление невозможно",
                    "У книги «%s» есть %d недоступных экз. (выданы / на ремонте).\nВерните все экземпляры перед удалением."
                            .formatted(book.getTitle(), notAvailable));
            return;
        }

        boolean ok = new ConfirmDialog(
                "Удалить книгу",
                "Удалить «%s» (%s) и все экземпляры (%d шт.)?"
                        .formatted(book.getTitle(), book.getIsbn(), book.getTotalCopiesCount()))
                .showAndWait().orElse(false);
        if (!ok) return;

        bookRepository.delete(book.getId());
        loadAllBooks();
        copiesListView.getItems().clear();
        if (selectedBookInfoLabel != null) selectedBookInfoLabel.setText("");
        log.info("Удалена книга: {} / {}", book.getTitle(), book.getIsbn());
        AlertHelper.showSuccess("Книга «%s» удалена".formatted(book.getTitle()));
    }

    /**
     * Добавить новый печатный экземпляр к выбранной книге.
     */
    @FXML
    public void onAddCopy() {
        Book book = getSelectedBook("Добавление экз.");
        if (book == null) return;

        AddCopyDialog dlg = new AddCopyDialog(book);
        dlg.showAndWait().ifPresent(invNumber -> {
            // Проверяем уникальность инв. номера
            boolean duplicate = bookRepository.findAll().stream()
                    .flatMap(b -> b.getCopies().stream())
                    .anyMatch(c -> c.getInventoryNumber().equalsIgnoreCase(invNumber));
            if (duplicate) {
                AlertHelper.showError("Ошибка",
                        "Экземпляр с инв. номером «" + invNumber + "» уже существует");
                return;
            }

            BookCopy copy = new BookCopy(invNumber, book);
            if (!dlg.getNotes().isBlank()) copy.setNotes(dlg.getNotes());
            book.addCopy(copy);
            bookRepository.save(book);
            showCopies(book);
            booksTable.refresh();
            log.info("Добавлен экз. «{}» инв.№{}", book.getTitle(), invNumber);
            AlertHelper.showSuccess("Экземпляр инв.№%s добавлен в фонд".formatted(invNumber));
        });
    }

    /**
     * Удалить выбранный экземпляр экземпляр из фонда (списание).
     */
    @FXML
    public void onDeleteCopy() {
        Book book = getSelectedBook("Списание экз.");
        if (book == null) return;

        BookCopy copy = copiesListView.getSelectionModel().getSelectedItem();
        if (copy == null) {
            AlertHelper.showWarning("Списание", "Сначала выберите экземпляр в списке");
            return;
        }

        if (!copy.isAvailable()) {
            AlertHelper.showWarning("Списание невозможно",
                    "Экземпляр инв.№%s недоступен (статус: %s)."
                            .formatted(copy.getInventoryNumber(), copy.getStatus().getDisplayName()));
            return;
        }

        boolean ok = new ConfirmDialog(
                "Списать экземпляр",
                "Изъять из фонда экз. инв.№%s книги «%s»?"
                        .formatted(copy.getInventoryNumber(), book.getTitle()))
                .showAndWait().orElse(false);
        if (!ok) return;

        book.removeCopy(copy);
        bookRepository.save(book);
        showCopies(book);
        booksTable.refresh();
        log.info("Списан экз. «{}» инв.№{}", book.getTitle(), copy.getInventoryNumber());
        AlertHelper.showSuccess("Экземпляр инв.№%s списан".formatted(copy.getInventoryNumber()));
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private void setupTable() {
        colTitle.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getTitle()));
        colAuthor.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getAuthor()));
        colIsbn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getIsbn()));

        colSection.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getSection().getDisplayName()));

        colAvailable.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getAvailableCopiesCount() + " / "
                        + data.getValue().getTotalCopiesCount()));

        // Цвет строки по доступности
        booksTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Book book, boolean empty) {
                super.updateItem(book, empty);
                if (empty || book == null) {
                    setStyle("");
                } else if (book.getAvailableCopiesCount() == 0) {
                    setStyle("-fx-background-color: #FFEBEE;"); // нет в наличии — красноватый
                } else {
                    setStyle("");
                }
            }
        });

        booksTable.setItems(booksList);
        booksTable.setPlaceholder(new Label("Книги не найдены"));
    }

    private void setupSectionFilter() {
        sectionFilter.setItems(
                FXCollections.observableArrayList(CatalogSection.values()));
        sectionFilter.setPromptText("Все разделы");
    }

    private void setupCopiesList() {
        copiesListView.setCellFactory(lv -> new BookCopyCell());
        copiesListView.setPlaceholder(new Label("Выберите книгу для просмотра экземпляров"));
    }

    private void setupSelectionListener() {
        booksTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected != null) {
                        showCopies(selected);
                    } else {
                        copiesListView.getItems().clear();
                        if (selectedBookInfoLabel != null) {
                            selectedBookInfoLabel.setText("");
                        }
                    }
                });
    }

    private void showCopies(Book book) {
        copiesListView.setItems(
                FXCollections.observableArrayList(book.getCopies()));

        if (selectedBookInfoLabel != null) {
            selectedBookInfoLabel.setText(
                    "«%s» — %s | Доступно: %d из %d экз.".formatted(
                            book.getTitle(),
                            book.getAuthor(),
                            book.getAvailableCopiesCount(),
                            book.getTotalCopiesCount()));
        }
    }

    private void loadAllBooks() {
        booksList.setAll(bookRepository.findAll());
        updateTotalLabel();
    }

    private void updateTotalLabel() {
        if (totalBooksLabel != null) {
            totalBooksLabel.setText("Всего книг: " + booksList.size());
        }
    }

    /** Возвращает выделенную книгу или показывает предупреждение. */
    private Book getSelectedBook(String action) {
        Book book = booksTable.getSelectionModel().getSelectedItem();
        if (book == null) {
            AlertHelper.showWarning(action, "Сначала выберите книгу в таблице");
        }
        return book;
    }
}
