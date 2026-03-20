package pw.backsty.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pw.backsty.application.service.LendingService;
import pw.backsty.application.service.QrCodeService;
import pw.backsty.domain.model.lending.LibraryCard;
import pw.backsty.domain.model.lending.LibraryCardStatus;
import pw.backsty.domain.model.person.Person;
import pw.backsty.domain.repository.LibraryCardRepository;
import pw.backsty.domain.repository.PersonRepository;
import pw.backsty.domain.model.education.SchoolClass;
import pw.backsty.domain.model.person.Student;
import pw.backsty.presentation.ui.ConfirmDialog;
import pw.backsty.presentation.ui.PersonFormDialog;
import pw.backsty.presentation.ui.QrCodeDialog;
import pw.backsty.presentation.ui.RenewCardDialog;
import pw.backsty.presentation.util.AlertHelper;
import pw.backsty.presentation.util.DateFormatter;
import pw.backsty.presentation.util.StatusStyleMapper;

import java.time.LocalDate;
import java.util.List;

/**
 * Контроллер экрана читательских билетов.
 */
public class LibraryCardController {

    private static final Logger log = LoggerFactory.getLogger(LibraryCardController.class);

    // ── FXML-поля ─────────────────────────────────────────────────────────────
    @FXML private TextField searchField;
    @FXML private TableView<LibraryCard> cardsTable;
    @FXML private TableColumn<LibraryCard, String> colCardNumber;
    @FXML private TableColumn<LibraryCard, String> colHolder;
    @FXML private TableColumn<LibraryCard, String> colStatus;
    @FXML private TableColumn<LibraryCard, String> colIssued;
    @FXML private TableColumn<LibraryCard, String> colExpiry;
    @FXML private TableColumn<LibraryCard, String> colBooks;
    @FXML private Label totalLabel;

    @FXML private ComboBox<Person> holderComboBox;
    @FXML private TextField newCardNumberField;

    // ── Зависимости ───────────────────────────────────────────────────────────
    private final LibraryCardRepository cardRepository = AppContext.getInstance().getCardRepository();
    private final PersonRepository personRepository    = AppContext.getInstance().getPersonRepository();
    private final LendingService lendingService        = AppContext.getInstance().getLendingService();
    private final QrCodeService qrCodeService          = AppContext.getInstance().getQrCodeService();

    private final ObservableList<LibraryCard> cardsList = FXCollections.observableArrayList();

