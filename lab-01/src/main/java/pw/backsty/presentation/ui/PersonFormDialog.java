package pw.backsty.presentation.ui;

import java.util.List;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;
import pw.backsty.domain.model.education.SchoolClass;
import pw.backsty.domain.model.person.ExternalPerson;
import pw.backsty.domain.model.person.Person;
import pw.backsty.domain.model.person.Student;
import pw.backsty.domain.model.person.Teacher;
import pw.backsty.presentation.util.DialogHelper;

/**
 * Диалог создания нового читателя (Student / Teacher / ExternalPerson).
 *
 * <p>
 * Тип читателя выбирается в ComboBox вверху формы —
 * тип-специфичные поля автоматически отображаются / скрываются.
 *
 * <p>
 * Передайте список {@link SchoolClass} чтобы заполнить выпадающий список;
 * если список пуст, поле класса всё равно отображается (пустой ComboBox).
 */
public class PersonFormDialog extends Dialog<Person> {

    private static final String TYPE_STUDENT  = "Ученик";
    private static final String TYPE_TEACHER  = "Учитель";
    private static final String TYPE_EXTERNAL = "Внешнее лицо";

    public PersonFormDialog(List<SchoolClass> schoolClasses) {
        setTitle("Добавить читателя");
        setResizable(true);

        // ── Иконка и заголовок в шапке диалога ───────────────────────────────
        DialogHelper.setDialogHeader(this, "mdi2a-account-plus", "#6366f1", 24, "Заполните данные читателя");

        // ── Центрирование и CSS при показе ───────────────────────────────────
        DialogHelper.centerOnContent(this);

        ButtonType btnAdd    = new ButtonType("Добавить", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancel = new ButtonType("Отмена",   ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().setAll(btnAdd, btnCancel);

        // ── Общие поля ────────────────────────────────────────────────────────
        ComboBox<String> typeBox      = new ComboBox<>();
        typeBox.getItems().addAll(TYPE_STUDENT, TYPE_TEACHER, TYPE_EXTERNAL);
        typeBox.setValue(TYPE_STUDENT);

        TextField lastNameField   = new TextField();
        TextField firstNameField  = new TextField();
        TextField patronymicField = new TextField();
        TextField phoneField      = new TextField();
        TextField emailField      = new TextField();

        lastNameField.setPromptText("Фамилия");
        firstNameField.setPromptText("Имя");
        patronymicField.setPromptText("Отчество (необязательно)");
        phoneField.setPromptText("+7 (XXX) XXX-XX-XX");
        emailField.setPromptText("email@example.com");

        // ── Поля ученика ──────────────────────────────────────────────────────
        ComboBox<SchoolClass> classBox = new ComboBox<>();
        classBox.getItems().addAll(schoolClasses);
        if (!schoolClasses.isEmpty()) classBox.setValue(schoolClasses.get(0));
        classBox.setConverter(new StringConverter<>() {
            @Override public String toString(SchoolClass sc) {
                return sc == null ? "" : sc.getDisplayName();
            }
            @Override public SchoolClass fromString(String s) { return null; }
        });
        classBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(SchoolClass sc, boolean empty) {
                super.updateItem(sc, empty);
                setText(empty || sc == null ? null : sc.getDisplayName());
            }
        });
        classBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(SchoolClass sc, boolean empty) {
                super.updateItem(sc, empty);
                setText(empty || sc == null ? null : sc.getDisplayName());
            }
        });

        // ── Поля учителя ──────────────────────────────────────────────────────
        TextField positionField = new TextField();
        positionField.setPromptText("Учитель / Завуч / Директор");

        // ── Поля внешнего лица ────────────────────────────────────────────────
        TextField orgField   = new TextField();
        TextField docIdField = new TextField();
        orgField.setPromptText("Место работы / учёбы");
        docIdField.setPromptText("Номер документа");

        // ── Метки тип-специфичных полей ───────────────────────────────────────
        Label lblClass    = new Label("Класс: *");
        Label lblPosition = new Label("Должность:");
        Label lblOrg      = new Label("Организация:");
        Label lblDocId    = new Label("Документ:");

        // ── Компоновка ────────────────────────────────────────────────────────
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 24, 16, 24));

        ColumnConstraints col0 = new ColumnConstraints();
        col0.setMinWidth(110);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col0, col1);

        // Ширина всех полей ввода
        for (TextField tf : List.of(lastNameField, firstNameField, patronymicField,
                phoneField, emailField, positionField, orgField, docIdField)) {
            tf.setPrefWidth(260);
        }
        typeBox.setPrefWidth(260);
        classBox.setPrefWidth(260);

        int row = 0;
        grid.add(new Label("Тип читателя: *"), 0, row); grid.add(typeBox,         1, row++);
        grid.add(new Separator(), 0, row, 2, 1); row++;
        grid.add(new Label("Фамилия: *"),      0, row); grid.add(lastNameField,   1, row++);
        grid.add(new Label("Имя: *"),          0, row); grid.add(firstNameField,  1, row++);
        grid.add(new Label("Отчество:"),       0, row); grid.add(patronymicField, 1, row++);
        grid.add(new Label("Телефон:"),        0, row); grid.add(phoneField,      1, row++);
        grid.add(new Label("E-mail:"),         0, row); grid.add(emailField,      1, row++);
        grid.add(new Separator(), 0, row, 2, 1); row++;

        // Тип-специфичные поля (всегда добавляем в сетку, управляем visible)
        grid.add(lblClass,    0, row); grid.add(classBox,      1, row++);
        grid.add(lblPosition, 0, row); grid.add(positionField, 1, row++);
        grid.add(lblOrg,      0, row); grid.add(orgField,      1, row++);
        grid.add(lblDocId,    0, row); grid.add(docIdField,    1, row++);

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(500);

        // ── Отображение полей по типу ─────────────────────────────────────────
        Runnable updateVisibility = () -> {
            String type = typeBox.getValue();
            boolean isStudent  = TYPE_STUDENT.equals(type);
            boolean isTeacher  = TYPE_TEACHER.equals(type);
            boolean isExternal = TYPE_EXTERNAL.equals(type);

            lblClass.setVisible(isStudent);    classBox.setVisible(isStudent);
            lblPosition.setVisible(isTeacher); positionField.setVisible(isTeacher);
            lblOrg.setVisible(isExternal);     orgField.setVisible(isExternal);
            lblDocId.setVisible(isExternal);   docIdField.setVisible(isExternal);

            // managedProperty контролирует место в сетке
            lblClass.setManaged(isStudent);    classBox.setManaged(isStudent);
            lblPosition.setManaged(isTeacher); positionField.setManaged(isTeacher);
            lblOrg.setManaged(isExternal);     orgField.setManaged(isExternal);
            lblDocId.setManaged(isExternal);   docIdField.setManaged(isExternal);
        };
        updateVisibility.run();
        typeBox.valueProperty().addListener((o, a, b) -> {
            updateVisibility.run();
            // Принудительно пересчитываем размер окна после скрытия/показа полей
            Platform.runLater(() -> {
                if (getDialogPane().getScene() == null) return;
                Window w = getDialogPane().getScene().getWindow();
                if (w instanceof Stage stage) stage.sizeToScene();
            });
        });

        // ── Валидация ─────────────────────────────────────────────────────────
        Button okBtn = (Button) getDialogPane().lookupButton(btnAdd);
        okBtn.setDisable(true);
        Runnable validate = () -> {
            boolean base = !lastNameField.getText().isBlank()
                        && !firstNameField.getText().isBlank();
            boolean typeOk = !TYPE_STUDENT.equals(typeBox.getValue())
                          || classBox.getValue() != null;
            okBtn.setDisable(!base || !typeOk);
        };
        lastNameField.textProperty().addListener((o, a, b) -> validate.run());
        firstNameField.textProperty().addListener((o, a, b) -> validate.run());
        typeBox.valueProperty().addListener((o, a, b) -> validate.run());
        classBox.valueProperty().addListener((o, a, b) -> validate.run());

        // ── Конвертер результата ─────────────────────────────────────────────
        setResultConverter(btn -> {
            if (btn != btnAdd) return null;

            String fn  = firstNameField.getText().trim();
            String ln  = lastNameField.getText().trim();
            String pat = patronymicField.getText().trim();
            String ph  = phoneField.getText().trim();
            String em  = emailField.getText().trim();

            Person person = switch (typeBox.getValue()) {
                case TYPE_STUDENT -> {
                    Student s = new Student(fn, ln, classBox.getValue());
                    if (!pat.isBlank()) s.setPatronymic(pat);
                    if (!ph.isBlank())  s.setPhone(ph);
                    if (!em.isBlank())  s.setEmail(em);
                    classBox.getValue().addStudent(s);
                    yield s;
                }
                case TYPE_TEACHER -> {
                    Teacher t = new Teacher(fn, ln);
                    if (!pat.isBlank()) t.setPatronymic(pat);
                    if (!ph.isBlank())  t.setPhone(ph);
                    if (!em.isBlank())  t.setEmail(em);
                    String pos = positionField.getText().trim();
                    if (!pos.isBlank()) t.setPosition(pos);
                    yield t;
                }
                default -> {          // TYPE_EXTERNAL
                    ExternalPerson ep = new ExternalPerson(fn, ln);
                    if (!pat.isBlank()) ep.setPatronymic(pat);
                    if (!ph.isBlank())  ep.setPhone(ph);
                    if (!em.isBlank())  ep.setEmail(em);
                    String org = orgField.getText().trim();
                    String doc = docIdField.getText().trim();
                    if (!org.isBlank()) ep.setOrganisation(org);
                    if (!doc.isBlank()) ep.setDocumentId(doc);
                    yield ep;
                }
            };
            return person;
        });
    }
}
