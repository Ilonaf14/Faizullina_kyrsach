package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.regex.Pattern;

/**
 * Окно редактирования оборудования.
 * Валидация MAC-адреса (XX:XX:XX:XX:XX:XX) и серийного номера.
 */
public class EditEquipmentWindow {

    private static final Pattern MAC_PATTERN = Pattern.compile("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$");
    private static final Pattern SERIAL_PATTERN = Pattern.compile("^[A-Za-z0-9\\-]+$");

    private final Stage ownerStage;
    private final Runnable refreshCallback;
    private final int equipmentId;

    private TextField txtName;
    private TextField txtSerial;
    private TextField txtMac;
    private ComboBox<String> cmbType;
    private TextField txtPrice;

    public EditEquipmentWindow(Stage ownerStage, Runnable refreshCallback, int equipmentId) {
        this.ownerStage = ownerStage;
        this.refreshCallback = refreshCallback;
        this.equipmentId = equipmentId;
    }

    public void show() {
        Stage stage = new Stage();
        stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        if (ownerStage != null) stage.initOwner(ownerStage);
        stage.setTitle("Редактирование оборудования №" + equipmentId);

        Label title = new Label("✏️ Редактирование оборудования");
        title.getStyleClass().add("page-title");

        txtName = new TextField();
        txtName.setPromptText("Название устройства");
        txtName.setPrefWidth(300);

        txtSerial = new TextField();
        txtSerial.setPromptText("SN-ROUT-001");
        txtSerial.setPrefWidth(300);
        // Валидация серийника: только латиница, цифры, дефисы
        txtSerial.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty() || SERIAL_PATTERN.matcher(newText).matches()) return change;
            return null;
        }));

        txtMac = new TextField();
        txtMac.setPromptText("AA:BB:CC:DD:EE:FF");
        txtMac.setPrefWidth(300);
        // Валидация MAC: только hex + двоеточия, автоформатирование
        txtMac.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.isContentChange()) return change;
            String newText = change.getControlNewText().replaceAll("[^0-9A-Fa-f:]", "");
            // Ограничиваем длину
            if (newText.length() > 17) newText = newText.substring(0, 17);
            // Автоформатирование: добавляем двоеточия
            newText = formatMac(newText);
            change.setText(newText);
            change.setRange(0, change.getControlText().length());
            change.setCaretPosition(newText.length());
            change.setAnchor(newText.length());
            return change;
        }));

        cmbType = new ComboBox<>();
        cmbType.getItems().addAll("Роутер", "Приставка", "ONU-терминал", "Коммутатор", "Другое");
        cmbType.setPromptText("Тип устройства");
        cmbType.setPrefWidth(300);

        txtPrice = new TextField();
        txtPrice.setPromptText("Цена (руб)");
        txtPrice.setPrefWidth(300);

        // Загружаем текущие данные
        loadEquipment();

        Button btnSave = new Button("💾 Сохранить");
        btnSave.getStyleClass().add("btn-success");
        Button btnCancel = new Button("Отмена");
        btnCancel.getStyleClass().add("btn-danger");

        btnSave.setOnAction(e -> {
            if (validate() && save()) stage.close();
        });
        btnCancel.setOnAction(e -> stage.close());

        Label hint = new Label("⚠️ MAC: формат AA:BB:CC:DD:EE:FF (только hex). Серийник: латиница, цифры, дефисы.");
        hint.getStyleClass().add("text-hint");
        hint.setWrapText(true);

        VBox form = new VBox(10, title,
                new Label("Название:"), txtName,
                new Label("Серийный номер:"), txtSerial,
                new Label("MAC-адрес:"), txtMac,
                new Label("Тип устройства:"), cmbType,
                new Label("Цена (руб):"), txtPrice,
                hint,
                new HBox(10, btnSave, btnCancel));
        form.setPadding(new Insets(20));
        form.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(form, 400, 520));
        stage.show();
    }

    private void loadEquipment() {
        String sql = "SELECT device_name, serial_number, mac_address, device_type, price FROM equipment WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, equipmentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                txtName.setText(rs.getString("device_name"));
                txtSerial.setText(rs.getString("serial_number"));
                txtMac.setText(rs.getString("mac_address"));
                cmbType.setValue(rs.getString("device_type"));
                txtPrice.setText(rs.getBigDecimal("price").toPlainString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean validate() {
        if (txtName.getText().trim().isEmpty()) {
            showAlert("Ошибка", "Введите название устройства!");
            return false;
        }
        if (txtSerial.getText().trim().isEmpty()) {
            showAlert("Ошибка", "Введите серийный номер!");
            return false;
        }
        if (!SERIAL_PATTERN.matcher(txtSerial.getText().trim()).matches()) {
            showAlert("Ошибка", "Серийный номер: только латиница, цифры и дефисы!");
            return false;
        }
        if (txtMac.getText().trim().isEmpty()) {
            showAlert("Ошибка", "Введите MAC-адрес!");
            return false;
        }
        if (!MAC_PATTERN.matcher(txtMac.getText().trim()).matches()) {
            showAlert("Ошибка", "MAC-адрес должен быть в формате AA:BB:CC:DD:EE:FF!");
            return false;
        }
        if (cmbType.getValue() == null) {
            showAlert("Ошибка", "Выберите тип устройства!");
            return false;
        }
        try {
            double price = Double.parseDouble(txtPrice.getText().trim().replace(",", "."));
            if (price < 0) {
                showAlert("Ошибка", "Цена не может быть отрицательной!");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Неверный формат цены!");
            return false;
        }
        return true;
    }

    private boolean save() {
        String sql = "UPDATE equipment SET device_name=?, serial_number=?, mac_address=?, device_type=?, price=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, txtName.getText().trim());
            stmt.setString(2, txtSerial.getText().trim());
            stmt.setString(3, txtMac.getText().trim().toUpperCase());
            stmt.setString(4, cmbType.getValue());
            stmt.setDouble(5, Double.parseDouble(txtPrice.getText().trim().replace(",", ".")));
            stmt.setInt(6, equipmentId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка БД", e.getMessage());
            return false;
        }
        showAlert("Успех", "Оборудование обновлено!");
        if (refreshCallback != null) refreshCallback.run();
        return true;
    }

    /** Автоформатирование MAC: добавляет двоеточия каждые 2 символа */
    private String formatMac(String raw) {
        String digits = raw.replaceAll(":", "");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && i % 2 == 0) sb.append(':');
            sb.append(digits.charAt(i));
        }
        return sb.toString().toUpperCase();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}