    // ── Инициализация ─────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        setupTable();
        setupHolderComboBox();
        loadAllCards();
        log.debug("Экран читательских билетов инициализирован");
    }

    // ── Обработчики ───────────────────────────────────────────────────────────

    @FXML
    public void onSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isBlank()) { loadAllCards(); return; }
        List<LibraryCard> filtered = cardRepository.findAll().stream()
                .filter(c -> c.getCardNumber().toLowerCase().contains(query)
                        || c.getHolder().getFullName().toLowerCase().contains(query))
                .toList();
        cardsList.setAll(filtered);
        updateTotalLabel();
    }

    @FXML
    public void onCreateCard() {
        Person holder  = holderComboBox.getValue();
        String cardNum = newCardNumberField != null ? newCardNumberField.getText().trim() : "";

        if (holder == null) {
            AlertHelper.showWarning("Создание билета", "Выберите читателя");
            return;
        }
        if (cardNum.isBlank()) {
            AlertHelper.showWarning("Создание билета", "Введите номер билета");
            return;
        }

        try {
            LibraryCard card = lendingService.issueLibraryCard(holder, cardNum);
            qrCodeService.generateForLibraryCard(card);
            cardRepository.save(card);
            loadAllCards();
            AlertHelper.showSuccess("Билет №%s оформлен для %s"
                    .formatted(card.getCardNumber(), holder.getShortName()));
            clearCreateForm();
        } catch (IllegalStateException e) {
            AlertHelper.showError("Ошибка создания билета", e.getMessage());
        }
    }

    @FXML
    public void onRenewSelected() {
        LibraryCard card = getSelected("Продление");
        if (card == null) return;

        LocalDate newExpiry = new RenewCardDialog(card).showAndWait().orElse(null);
        if (newExpiry == null) return;

        try {
            lendingService.renewLibraryCard(card, newExpiry);
            cardsTable.refresh();
            AlertHelper.showSuccess("Билет №%s продлён до %s"
                    .formatted(card.getCardNumber(), DateFormatter.formatShort(newExpiry)));
        } catch (IllegalArgumentException e) {
            AlertHelper.showError("Ошибка продления", e.getMessage());
        }
    }

    /**
     * Открыть диалог создания нового читателя.
     * После добавления обновляет список читателей в форме создания билета.
     */
    @FXML
    public void onAddPerson() {
        List<SchoolClass> classes = personRepository.findAllStudents().stream()
                .map(Student::getSchoolClass)
                .distinct()
                .sorted(java.util.Comparator.comparingInt(SchoolClass::getGradeNumber)
                        .thenComparing(SchoolClass::getLetter))
                .toList();

        PersonFormDialog dialog = new PersonFormDialog(classes);
        dialog.showAndWait().ifPresent(person -> {
            personRepository.save(person);
            refreshHolderComboBox();
            AlertHelper.showSuccess("Читатель %s добавлен".formatted(person.getShortName()));
            log.info("Добавлен новый читатель: {} [{}]",
                    person.getFullName(), person.getClass().getSimpleName());
        });
    }

    @FXML
    public void onCancelSelected() {
        LibraryCard card = getSelected("Аннулирование");
        if (card == null) return;

        boolean ok = new ConfirmDialog("Аннулировать билет",
                "Аннулировать билет №%s (%s)?".formatted(
                        card.getCardNumber(), card.getHolder().getShortName()))
                .showAndWait().orElse(false);
        if (!ok) return;

        try {
            lendingService.cancelLibraryCard(card);
            cardsTable.refresh();
            AlertHelper.showSuccess("Билет №%s аннулирован".formatted(card.getCardNumber()));
        } catch (IllegalStateException e) {
            AlertHelper.showError("Аннулирование невозможно", e.getMessage());
        }
    }

    /**
     * Снять блокировку с выбранного билета.
     * Доступно только для статуса BLOCKED.
     */
    @FXML
    public void onUnblockSelected() {
        LibraryCard card = getSelected("Разблокировка");
        if (card == null) return;

        if (card.getStatus() != LibraryCardStatus.BLOCKED) {
            AlertHelper.showWarning("Разблокировка",
                    "Билет не заблокирован (статус: %s)"
                            .formatted(card.getStatus().getDisplayName()));
            return;
        }

        boolean ok = new ConfirmDialog("Снять блокировку",
                "Разблокировать билет №%s (%s)?\n\nУбедитесь, что все просрочки урегулированы."
                        .formatted(card.getCardNumber(), card.getHolder().getShortName()))
                .showAndWait().orElse(false);
        if (!ok) return;

        lendingService.unblockCard(card);
        cardsTable.refresh();
        AlertHelper.showSuccess("Блокировка с билета №%s снята".formatted(card.getCardNumber()));
    }

    @FXML
    public void onShowQr() {
        LibraryCard card = getSelected("QR-код");
        if (card == null) return;

        if (card.getQrCode() == null) {
            qrCodeService.generateForLibraryCard(card);
            cardRepository.save(card);
        }
        new QrCodeDialog(card.getQrCode(),
                "Билет №%s — %s".formatted(
                        card.getCardNumber(), card.getHolder().getShortName()))
                .showAndWait();
    }

    // ── Настройка таблицы ─────────────────────────────────────────────────────

    private void setupTable() {
        colCardNumber.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getCardNumber()));

        colHolder.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getHolder().getShortName()));

        colStatus.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStatus().getDisplayName()));

        colStatus.setCellFactory(col -> new TableCell<>() {
            private final Label label = new Label();
            {
                setGraphic(label);
                setText(null);
            }
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null || getIndex() >= getTableView().getItems().size()) {
                    label.setText(null);
                    label.getStyleClass().removeAll(
                            "card-active", "card-blocked", "card-expired", "card-cancelled");
                    return;
                }
                LibraryCard card = getTableView().getItems().get(getIndex());
                label.setText(status);
                label.setStyle("-fx-font-weight: bold;");
                // Обновляем CSS-класс (не inline style) — он сохраняется при выделении строки
                label.getStyleClass().removeAll(
                        "card-active", "card-blocked", "card-expired", "card-cancelled");
                label.getStyleClass().add(
                        StatusStyleMapper.toCardCssClass(card.getStatus()));
            }
        });

        colIssued.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        DateFormatter.formatShort(data.getValue().getIssuedDate())));

        colExpiry.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        DateFormatter.formatShort(data.getValue().getExpiryDate())));

        colBooks.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(data.getValue().getBooksOnHandCount())));

        cardsTable.setItems(cardsList);
        cardsTable.setPlaceholder(new Label("Читательские билеты не найдены"));
    }

    private void setupHolderComboBox() {
        if (holderComboBox == null) return;
        holderComboBox.setItems(FXCollections.observableArrayList(personRepository.findAll()));
        holderComboBox.setPromptText("Выберите читателя...");
        holderComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Person p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : p.getShortName());
            }
        });
        holderComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Person p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : p.getShortName());
            }
        });
    }

    // ── Вспомогательные методы ────────────────────────────────────────────────

    /** Возвращает выделенный билет или показывает предупреждение. */
    private LibraryCard getSelected(String action) {
        LibraryCard card = cardsTable.getSelectionModel().getSelectedItem();
        if (card == null) {
            AlertHelper.showWarning(action, "Выберите билет в таблице");
        }
        return card;
    }

    private void loadAllCards() {
        cardsList.setAll(cardRepository.findAll());
        updateTotalLabel();
    }

    private void updateTotalLabel() {
        if (totalLabel != null) {
            totalLabel.setText("Всего билетов: " + cardsList.size());
        }
    }

    private void clearCreateForm() {
        if (holderComboBox     != null) holderComboBox.setValue(null);
        if (newCardNumberField != null) newCardNumberField.clear();
    }

    private void refreshHolderComboBox() {
        if (holderComboBox == null) return;
        Person selected = holderComboBox.getValue();
        holderComboBox.setItems(
                FXCollections.observableArrayList(personRepository.findAll()));
        holderComboBox.setValue(selected);
    }
}
