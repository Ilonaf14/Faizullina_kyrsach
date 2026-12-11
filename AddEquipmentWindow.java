package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.regex.Pattern;

public class AddEquipmentWindow {

    private static final Pattern MAC_PATTERN = Pattern.compile("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$");
    private static final Pattern SERIAL_PATTERN = Pattern.compile("^[A-Za-z0-9\\-]+$");

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Добавление оборудования");

        Label title = new Label("➕ Новое оборудование на склад");
        title.getStyleClass().add("page-title");

        TextField txtName = new TextField();
        txtName.setPromptText("Название (например: Роутер TP-Link Archer C6)");
        txtName.setPrefWidth(300);

        TextField txtSerial = new TextField();
        txtSerial.setPromptText("SN-ROUT-005");
        txtSerial.setPrefWidth(300);
        // Валидация серийника
        txtSerial.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty() || SERIAL_PATTERN.matcher(newText).matches()) return change;
            return null;
        }));

        TextField txtMac = new TextField();
        txtMac.setPromptText("AA:BB:CC:DD:EE:FF");
        txtMac.setPrefWidth(300);
        // Валидация MAC с автоформатированием
        txtMac.setTextFormatter(new TextFormatter<>(change -> {
            if (!change.isContentChange()) return change;
            String newText = change.getControlNewText().replaceAll("[^0-9A-Fa-f:]", "");
            if (newText.length() > 17) newText = newText.substring(0, 17);
            newText = formatMac(newText);
            change.setText(newText);
            change.setRange(0, change.getControlText().length());
            change.setCaretPosition(newText.length());
            change.setAnchor(newText.length());
            return change;
        }));

        ComboBox<String> cmbType = new ComboBox<>();
        cmbType.getItems().addAll("Роутер", "Приставка", "ONU-терминал", "Коммутатор", "Другое");
        cmbType.setPromptText("Тип устройства");
        cmbType.setPrefWidth(300);

        TextField txtPrice = new TextField();
        txtPrice.setPromptText("Цена (руб), например: 4250");
        txtPrice.setPrefWidth(300);

        Button btnSave = new Button("💾 Добавить");
        btnSave.getStyleClass().add("btn-success");
        Button btnCancel = new Button("Отмена");
        btnCancel.getStyleClass().add("btn-danger");

        btnSave.setOnAction(e -> {
            String name = txtName.getText().trim();
            String serial = txtSerial.getText().trim();
            String mac = txtMac.getText().trim();
            String type = cmbType.getValue();
            String priceStr = txtPrice.getText().trim().replace(",", ".");

            if (name.isEmpty() || serial.isEmpty() || type == null) {
                showAlert("Внимание", "Заполните название, серийный номер и тип!");
                return;
            }
            if (!SERIAL_PATTERN.matcher(serial).matches()) {
                showAlert("Ошибка", "Серийный номер: только латиница, цифры и дефисы!");
                return;
            }
            if (!MAC_PATTERN.matcher(mac).matches()) {
                showAlert("Ошибка", "MAC-адрес должен быть в формате AA:BB:CC:DD:EE:FF!");
                return;
            }
            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException ex) {
                showAlert("Ошибка", "Цена должна быть числом!");
                return;
            }
            if (price < 0) {
                showAlert("Ошибка", "Цена не может быть отрицательной!");
                return;
            }

            String sql = "INSERT INTO equipment (device_name, serial_number, mac_address, device_type, status, price) " +
                    "VALUES (?, ?, ?, ?, 'на складе', ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, name);
                stmt.setString(2, serial);
                stmt.setString(3, mac.toUpperCase());
                stmt.setString(4, type);
                stmt.setDouble(5, price);
                stmt.executeUpdate();
            } catch (Exception ex) {
                ex.printStackTrace();
                if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("duplicate")) {
                    showAlert("Ошибка", "Серийный номер '" + serial + "' уже есть на складе!");
                } else {
                    showAlert("Ошибка БД", ex.getMessage());
                }
                return;
            }

            showAlert("Успех", "Оборудование добавлено на склад!\n" + name + " — " + price + " руб");
            stage.close();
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
        Nav.show(stage);
    }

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