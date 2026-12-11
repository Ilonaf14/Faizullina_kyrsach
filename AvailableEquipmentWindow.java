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

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Оборудование в наличии (только со статусом 'на складе').
 * Показывает цену оборудования.
 */
public class AvailableEquipmentWindow {

    private final ObservableList<Equipment> data = FXCollections.observableArrayList();
    private Label info;

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Оборудование в наличии");

        Label title = new Label("Оборудование в наличии на складе");
        title.getStyleClass().add("page-title");

        TableView<Equipment> table = new TableView<>(data);
        TableStyles.apply(table);

        TableColumn<Equipment, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Equipment, String> colName = new TableColumn<>("Название");
        colName.setCellValueFactory(new PropertyValueFactory<>("deviceName"));
        colName.setPrefWidth(230);

        TableColumn<Equipment, String> colSerial = new TableColumn<>("Серийный номер");
        colSerial.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));
        colSerial.setPrefWidth(150);

        TableColumn<Equipment, String> colMac = new TableColumn<>("MAC-адрес");
        colMac.setCellValueFactory(new PropertyValueFactory<>("macAddress"));
        colMac.setPrefWidth(160);

        TableColumn<Equipment, String> colType = new TableColumn<>("Тип");
        colType.setCellValueFactory(new PropertyValueFactory<>("deviceType"));
        colType.setPrefWidth(140);

        // НОВАЯ КОЛОНКА: Цена
        TableColumn<Equipment, BigDecimal> colPrice = new TableColumn<>("Цена (руб)");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(100);

        table.getColumns().addAll(colId, colName, colSerial, colMac, colType, colPrice);

        Button btnRefresh = new Button("🔄 Обновить");
        btnRefresh.getStyleClass().add("btn-warning");
        btnRefresh.setOnAction(e -> load());

        Button btnBack = new Button("◀ Закрыть");
        btnBack.getStyleClass().add("btn-danger");
        btnBack.setOnAction(e -> stage.close());

        info = new Label();
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title, table, new HBox(10, btnRefresh, btnBack), info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 900, 450));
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
                e.setPrice(rs.getBigDecimal("price"));  // ← читаем цену
                data.add(e);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        info.setText("Всего единиц в наличии: " + data.size());
    }
}