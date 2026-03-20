package pw.backsty.presentation.ui;

import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.GridPane;
import pw.backsty.domain.model.lending.Loan;
import pw.backsty.presentation.util.DateFormatter;
import pw.backsty.presentation.util.DialogHelper;

/**
 * Диалог продления абонемента (выдачи книги).
 *
 * <p>
 * Показывает информацию о выдаче и позволяет выбрать
 * количество дополнительных дней (1–90, по умолчанию 14).
 * Динамически обновляет показ нового срока возврата.
 *
 * <p>
 * Возвращает количество дней ({@link Integer}) при подтверждении
 * или {@code null} при отмене.
 */
public class ExtendLoanDialog extends Dialog<Integer> {

    public ExtendLoanDialog(Loan loan) {
        setTitle("Продление абонемента");
        setResizable(false);

        DialogHelper.setDialogHeader(this, "mdi2c-calendar-plus", "#2563EB", 22, "Продление абонемента");
        DialogHelper.centerOnContent(this);

        ButtonType btnExtend = new ButtonType("Продлить", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancel = new ButtonType("Отмена",   ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().setAll(btnExtend, btnCancel);

        Spinner<Integer> daysSpinner = new Spinner<>(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 90, 14));
        daysSpinner.setEditable(true);
        daysSpinner.setPrefWidth(100);

        Label newDueLabel = new Label(
                DateFormatter.formatShort(loan.getDueDate().plusDays(14)));
        newDueLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1565C0;");

        daysSpinner.valueProperty().addListener((obs, old, val) -> {
            if (val != null) {
                newDueLabel.setText(
                        DateFormatter.formatShort(loan.getDueDate().plusDays(val)));
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Книга:"),              0, 0);
        Label titleLabel = new Label(loan.getBookCopy().getBook().getTitle());
        titleLabel.setStyle("-fx-font-weight: bold;");
        grid.add(titleLabel, 1, 0);

        grid.add(new Label("Читатель:"),           0, 1);
        grid.add(new Label(loan.getBorrower().getShortName()), 1, 1);

        grid.add(new Label("Текущий срок:"),       0, 2);
        grid.add(new Label(DateFormatter.formatShort(loan.getDueDate())), 1, 2);

        grid.add(new Label("Продлить на (дней):"), 0, 3);
        grid.add(daysSpinner, 1, 3);

        grid.add(new Label("Новый срок:"),         0, 4);
        grid.add(newDueLabel, 1, 4);

        getDialogPane().setContent(grid);

        setResultConverter(btn -> btn == btnExtend ? daysSpinner.getValue() : null);
    }
}
