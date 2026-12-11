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

public class WriteOffEquipmentWindow {

    private final ObservableList<Equipment> data = FXCollections.observableArrayList();
    private TableView<Equipment> table;
    private Label info;

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Списание оборудования");

        Label title = new Label("🗑 Списание непригодного оборудования");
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

        TableColumn<Equipment, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(100);

        table.getColumns().addAll(colId, colName, colSerial, colMac, colType, colStatus);

        Button btnRefresh = new Button("🔄 Обновить");
        Button btnWriteOff = new Button("🗑 Списать");
        Button btnEdit = new Button("✏️ Редактировать");
        Button btnBack = new Button("◀ Закрыть");

        btnRefresh.getStyleClass().add("btn-warning");
        btnWriteOff.getStyleClass().add("btn-delete");
        btnEdit.getStyleClass().add("btn-edit");
        btnBack.getStyleClass().add("btn-danger");

        btnRefresh.setOnAction(e -> load());
        btnWriteOff.setOnAction(e -> writeOffSelected());
        btnEdit.setOnAction(e -> editSelected());
        btnBack.setOnAction(e -> stage.close());

        info = new Label("Выберите оборудование и нажмите 'Списать'. Оборудование будет удалено из базы.");
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title, table,
                new HBox(10, btnRefresh, btnWriteOff, btnEdit, btnBack), info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 800, 450));
        Nav.show(stage);
        load();
    }

    private void load() {
        data.clear();
        String sql = "SELECT id, device_name, serial_number, mac_address, device_type, status, price " +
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
                e.setPrice(rs.getBigDecimal("price"));
                data.add(e);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void writeOffSelected() {
        Equipment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите оборудование из списка!");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение списания");
        confirm.setHeaderText("Списать " + selected.getDeviceName() + "?");
        confirm.setContentText("Серийный номер: " + selected.getSerialNumber() +
                "\n\nДействие необратимо — запись будет удалена из базы.");
        confirm.showAndWait().ifPresent(r -> {
            if (r != ButtonType.OK) return;
            String sql = "DELETE FROM equipment WHERE id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, selected.getId());
                stmt.executeUpdate();
            } catch (Exception e) {
                e.printStackTrace();
                if (e.getMessage() != null && e.getMessage().toLowerCase().contains("foreign key")) {
                    showAlert("Запрещено", "Оборудование привязано к договору! Сначала закройте договор.");
                } else {
                    showAlert("Ошибка БД", e.getMessage());
                }
                return;
            }
            showAlert("Успех", "Оборудование списано!");
            load();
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