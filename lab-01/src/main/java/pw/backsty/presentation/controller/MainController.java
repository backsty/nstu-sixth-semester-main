package pw.backsty.presentation.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pw.backsty.presentation.util.AlertHelper;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Контроллер главного окна приложения.
 *
 * <p>
 * Управляет навигацией между экранами — загружает FXML-панели
 * в центральную область {@link BorderPane}.
 *
 * <p>
 * Связан с {@code /fxml/MainWindow.fxml}.
 */
public class MainController {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);

    @FXML
    private BorderPane rootPane;
    @FXML
    private StackPane centerPane;
    @FXML
    private Label statusLabel;
    @FXML
    private Label dateLabel;

    // ── Инициализация ─────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        updateDateLabel();
        showBookCatalog(); // экран по умолчанию при запуске
        log.info("Главное окно инициализировано");
    }

    // ── Навигация: меню каталог ───────────────────────────────────────────────

    @FXML
    public void showBookCatalog() {
        loadView("/fxml/BookCatalogView.fxml", "Каталог книг");
    }

    // ── Навигация: меню абонемент ─────────────────────────────────────────────

    @FXML
    public void showLoanIssue() {
        loadView("/fxml/LoanView.fxml", "Выдача книги");
    }

    @FXML
    public void showOverdue() {
        loadView("/fxml/OverdueView.fxml", "Просроченные книги");
    }

    // ── Навигация: меню читатели ──────────────────────────────────────────────

    @FXML
    public void showLibraryCards() {
        loadView("/fxml/LibraryCardView.fxml", "Читательские билеты");
    }

    @FXML
    public void showTextbookSets() {
        loadView("/fxml/TextbookSetView.fxml", "Комплекты учебников");
    }

    @FXML
    public void showReaderForm() {
        loadView("/fxml/ReaderFormView.fxml", "Формуляр читателя");
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    /**
     * Загружает FXML-панель в центр главного окна.
     *
     * @param fxmlPath путь к .fxml файлу в resources
     * @param title    название экрана для статус-бара
     */
    private void loadView(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            centerPane.getChildren().setAll(view);
            updateStatus(title);
            log.debug("Загружен экран: {}", fxmlPath);
        } catch (IOException e) {
            log.error("Ошибка загрузки экрана: {}", fxmlPath, e);
            AlertHelper.showError("Ошибка навигации",
                    "Не удалось открыть экран: " + title, e);
        }
    }

    private void updateStatus(String screenName) {
        if (statusLabel != null) {
            statusLabel.setText(screenName);
        }
    }

    private void updateDateLabel() {
        if (dateLabel != null) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.of("ru", "RU"));
            dateLabel.setText(LocalDate.now().format(fmt));
        }
    }
}
