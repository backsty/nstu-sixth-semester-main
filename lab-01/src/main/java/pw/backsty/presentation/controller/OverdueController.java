package pw.backsty.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pw.backsty.application.service.LendingService;
import pw.backsty.domain.model.lending.Loan;
import pw.backsty.domain.repository.LoanRepository;
import pw.backsty.presentation.ui.ConfirmDialog;
import pw.backsty.presentation.util.AlertHelper;
import pw.backsty.presentation.util.DateFormatter;
import pw.backsty.presentation.util.StatusStyleMapper;

import java.time.LocalDate;
import java.util.List;

/**
 * Контроллер экрана просроченных книг.
 *
 * <p>
 * Отображает таблицу просроченных абонементов,
 * позволяет запустить обработку просрочек вручную
 * и оформить возврат прямо с этого экрана.
 *
 * <p>
 * Связан с {@code /fxml/OverdueView.fxml}.
 */
public class OverdueController {

    private static final Logger log = LoggerFactory.getLogger(OverdueController.class);

    // ── FXML-поля ─────────────────────────────────────────────────────────────
    @FXML
    private TableView<Loan> overdueTable;
    @FXML
    private TableColumn<Loan, String> colReader;
    @FXML
    private TableColumn<Loan, String> colBook;
    @FXML
    private TableColumn<Loan, String> colDue;
    @FXML
    private TableColumn<Loan, String> colOverdueDays;
    @FXML
    private TableColumn<Loan, String> colStatus;
    @FXML
    private Label totalOverdueLabel;
    @FXML
    private Label lastCheckLabel;

    // ── Зависимости ───────────────────────────────────────────────────────────
    private final LendingService lendingService = AppContext.getInstance().getLendingService();
    private final LoanRepository loanRepository = AppContext.getInstance().getLoanRepository();

    private final ObservableList<Loan> overdueList = FXCollections.observableArrayList();

    // ── Инициализация ─────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        setupTable();
        loadOverdueLoans();
        log.debug("Экран просрочек инициализирован");
    }

    // ── Обработчики ───────────────────────────────────────────────────────────

    /**
     * Запустить обработку просрочек вручную:
     * обновить статусы, заблокировать билеты, отправить уведомления.
     */
    @FXML
    public void onProcessOverdue() {
        List<Loan> processed = lendingService.processOverdueLoans();
        loadOverdueLoans();

        String msg = processed.isEmpty()
                ? "Просроченных книг не обнаружено"
                : "Обработано просрочек: %d. Уведомления отправлены.".formatted(processed.size());
        AlertHelper.showInfo("Обработка просрочек", msg);
        updateLastCheckLabel();
    }

    /**
     * Принять выбранную просроченную книгу.
     */
    @FXML
    public void onReturnSelected() {
        Loan loan = overdueTable.getSelectionModel().getSelectedItem();
        if (loan == null) {
            AlertHelper.showWarning("Возврат", "Выберите абонемент в таблице");
            return;
        }
        try {
            lendingService.returnCopy(loan);
            loadOverdueLoans();
            AlertHelper.showSuccess("Книга возвращена: «%s» от %s".formatted(
                    loan.getBookCopy().getBook().getTitle(),
                    loan.getBorrower().getShortName()));
        } catch (IllegalStateException e) {
            AlertHelper.showError("Ошибка возврата", e.getMessage());
        }
    }

    /**
     * Обновить список просрочек вручную.
     */
    @FXML
    public void onRefresh() {
        loadOverdueLoans();
    }

    /**
     * Отметить выбранную книгу как утерянную.
     * <p>Экземпляр списывается с фонда (статус «Списан»),
     * абонемент переходит в статус «Утеряна».
     */
    @FXML
    public void onMarkLost() {
        Loan loan = overdueTable.getSelectionModel().getSelectedItem();
        if (loan == null) {
            AlertHelper.showWarning("Утеряна", "Выберите абонемент в таблице");
            return;
        }

        boolean ok = new ConfirmDialog(
                "Подтверждение утери",
                "Отметить книгу «%s» (инв.№%s) как утерянную?\nЧитатель: %s\nЭкземпляр будет списан с фонда."
                        .formatted(
                                loan.getBookCopy().getBook().getTitle(),
                                loan.getBookCopy().getInventoryNumber(),
                                loan.getBorrower().getShortName()))
                .showAndWait().orElse(false);
        if (!ok) return;

        try {
            lendingService.markLost(loan);
            loadOverdueLoans();
            AlertHelper.showSuccess("Книга «%s» отмечена как утерянная"
                    .formatted(loan.getBookCopy().getBook().getTitle()));
        } catch (IllegalStateException e) {
            AlertHelper.showError("Ошибка", e.getMessage());
        }
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private void setupTable() {
        colReader.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getBorrower().getShortName()));

        colBook.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getBookCopy().getBook().getTitle()));

        colDue.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                DateFormatter.formatShort(data.getValue().getDueDate())));

        colOverdueDays.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getOverdueDays() + " дн."));

        // Красная подсветка для большой просрочки
        colOverdueDays.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null
                        || getIndex() < 0
                        || getIndex() >= getTableView().getItems().size()) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(val);
                    Loan loan = getTableView().getItems().get(getIndex());
                    String color = loan.getOverdueDays() > 14 ? "#B71C1C" : "#C62828";
                    setStyle("-fx-text-fill: %s; -fx-font-weight: bold;".formatted(color));
                }
            }
        });

        colStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getStatus().getDisplayName()));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null
                        || getIndex() < 0
                        || getIndex() >= getTableView().getItems().size()) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(s);
                    Loan loan = getTableView().getItems().get(getIndex());
                    setStyle("-fx-text-fill: %s; -fx-font-weight: bold;"
                            .formatted(StatusStyleMapper.toHexColor(loan.getStatus())));
                }
            }
        });

        // Строка целиком — розовый фон
        overdueTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Loan loan, boolean empty) {
                super.updateItem(loan, empty);
                setStyle(empty || loan == null ? "" : "-fx-background-color: #FFF3E0;");
            }
        });

        overdueTable.setItems(overdueList);
        overdueTable.setPlaceholder(new Label("Просроченных книг нет ✅"));
    }

    private void loadOverdueLoans() {
        List<Loan> overdue = loanRepository.findOverdue(LocalDate.now());
        overdueList.setAll(overdue);
        if (totalOverdueLabel != null) {
            totalOverdueLabel.setText("Просрочено: " + overdue.size() + " кн.");
            totalOverdueLabel.setStyle(overdue.isEmpty()
                    ? "-fx-text-fill: #2E7D32;"
                    : "-fx-text-fill: #C62828; -fx-font-weight: bold;");
        }
    }

    private void updateLastCheckLabel() {
        if (lastCheckLabel != null) {
            lastCheckLabel.setText("Последняя проверка: "
                    + DateFormatter.formatDateTime(java.time.LocalDateTime.now()));
        }
    }
}
