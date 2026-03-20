package pw.backsty.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pw.backsty.application.service.LendingService;
import pw.backsty.application.service.QrCodeService;
import pw.backsty.domain.model.book.BookCopy;
import pw.backsty.domain.model.lending.LibraryCard;
import pw.backsty.domain.model.lending.Loan;
import pw.backsty.domain.model.lending.LoanStatus;
import pw.backsty.domain.repository.BookRepository;
import pw.backsty.domain.repository.LibraryCardRepository;
import pw.backsty.presentation.ui.ConfirmDialog;
import pw.backsty.presentation.ui.ExtendLoanDialog;
import pw.backsty.presentation.util.AlertHelper;
import pw.backsty.presentation.util.DateFormatter;

import java.util.Optional;

/**
 * Контроллер экрана выдачи и приёма книг.
 *
 * <p>
 * Поддерживает два режима:
 * <ul>
 * <li>Выдача — ввод номера билета + инв. номера книги</li>
 * <li>Приём — ввод инв. номера возвращаемой книги</li>
 * </ul>
 *
 * <p>
 * Связан с {@code /fxml/LoanView.fxml}.
 */
public class LoanController {

    private static final Logger log = LoggerFactory.getLogger(LoanController.class);

    // ── FXML-поля ─────────────────────────────────────────────────────────────
    @FXML
    private TabPane tabPane;

    // Вкладка «Выдача»
    @FXML
    private TextField cardNumberField;
    @FXML
    private TextField inventoryNumberField;
    @FXML
    private Spinner<Integer> daysSpinner;
    @FXML
    private Label cardInfoLabel;
    @FXML
    private Label bookInfoLabel;
    @FXML
    private Button issueButton;

    // Вкладка «Приём»
    @FXML
    private TextField returnInventoryField;
    @FXML
    private Label returnLoanInfoLabel;
    @FXML
    private Button returnButton;
    @FXML
    private Button extendButton;

    // Найденные объекты для выдачи
    private LibraryCard foundCard;
    private BookCopy foundCopy;
    private Loan foundLoanForReturn;

    // ── Зависимости ───────────────────────────────────────────────────────────
    private final LendingService lendingService = AppContext.getInstance().getLendingService();
    private final QrCodeService qrCodeService = AppContext.getInstance().getQrCodeService();
    private final LibraryCardRepository cardRepository = AppContext.getInstance().getCardRepository();
    private final BookRepository bookRepository = AppContext.getInstance().getBookRepository();

