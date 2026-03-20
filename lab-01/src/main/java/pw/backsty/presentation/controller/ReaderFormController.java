package pw.backsty.presentation.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pw.backsty.domain.model.lending.LibraryCard;
import pw.backsty.domain.model.lending.Loan;
import pw.backsty.domain.model.lending.LoanHistoryEntry;
import pw.backsty.domain.repository.LibraryCardRepository;
import pw.backsty.presentation.util.AlertHelper;
import pw.backsty.presentation.util.DateFormatter;
import pw.backsty.presentation.util.StatusStyleMapper;

import java.util.Optional;

/**
 * Контроллер экрана формуляра читателя.
 *
 * <p>
 * Отображает полную историю выдач читателя по номеру билета.
 * При выборе абонемента показывает детальный лог изменений.
 *
 * <p>
 * Связан с {@code /fxml/ReaderFormView.fxml}.
 */
public class ReaderFormController {

    private static final Logger log = LoggerFactory.getLogger(ReaderFormController.class);

    // ── FXML-поля ─────────────────────────────────────────────────────────────
    @FXML
    private TextField cardSearchField;
    @FXML
    private Label holderInfoLabel;
    @FXML
    private Label cardStatusLabel;

    @FXML
    private TableView<Loan> loansTable;
    @FXML
    private TableColumn<Loan, String> colBook;
    @FXML
    private TableColumn<Loan, String> colIssued;
    @FXML
    private TableColumn<Loan, String> colDue;
    @FXML
    private TableColumn<Loan, String> colReturned;
    @FXML
    private TableColumn<Loan, String> colLoanStatus;

    @FXML
    private TableView<LoanHistoryEntry> historyTable;
    @FXML
    private TableColumn<LoanHistoryEntry, String> colHistTimestamp;
    @FXML
    private TableColumn<LoanHistoryEntry, String> colHistStatus;
    @FXML
    private TableColumn<LoanHistoryEntry, String> colHistNote;

    // ── Зависимости ───────────────────────────────────────────────────────────
    private final LibraryCardRepository cardRepository = AppContext.getInstance().getCardRepository();

    private LibraryCard currentCard;

    // ── Инициализация ─────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        setupLoansTable();
        setupHistoryTable();
        setupSelectionListener();
        log.debug("Формуляр читателя инициализирован");
    }

    // ── Обработчики ───────────────────────────────────────────────────────────

    @FXML
    public void onFindCard() {
        String cardNum = cardSearchField.getText().trim();
        if (cardNum.isBlank()) {
            AlertHelper.showWarning("Формуляр", "Введите номер читательского билета");
            return;
        }

        Optional<LibraryCard> opt = cardRepository.findByCardNumber(cardNum);
        if (opt.isEmpty()) {
            AlertHelper.showWarning("Формуляр", "Билет №" + cardNum + " не найден");
            clearView();
            return;
        }

        currentCard = opt.get();
        showCardInfo(currentCard);
        loansTable.setItems(
                FXCollections.observableArrayList(currentCard.getLoanHistory()));
        historyTable.getItems().clear();
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private void showCardInfo(LibraryCard card) {
        if (holderInfoLabel != null) {
            holderInfoLabel.setText(
                    "%s | Билет №%s | Выдан: %s | Действует до: %s".formatted(
                            card.getHolder().getFullName(),
                            card.getCardNumber(),
                            DateFormatter.formatShort(card.getIssuedDate()),
                            DateFormatter.formatShort(card.getExpiryDate())));
        }
        if (cardStatusLabel != null) {
            cardStatusLabel.setText(card.getStatus().getDisplayName());
            cardStatusLabel.setStyle("-fx-text-fill: %s; -fx-font-weight: bold;"
                    .formatted(StatusStyleMapper.toHexColor(card.getStatus())));
        }
    }

    private void setupLoansTable() {
        colBook.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getBookCopy().getBook().getTitle()));

        colIssued.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                DateFormatter.formatShort(data.getValue().getIssuedDate())));

        colDue.setCellValueFactory(data -> {
            Loan l = data.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                    DateFormatter.formatDueDate(l.getDueDate(), l.getReturnedDate()));
        });

        colReturned.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                DateFormatter.formatShort(data.getValue().getReturnedDate())));

        colLoanStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().getStatus().getDisplayName()));

        colLoanStatus.setCellFactory(col -> new TableCell<>() {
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

        loansTable.setPlaceholder(new Label("История выдач пуста"));
    }

    private void setupHistoryTable() {
        colHistTimestamp.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                DateFormatter.formatDateTime(data.getValue().timestamp())));

        colHistStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().status().getDisplayName()));

        colHistNote.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                data.getValue().note()));

        historyTable.setPlaceholder(new Label("Выберите абонемент для просмотра деталей"));
    }

    private void setupSelectionListener() {
        loansTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, loan) -> {
                    if (loan != null) {
                        historyTable.setItems(
                                FXCollections.observableArrayList(loan.getHistory()));
                    } else {
                        historyTable.getItems().clear();
                    }
                });
    }

    private void clearView() {
        currentCard = null;
        if (holderInfoLabel != null)
            holderInfoLabel.setText("");
        if (cardStatusLabel != null)
            cardStatusLabel.setText("");
        loansTable.getItems().clear();
        historyTable.getItems().clear();
    }
}
