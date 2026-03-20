package pw.backsty.presentation.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pw.backsty.domain.model.book.Book;
import pw.backsty.domain.model.book.CatalogSection;
import pw.backsty.domain.repository.BookRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Контроллер экрана учебников по классам.
 *
 * <p>Вместо TextbookSet-объектов строит группы динамически из BookRepository —
 * группирует учебники по номеру класса (gradeLevel).
 */
public class TextbookSetController {

    private static final Logger log = LoggerFactory.getLogger(TextbookSetController.class);

    // ── FXML-поля ─────────────────────────────────────────────────────────────
    @FXML private ComboBox<String> classFilter;
    @FXML private ListView<GradeGroup> setsListView;
    @FXML private ListView<Book>       textbooksListView;
    @FXML private Label setInfoLabel;
    @FXML private Label yearLabel;

    // ── Данные ────────────────────────────────────────────────────────────────
    private final BookRepository bookRepository = AppContext.getInstance().getBookRepository();

    /** Все группы (класс → список учебников), построенные из репозитория */
    private final List<GradeGroup> allGroups = new ArrayList<>();

    // ── Инициализация ─────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        setupSetsListView();
        setupTextbooksListView();
        setupSelectionListener();
        buildGroupsFromRepository();
        populateClassFilter();
        refreshList(allGroups);

        if (yearLabel != null) {
            int year = LocalDate.now().getYear();
            yearLabel.setText("Учебный год: %d/%d".formatted(year, year + 1));
        }
        log.debug("TextbookSetController инициализирован, групп: {}", allGroups.size());
    }

    // ── Обработчики ───────────────────────────────────────────────────────────

    @FXML
    public void onFilterByClass() {
        String selected = classFilter.getValue();
        if (selected == null || selected.isBlank()) {
            refreshList(allGroups);
        } else {
            // Парсим "8 класс" → 8
            int grade = parseGrade(selected);
            List<GradeGroup> filtered = allGroups.stream()
                    .filter(g -> g.grade() == grade)
                    .toList();
            refreshList(filtered);
        }
    }

    @FXML
    public void onClearFilter() {
        classFilter.setValue(null);
        refreshList(allGroups);
    }

    // ── Построение групп из репозитория ───────────────────────────────────────

    /**
     * Берёт все книги раздела TEXTBOOK из репозитория,
     * группирует по gradeLevel и создаёт GradeGroup для каждого класса.
     */
    private void buildGroupsFromRepository() {
        allGroups.clear();

        List<Book> allBooks = bookRepository.findAll();

        // Берём только учебники с указанным классом
        Map<Integer, List<Book>> byGrade = allBooks.stream()
                .filter(b -> b.getSection() == CatalogSection.TEXTBOOK)
                .filter(b -> b.getGradeLevel() > 0)
                .collect(Collectors.groupingBy(
                        Book::getGradeLevel,
                        TreeMap::new,   // сортировка по номеру класса
                        Collectors.toList()
                ));

        for (Map.Entry<Integer, List<Book>> entry : byGrade.entrySet()) {
            // Сортируем учебники по названию внутри класса
            List<Book> sorted = entry.getValue().stream()
                    .sorted(Comparator.comparing(Book::getTitle))
                    .toList();
            allGroups.add(new GradeGroup(entry.getKey(), sorted));
        }

        log.debug("Построено групп: {}", allGroups.size());
    }

    // ── Настройка UI ──────────────────────────────────────────────────────────

    private void setupSetsListView() {
        setsListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(GradeGroup group, boolean empty) {
                super.updateItem(group, empty);
                setText(empty || group == null ? null
                        : "%d класс  (%d учебников)".formatted(
                                group.grade(), group.books().size()));
            }
        });
        setsListView.setPlaceholder(new Label("Учебники не найдены"));
    }

    private void setupTextbooksListView() {
        textbooksListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Book book, boolean empty) {
                super.updateItem(book, empty);
                if (empty || book == null) {
                    setText(null);
                } else {
                    long available = book.getCopies().stream()
                            .filter(c -> c.getStatus() ==
                                    pw.backsty.domain.model.book.BookCopyStatus.AVAILABLE)
                            .count();
                    setText("%s  |  %s  |  Доступно: %d/%d".formatted(
                            book.getTitle(),
                            book.getAuthor(),
                            available,
                            book.getCopies().size()));
                }
            }
        });
        textbooksListView.setPlaceholder(new Label("Выберите класс слева"));
    }

    private void setupSelectionListener() {
        setsListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected != null) {
                        textbooksListView.setItems(
                                FXCollections.observableArrayList(selected.books()));
                        if (setInfoLabel != null) {
                            setInfoLabel.setText(
                                    "%d класс  ·  %d учебников".formatted(
                                            selected.grade(), selected.books().size()));
                        }
                    } else {
                        textbooksListView.getItems().clear();
                        if (setInfoLabel != null) setInfoLabel.setText("");
                    }
                });
    }

    private void populateClassFilter() {
        if (classFilter == null) return;
        List<String> items = allGroups.stream()
                .map(g -> g.grade() + " класс")
                .toList();
        classFilter.setItems(FXCollections.observableArrayList(items));
    }

    private void refreshList(List<GradeGroup> groups) {
        setsListView.setItems(FXCollections.observableArrayList(groups));
        textbooksListView.getItems().clear();
        if (setInfoLabel != null) setInfoLabel.setText("");
    }

    private int parseGrade(String label) {
        // "8 класс" → 8
        try {
            return Integer.parseInt(label.split(" ")[0]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ── Вспомогательная запись ────────────────────────────────────────────────

    /**
     * Группа учебников для одного номера класса.
     * Заменяет TextbookSet — не требует отдельного репозитория.
     */
    public record GradeGroup(int grade, List<Book> books) {
        @Override
        public String toString() {
            return grade + " класс (" + books.size() + " учебников)";
        }
    }
}