    // ── Инициализация ─────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        if (daysSpinner != null) {
            daysSpinner.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(
                            1, 60, LendingService.DEFAULT_LOAN_DAYS));
        }
        if (issueButton != null)
            issueButton.setDisable(true);
        if (returnButton != null)
            returnButton.setDisable(true);
    }

    // ── Выдача: обработчики ───────────────────────────────────────────────────

    @FXML
    public void onFindCard() {
        String cardNumber = cardNumberField.getText().trim();
        if (cardNumber.isBlank()) {
            AlertHelper.showWarning("Поиск билета", "Введите номер читательского билета");
            return;
        }

        Optional<LibraryCard> opt = cardRepository.findByCardNumber(cardNumber);
        if (opt.isEmpty()) {
            cardInfoLabel.setText("Билет не найден");
            cardInfoLabel.setStyle("-fx-text-fill: #C62828;");
            foundCard = null;
            refreshIssueButton();
            return;
        }

        foundCard = opt.get();
        if (foundCard.isBlocked()) {
            cardInfoLabel.setText("⛔ Билет %s (%s) — статус: %s".formatted(
                    foundCard.getCardNumber(),
                    foundCard.getHolder().getShortName(),
                    foundCard.getStatus().getDisplayName()));
            cardInfoLabel.setStyle("-fx-text-fill: #C62828;");
        } else {
            cardInfoLabel.setText("✅ %s — %s | На руках: %d кн.".formatted(
                    foundCard.getCardNumber(),
                    foundCard.getHolder().getShortName(),
                    foundCard.getBooksOnHandCount()));
            cardInfoLabel.setStyle("-fx-text-fill: #2E7D32;");
        }
        refreshIssueButton();
    }

    @FXML
    public void onFindBookCopy() {
        String inv = inventoryNumberField.getText().trim();
        if (inv.isBlank()) {
            AlertHelper.showWarning("Поиск книги", "Введите инвентарный номер");
            return;
        }

        // Ищем экземпляр по инв. номеру — перебираем все книги
        foundCopy = bookRepository.findAll().stream()
                .flatMap(b -> b.getCopies().stream())
                .filter(c -> normInv(c.getInventoryNumber()).equalsIgnoreCase(normInv(inv)))
                .findFirst()
                .orElse(null);

        if (foundCopy == null) {
            bookInfoLabel.setText("Экземпляр не найден");
            bookInfoLabel.setStyle("-fx-text-fill: #C62828;");
        } else if (!foundCopy.isAvailable()) {
            bookInfoLabel.setText("⛔ %s — статус: %s".formatted(
                    foundCopy.getBook().getTitle(),
                    foundCopy.getStatus().getDisplayName()));
            bookInfoLabel.setStyle("-fx-text-fill: #E65100;");
        } else {
            bookInfoLabel.setText("✅ «%s» — инв.№%s [Доступен]".formatted(
                    foundCopy.getBook().getTitle(),
                    foundCopy.getInventoryNumber()));
            bookInfoLabel.setStyle("-fx-text-fill: #2E7D32;");
        }
        refreshIssueButton();
    }

    @FXML
    public void onIssue() {
        if (foundCard == null || foundCopy == null)
            return;

        boolean ok = new ConfirmDialog(
                "Подтверждение выдачи",
                "Выдать «%s» читателю %s?".formatted(
                        foundCopy.getBook().getTitle(),
                        foundCard.getHolder().getShortName()))
                .showAndWait().orElse(false);

        if (!ok)
            return;

        try {
            Integer spinnerVal = daysSpinner != null ? daysSpinner.getValue() : null;
            int days = (spinnerVal != null) ? spinnerVal : LendingService.DEFAULT_LOAN_DAYS;
            Loan loan = lendingService.issueCopy(foundCopy, foundCard, days);
            AlertHelper.showSuccess(
                    "Книга выдана до %s".formatted(DateFormatter.formatShort(loan.getDueDate())));
            clearIssueForm();
        } catch (IllegalStateException e) {
            AlertHelper.showError("Выдача невозможна", e.getMessage());
        }
    }

    // ── Приём: обработчики ────────────────────────────────────────────────────

    @FXML
    public void onFindLoanForReturn() {
        String inv = returnInventoryField.getText().trim();
        if (inv.isBlank()) {
            AlertHelper.showWarning("Возврат", "Введите инвентарный номер");
            return;
        }

        // Ищем активный абонемент по инвентарному номеру
        foundLoanForReturn = AppContext.getInstance().getLoanRepository()
                .findAll().stream()
                .filter(l -> normInv(l.getBookCopy().getInventoryNumber()).equalsIgnoreCase(normInv(inv)))
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE
                        || l.getStatus() == LoanStatus.OVERDUE)
                .findFirst()
                .orElse(null);

        if (foundLoanForReturn == null) {
            returnLoanInfoLabel.setText("Активный абонемент не найден для инв.№" + inv);
            returnLoanInfoLabel.setStyle("-fx-text-fill: #C62828;");
            returnButton.setDisable(true);
            if (extendButton != null) extendButton.setDisable(true);
        } else {
            Loan l = foundLoanForReturn;
            String overdue = l.isOverdue()
                    ? " ⚠ ПРОСРОЧКА %d дн.".formatted(l.getOverdueDays())
                    : "";
            returnLoanInfoLabel.setText("«%s» — %s | Срок: %s%s".formatted(
                    l.getBookCopy().getBook().getTitle(),
                    l.getBorrower().getShortName(),
                    DateFormatter.formatShort(l.getDueDate()),
                    overdue));
            returnLoanInfoLabel.setStyle(l.isOverdue()
                    ? "-fx-text-fill: #C62828;"
                    : "-fx-text-fill: #1565C0;");
            returnButton.setDisable(false);
            // Продление недоступно для просроченных абонементов
            if (extendButton != null)
                extendButton.setDisable(l.getStatus() == LoanStatus.OVERDUE);
        }
    }

    @FXML
    public void onReturn() {
        if (foundLoanForReturn == null)
            return;

        boolean ok = new ConfirmDialog(
                "Подтверждение возврата",
                "Принять «%s» от %s?".formatted(
                        foundLoanForReturn.getBookCopy().getBook().getTitle(),
                        foundLoanForReturn.getBorrower().getShortName()))
                .showAndWait().orElse(false);

        if (!ok)
            return;

        try {
            lendingService.returnCopy(foundLoanForReturn);
            AlertHelper.showSuccess("Книга успешно возвращена");
            clearReturnForm();
        } catch (IllegalStateException e) {
            AlertHelper.showError("Ошибка возврата", e.getMessage());
        }
    }

    /**
     * Продлить абонемент — добавить дни к сроку возврата.
     */
    @FXML
    public void onExtendLoan() {
        if (foundLoanForReturn == null) return;

        Integer days = new ExtendLoanDialog(foundLoanForReturn).showAndWait().orElse(null);
        if (days == null) return;

        try {
            lendingService.extendLoan(foundLoanForReturn, days);
            // Обновляем информаций на экране
            Loan l = foundLoanForReturn;
            returnLoanInfoLabel.setText("«%s» — %s | Новый срок: %s".formatted(
                    l.getBookCopy().getBook().getTitle(),
                    l.getBorrower().getShortName(),
                    DateFormatter.formatShort(l.getDueDate())));
            returnLoanInfoLabel.setStyle("-fx-text-fill: #1565C0;");
            AlertHelper.showSuccess("Абонемент продлён на %d дн. (новый срок: %s)"
                    .formatted(days, DateFormatter.formatShort(l.getDueDate())));
            log.info("Продление абонемента: инв.№{} +{} дн.",
                    l.getBookCopy().getInventoryNumber(), days);
        } catch (IllegalStateException e) {
            AlertHelper.showError("Продление невозможно", e.getMessage());
        }
    }

    // ── Приватные методы ──────────────────────────────────────────────────────

    private void refreshIssueButton() {
        if (issueButton == null)
            return;
        issueButton.setDisable(
                foundCard == null || foundCard.isBlocked()
                        || foundCopy == null || !foundCopy.isAvailable());
    }

    private void clearIssueForm() {
        cardNumberField.clear();
        inventoryNumberField.clear();
        if (cardInfoLabel != null)
            cardInfoLabel.setText("");
        if (bookInfoLabel != null)
            bookInfoLabel.setText("");
        foundCard = null;
        foundCopy = null;
        refreshIssueButton();
    }

    private void clearReturnForm() {
        returnInventoryField.clear();
        if (returnLoanInfoLabel != null) returnLoanInfoLabel.setText("");
        foundLoanForReturn = null;
        if (returnButton  != null) returnButton.setDisable(true);
        if (extendButton  != null) extendButton.setDisable(true);
    }

    /**
     * Нормализует инвентарный номер для сравнения:
     * заменяет латинские љуквы, визуально идентичные кириллице, на кириллицу.
     * Пример: лат. A → кир. А, лат. X → кир. Х, лат. C → кир. С.
     */
    private static String normInv(String s) {
        if (s == null) return "";
        return s
                .replace('A', 'А').replace('a', 'а')
                .replace('B', 'В')  // uppercase only (b/в визуально не схожи)
                .replace('C', 'С').replace('c', 'с')
                .replace('E', 'Е').replace('e', 'е')
                .replace('H', 'Н')
                .replace('K', 'К').replace('k', 'к')
                .replace('M', 'М').replace('m', 'м')
                .replace('O', 'О').replace('o', 'о')
                .replace('P', 'Р')
                .replace('T', 'Т')
                .replace('X', 'Х').replace('x', 'х');
    }
}
