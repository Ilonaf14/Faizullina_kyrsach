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

public class IssueEquipmentWindow {

    private final ObservableList<Equipment> data = FXCollections.observableArrayList();
    private TableView<Equipment> table;
    private Label info;

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Выдача оборудования");

        Label title = new Label("📤 Выдача оборудования инженеру");
        title.getStyleClass().add("page-title");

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
        Button btnIssue = new Button("📤 Выдать инженеру");
        Button btnEdit = new Button("✏️ Редактировать");
        Button btnBack = new Button("◀ Закрыть");

        btnRefresh.getStyleClass().add("btn-warning");
        btnIssue.getStyleClass().add("btn-primary");
        btnEdit.getStyleClass().add("btn-edit");
        btnBack.getStyleClass().add("btn-danger");

        btnRefresh.setOnAction(e -> load());
        btnIssue.setOnAction(e -> issueSelected());
        btnEdit.setOnAction(e -> editSelected());
        btnBack.setOnAction(e -> stage.close());

        info = new Label("Показано оборудование на складе. Выберите строку и нажмите 'Выдать инженеру'.");
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title, table,
                new HBox(10, btnRefresh, btnIssue, btnEdit, btnBack), info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 800, 450));
        Nav.show(stage);
        load();
    }

    private void load() {
        data.clear();
        String sql = "SELECT id, device_name, serial_number, mac_address, device_type, status, price " +
                "FROM equipment WHERE status = 'на складе' ORDER BY device_type, device_name";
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
                e.setPrice(rs.getBigDecimal("price"));
                data.add(e);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        info.setText("Оборудование на складе: " + data.size() + " единиц.");
    }

    private void issueSelected() {
        Equipment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите оборудование из списка!");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Выдать оборудование инженеру?");
        confirm.setContentText(selected.getDeviceName() + " (" + selected.getSerialNumber() + ")");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                String sql = "UPDATE equipment SET status = 'выдано' WHERE id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, selected.getId());
                    stmt.executeUpdate();
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Ошибка БД", e.getMessage());
                    return;
                }
                showAlert("Успех", "Оборудование выдано инженеру!");
                load();
            }
        });
    }

    private void editSelected() {
        Equipment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите оборудование из списка!");
            return;
        }
        new EditEquipmentWindow(null, this::load, selected.getId()).show();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}