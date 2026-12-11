package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;
import org.example.providersystem.model.Equipment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Инвентаризация: сравнение фактического наличия с данными в базе.
 */
public class InventoryWindow {

    private final ObservableList<Equipment> data = FXCollections.observableArrayList();
    private Label info;

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Инвентаризация оборудования");

        Label title = new Label("📋 Инвентаризация оборудования на складе");
        title.getStyleClass().add("page-title");

        TableView<Equipment> table = new TableView<>(data);
        TableStyles.apply(table);

        TableColumn<Equipment, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Equipment, String> colName = new TableColumn<>("Название");
        colName.setCellValueFactory(new PropertyValueFactory<>("deviceName"));
        colName.setPrefWidth(200);

        TableColumn<Equipment, String> colSerial = new TableColumn<>("Серийный номер");
        colSerial.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));
        colSerial.setPrefWidth(140);

        TableColumn<Equipment, String> colMac = new TableColumn<>("MAC-адрес");
        colMac.setCellValueFactory(new PropertyValueFactory<>("macAddress"));
        colMac.setPrefWidth(140);

        TableColumn<Equipment, String> colType = new TableColumn<>("Тип");
        colType.setCellValueFactory(new PropertyValueFactory<>("deviceType"));
        colType.setPrefWidth(120);

        TableColumn<Equipment, String> colStatus = new TableColumn<>("Статус в БД");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(120);
        colStatus.setCellFactory(c -> new TableCell<Equipment, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("на складе".equals(item)) {
                        setStyle("-fx-text-fill: #4caf50; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #ff9800; -fx-font-weight: bold;");
                    }
                }
            }
        });

        table.getColumns().addAll(colId, colName, colSerial, colMac, colType, colStatus);

        Button btnRefresh = new Button("🔄 Обновить");
        Button btnMarkFound = new Button("✅ Есть на складе");
        Button btnBack = new Button("◀ Закрыть");

        btnRefresh.getStyleClass().add("btn-warning");
        btnMarkFound.getStyleClass().add("btn-success");
        btnBack.getStyleClass().add("btn-danger");

        btnRefresh.setOnAction(e -> load());
        btnMarkFound.setOnAction(e -> markAsFound());
        btnBack.setOnAction(e -> stage.close());

        info = new Label();
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title, table,
                new HBox(10, btnRefresh, btnMarkFound, btnBack), info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 850, 480));
        Nav.show(stage);
        load();
    }

    private void load() {
        data.clear();
        String sql = "SELECT id, device_name, serial_number, mac_address, device_type, status " +
                "FROM equipment ORDER BY device_type, device_name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Equipment e = new Equipment();
                e.setId(rs.getInt("id"));
                e.setDeviceName(rs.getString("device_name"));
                e.setSerialNumber(rs.getString("serial_number"));
                e.setMacAddress(rs.getString("mac_address"));
                e.setDeviceType(rs.getString("device_type"));
                e.setStatus(rs.getString("status"));
                data.add(e);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        long onStock = data.stream().filter(e -> "на складе".equals(e.getStatus())).count();
        long issued = data.stream().filter(e -> "выдано".equals(e.getStatus())).count();
        info.setText("Всего единиц: " + data.size() +
                "   |   На складе: " + onStock +
                "   |   Выдано: " + issued);
    }

    private void markAsFound() {
        Equipment selected = data.stream()
                .filter(e -> "выдано".equals(e.getStatus()))
                .findFirst()
                .orElse(null);

        if (selected == null) {
            showAlert("Внимание", "Нет оборудования со статусом 'выдано' для отметки.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Отметить оборудование как найденное?");
        confirm.setContentText(selected.getDeviceName() + " (" + selected.getSerialNumber() + ")");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                String sql = "UPDATE equipment SET status = 'на складе' WHERE id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, selected.getId());
                    stmt.executeUpdate();
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Ошибка БД", "Не удалось обновить статус: " + e.getMessage());
                    return;
                }
                showAlert("Успех", "Оборудование отмечено как найденное!");
                load();
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}