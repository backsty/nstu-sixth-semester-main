package pw.backsty.presentation.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import pw.backsty.domain.model.lending.LibraryCard;
import pw.backsty.presentation.util.DateFormatter;
import pw.backsty.presentation.util.DialogHelper;

import java.time.LocalDate;

/**
 * Диалог продления читательского билета с выбором даты.
 *
 * <p>
 * Показывает текущие данные читателя и позволяет выбрать новую
 * дату истечения в DatePicker (минимум — завтра).
 * По умолчанию предлагается +1 год от текущего срока.
 *
 * <p>
 * Возвращает выбранную {@link LocalDate} или {@code null} при отмене.
 */
public class RenewCardDialog extends Dialog<LocalDate> {

    public RenewCardDialog(LibraryCard card) {
        setTitle("Продление читательского билета");
        setResizable(false);

        DialogHelper.setDialogHeader(this, "mdi2c-calendar-plus", "#2563EB", 22, "Продление читательского билета");
        DialogHelper.centerOnContent(this);

        ButtonType btnRenew  = new ButtonType("Продлить",  ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancel = new ButtonType("Отмена",    ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().setAll(btnRenew, btnCancel);

        LocalDate today      = LocalDate.now();
        LocalDate minDate    = today.plusDays(1);
        LocalDate base       = card.getExpiryDate().isBefore(today) ? today : card.getExpiryDate();
        LocalDate defaultVal = base.plusYears(1);

        DatePicker picker = new DatePicker(defaultVal);
        picker.setPrefWidth(220);
        picker.setDayCellFactory(dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(minDate));
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Читатель:"),     0, 0);
        grid.add(new Label(card.getHolder().getFullName()), 1, 0);

        grid.add(new Label("Номер билета:"), 0, 1);
        grid.add(new Label("№" + card.getCardNumber()), 1, 1);

        grid.add(new Label("Текущий срок:"), 0, 2);
        Label currentExpiryLabel = new Label(DateFormatter.formatShort(card.getExpiryDate()));
        if (card.getExpiryDate().isBefore(today)) {
            currentExpiryLabel.setStyle("-fx-text-fill: #C62828; -fx-font-weight: bold;");
        }
        grid.add(currentExpiryLabel, 1, 2);

        grid.add(new Label("Новый срок: *"), 0, 3);
        grid.add(picker, 1, 3);

        Label hintLabel = new Label("Минимальный срок: " + DateFormatter.formatShort(minDate));
        hintLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #9E9E9E;");
        grid.add(hintLabel, 1, 4);

        getDialogPane().setContent(grid);

        // Блокируем кнопку «Продлить» если дата не выбрана или раньше минимума
        Button okBtn = (Button) getDialogPane().lookupButton(btnRenew);
        okBtn.setDisable(picker.getValue() == null
                || picker.getValue().isBefore(minDate));

        picker.valueProperty().addListener((obs, old, val) ->
                okBtn.setDisable(val == null || val.isBefore(minDate)));

        setResultConverter(btn -> btn == btnRenew ? picker.getValue() : null);
    }
}
