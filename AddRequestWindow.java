package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.providersystem.dao.ScheduleDAO;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

/**
 * Создание заявки: телефон по маске +7, адрес по частям,
 * дата и свободное окно подключения (10:00–19:00).
 */
public class AddRequestWindow {

    private final Stage ownerStage;
    private final Runnable refreshCallback;
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();

    private TextField txtName;
    private TextField txtPhone;
    private ComboBox<String> cmbCity;
    private ComboBox<String> cmbStreet;
    private TextField txtHouse;
    private TextField txtApt;
    private ComboBox<String> cmbTariff;
    private DatePicker dpDate;
    private ComboBox<String> cmbSlot;
    private TextArea txtComment;

    private Label errName, errPhone, errCity, errStreet, errHouse, errTariff, errSlot;

    public AddRequestWindow(Stage ownerStage, Runnable refreshCallback) {
        this.ownerStage = ownerStage;
        this.refreshCallback = refreshCallback;
    }

    public void show() {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        if (ownerStage != null) stage.initOwner(ownerStage);
        stage.setTitle("Новая заявка на подключение");

        txtName = new TextField();
        txtName.setPromptText("Иванов Иван Иванович");
        txtName.setPrefWidth(300);
        errName = createErrorLabel();

        txtPhone = PhoneMask.create();
        txtPhone.setPrefWidth(300);
        errPhone = createErrorLabel();

        cmbCity = new ComboBox<>();
        cmbCity.setEditable(true);
        cmbCity.getItems().addAll("Оренбург", "Москва", "Санкт-Петербург", "Самара",
                "Уфа", "Казань", "Екатеринбург", "Новосибирск");
        cmbCity.setValue("Оренбург");
        cmbCity.setPrefWidth(300);
        errCity = createErrorLabel();

        cmbStreet = new ComboBox<>();
        cmbStreet.setEditable(true);
        cmbStreet.getItems().addAll("ул. Орская", "ул. Чкалова", "ул. Терешковой", "ул. Ленина",
                "ул. Мира", "пр. Победы", "пр. Дзержинского", "ул. Советская",
                "ул. Гагарина", "ул. Салмышская", "ул. Степная", "ул. Центральная",
                "ул. Пролетарская", "ул. Комсомольская", "ул. Туркестанская", "ул. Родимцева");
        cmbStreet.setPromptText("Выберите из списка или введите свою");
        cmbStreet.setPrefWidth(300);
        errStreet = createErrorLabel();

        txtHouse = new TextField();
        txtHouse.setPromptText("Дом (до 10000)");
        txtHouse.setPrefWidth(130);
        txtHouse.setTextFormatter(numberFormatter());
        txtApt = new TextField();
        txtApt.setPromptText("Квартира (до 10000)");
        txtApt.setPrefWidth(125);
        txtApt.setTextFormatter(numberFormatter());
        errHouse = createErrorLabel();

        cmbTariff = new ComboBox<>();
        cmbTariff.setPromptText("Выберите тариф");
        cmbTariff.setPrefWidth(300);
        loadTariffs();
        errTariff = createErrorLabel();

        // ===== Дата и время подключения =====
        dpDate = new DatePicker(LocalDate.now());
        dpDate.setPrefWidth(160);
        dpDate.setOnAction(e -> loadSlots());

        cmbSlot = new ComboBox<>();
        cmbSlot.setPrefWidth(180);
        errSlot = createErrorLabel();
        loadSlots();

        txtComment = new TextArea();
        txtComment.setPromptText("Например: хочет подключение в субботу");
        txtComment.setPrefRowCount(3);
        txtComment.setPrefWidth(300);
        txtComment.setWrapText(true);

        txtName.textProperty().addListener((o, a, b) -> clearError(txtName, errName));
        txtPhone.textProperty().addListener((o, a, b) -> clearError(txtPhone, errPhone));
        cmbCity.getEditor().textProperty().addListener((o, a, b) -> clearError(cmbCity, errCity));
        cmbStreet.getEditor().textProperty().addListener((o, a, b) -> clearError(cmbStreet, errStreet));
        txtHouse.textProperty().addListener((o, a, b) -> clearError(txtHouse, errHouse));
        txtApt.textProperty().addListener((o, a, b) -> clearError(txtApt, errHouse));
        cmbTariff.valueProperty().addListener((o, a, b) -> clearError(cmbTariff, errTariff));
        cmbSlot.valueProperty().addListener((o, a, b) -> clearError(cmbSlot, errSlot));

        Button btnSave = new Button("💾 Создать заявку");
        btnSave.getStyleClass().addAll("btn-success", "btn-lg");
        Button btnCancel = new Button("Отмена");
        btnCancel.getStyleClass().addAll("btn-danger", "btn-lg");

        btnSave.setOnAction(e -> {
            if (validate() && saveRequest()) stage.close();
        });
        btnCancel.setOnAction(e -> stage.close());

        HBox buttons = new HBox(10, btnSave, btnCancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Label addrTitle = new Label("Адрес подключения");
        addrTitle.getStyleClass().add("form-section");
        Label timeTitle = new Label("Выезд инженера (рабочий день 10:00 – 19:00)");
        timeTitle.getStyleClass().add("form-section");

        HBox houseBox = new HBox(8, txtHouse, new Label("кв."), txtApt);
        houseBox.setAlignment(Pos.CENTER_LEFT);
        HBox slotBox = new HBox(8, dpDate, cmbSlot);
        slotBox.setAlignment(Pos.CENTER_LEFT);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.add(new Label("ФИО заявителя:"), 0, 0);
        grid.add(wrap(txtName, errName), 1, 0);
        grid.add(new Label("Телефон:"), 0, 1);
        grid.add(wrap(txtPhone, errPhone), 1, 1);
        grid.add(addrTitle, 0, 2, 2, 1);
        grid.add(new Label("Город:"), 0, 3);
        grid.add(wrap(cmbCity, errCity), 1, 3);
        grid.add(new Label("Улица:"), 0, 4);
        grid.add(wrap(cmbStreet, errStreet), 1, 4);
        grid.add(new Label("Дом / кв.:"), 0, 5);
        grid.add(wrap(houseBox, errHouse), 1, 5);
        grid.add(new Label("Тариф:"), 0, 6);
        grid.add(wrap(cmbTariff, errTariff), 1, 6);
        grid.add(timeTitle, 0, 7, 2, 1);
        grid.add(new Label("Дата и окно:"), 0, 8);
        grid.add(wrap(slotBox, errSlot), 1, 8);
        grid.add(new Label("Комментарий:"), 0, 9);
        grid.add(txtComment, 1, 9);

        VBox layout = new VBox(18, grid, buttons);
        layout.setPadding(new Insets(22));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 600, 790));
        stage.showAndWait();
    }

    /** Загружает только свободные окна на выбранную дату */
    private void loadSlots() {
        cmbSlot.getItems().clear();
        cmbSlot.setValue(null);
        LocalDate date = dpDate.getValue();
        if (date == null) return;

        for (int h : scheduleDAO.freeHours(date)) {
            cmbSlot.getItems().add(ScheduleDAO.label(h));
        }
        cmbSlot.setPromptText(cmbSlot.getItems().isEmpty()
                ? "Свободных окон нет" : "Выберите время");
    }

    /** Разрешает только цифры: не больше 5 знаков и значение не больше 10000. */
    private static TextFormatter<String> numberFormatter() {
        return new TextFormatter<>(change -> {
            String text = change.getControlNewText();
            if (!text.matches("\\d{0,5}")) return null;
            if (!text.isEmpty() && Integer.parseInt(text) > 10000) return null;
            return change;
        });
    }

    private boolean validate() {
        boolean ok = true;

        if (txtName.getText().trim().split("\\s+").length < 2) {
            showError(txtName, errName, "Введите фамилию и имя полностью");
            ok = false;
        }
        if (!PhoneMask.isComplete(txtPhone)) {
            showError(txtPhone, errPhone, "Введите номер полностью: +7 (XXX) XXX-XX-XX");
            ok = false;
        }
        if (cmbCity.getEditor().getText().trim().isEmpty()) {
            showError(cmbCity, errCity, "Выберите или введите город");
            ok = false;
        }
        if (cmbStreet.getEditor().getText().trim().isEmpty()) {
            showError(cmbStreet, errStreet, "Выберите или введите улицу");
            ok = false;
        }
        String house = txtHouse.getText().trim();
        String apt = txtApt.getText().trim();
        if (!house.matches("\\d+[А-Яа-яЁёA-Za-z]?(\\/\\d+)?")) {
            showError(txtHouse, errHouse, "Дом: число, можно с буквой (15, 15А, 12/1)");
            ok = false;
        } else if (!apt.isEmpty() && !apt.matches("\\d{1,4}")) {
            showError(txtApt, errHouse, "Квартира: только цифры");
            ok = false;
        }
        if (cmbTariff.getValue() == null) {
            showError(cmbTariff, errTariff, "Выберите тарифный план");
            ok = false;
        }
        LocalDate date = dpDate.getValue();
        if (date == null || date.isBefore(LocalDate.now())) {
            showError(cmbSlot, errSlot, "Выберите дату (не раньше сегодняшней)");
            ok = false;
        } else if (cmbSlot.getValue() == null) {
            showError(cmbSlot, errSlot, "Выберите свободное окно подключения");
            ok = false;
        }
        return ok;
    }

    private boolean saveRequest() {
        String name = txtName.getText().trim();
        String phone = PhoneMask.compact(txtPhone);
        String city = cmbCity.getEditor().getText().trim();
        String street = cmbStreet.getEditor().getText().trim();
        String house = txtHouse.getText().trim();
        String apt = txtApt.getText().trim();
        String address = "г. " + city + ", " + street + ", д. " + house;
        if (!apt.isEmpty()) address += ", кв. " + apt;

        String comment = txtComment.getText().trim();
        LocalDate date = dpDate.getValue();
        int hour = Integer.parseInt(cmbSlot.getValue().substring(0, 2));

        // Защита: вдруг окно заняли, пока форма была открыта
        if (!scheduleDAO.isFree(date, hour)) {
            showAlert("Внимание", "Это окно уже занято! Выберите другое.");
            loadSlots();
            return false;
        }

        int tariffId = -1;
        String sqlGetTariff = "SELECT id FROM tariffs WHERE name = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlGetTariff)) {
            stmt.setString(1, cmbTariff.getValue());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) tariffId = rs.getInt("id");
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (tariffId == -1) {
            showAlert("Ошибка", "Не удалось найти выбранный тариф в базе данных.");
            return false;
        }

        String sql = "INSERT INTO requests (full_name, phone, address, tariff_id, comment, status, visit_date, visit_hour) " +
                "VALUES (?, ?, ?, ?, ?, 'новая', ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, phone);
            stmt.setString(3, address);
            stmt.setInt(4, tariffId);
            stmt.setString(5, comment);
            stmt.setDate(6, java.sql.Date.valueOf(date));
            stmt.setInt(7, hour);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка БД", "Не удалось сохранить заявку: " + e.getMessage());
            return false;
        }

        showAlert("Успех", "Заявка создана!\n" + name + "\n" + phone + "\n" + address
                + "\nВыезд: " + date + ", " + ScheduleDAO.label(hour));
        if (refreshCallback != null) refreshCallback.run();
        return true;
    }

    private void loadTariffs() {
        String sql = "SELECT name FROM tariffs ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) cmbTariff.getItems().add(rs.getString("name"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Label createErrorLabel() {
        Label label = new Label();
        label.getStyleClass().add("error-text");
        label.setWrapText(true);
        label.setMaxWidth(320);
        label.setVisible(false);
        label.setManaged(false);
        return label;
    }

    private void showError(Control control, Label error, String message) {
        control.getStyleClass().add("field-error");
        error.setText(message);
        error.setVisible(true);
        error.setManaged(true);
    }

    private void clearError(Control control, Label error) {
        control.setStyle("");
        error.setVisible(false);
        error.setManaged(false);
    }

    private VBox wrap(Node node, Label error) {
        return new VBox(3, node, error);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}