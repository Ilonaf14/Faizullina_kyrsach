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
 * Приём оборудования, сданного инженером после монтажа.
 */
public class ReturnEquipmentWindow {

    private final ObservableList<Equipment> data = FXCollections.observableArrayList();
    private TableView<Equipment> table;  // <-- Вынесено в поле класса
    private Label info;                  // <-- Вынесено в поле класса

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Приём оборудования");

        Label title = new Label("🔄 Приём сданного оборудования");
        title.getStyleClass().add("page-title");

        // Инициализируем поле table
        table = new TableView<>(data);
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

        table.getColumns().addAll(colId, colName, colSerial, colMac, colType);

        Button btnRefresh = new Button("🔄 Обновить");
        Button btnAccept = new Button("✅ Принять на склад");
        Button btnBack = new Button("◀ Закрыть");

        btnRefresh.getStyleClass().add("btn-warning");
        btnAccept.getStyleClass().add("btn-success");
        btnBack.getStyleClass().add("btn-danger");

        btnRefresh.setOnAction(e -> load());
        btnAccept.setOnAction(e -> acceptSelected());
        btnBack.setOnAction(e -> stage.close());

        info = new Label("Показано оборудование со статусом 'выдано'. Выберите строку и нажмите 'Принять на склад'.");
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title, table,
                new HBox(10, btnRefresh, btnAccept, btnBack), info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 750, 450));
        Nav.show(stage);
        load();
    }

    private void load() {
        data.clear();
        String sql = "SELECT id, device_name, serial_number, mac_address, device_type, status " +
                "FROM equipment WHERE status = 'выдано' ORDER BY device_type, device_name";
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
        info.setText("Оборудование в статусе 'выдано': " + data.size() + " единиц.");
    }

    private void acceptSelected() {
        Equipment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите оборудование из списка!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Принять оборудование на склад?");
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
                    showAlert("Ошибка БД", "Не удалось принять оборудование: " + e.getMessage());
                    return;
                }
                showAlert("Успех", "Оборудование принято на склад!");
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