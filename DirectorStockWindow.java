package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Склад: остатки оборудования с ценами.
 */
public class DirectorStockWindow {

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Склад оборудования");

        Label title = new Label("📡 Остатки оборудования на складе");
        title.getStyleClass().add("page-title");

        TableView<StockRow> table = new TableView<>();
        TableStyles.apply(table);

        TableColumn<StockRow, String> colType = new TableColumn<>("Тип устройства");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(180);

        TableColumn<StockRow, String> colModel = new TableColumn<>("Модель");
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));
        colModel.setPrefWidth(220);

        TableColumn<StockRow, String> colPrice = new TableColumn<>("Цена (руб)");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(100);

        TableColumn<StockRow, String> colOnStock = new TableColumn<>("На складе");
        colOnStock.setCellValueFactory(new PropertyValueFactory<>("onStock"));
        colOnStock.setPrefWidth(100);

        TableColumn<StockRow, String> colIssued = new TableColumn<>("Выдано");
        colIssued.setCellValueFactory(new PropertyValueFactory<>("issued"));
        colIssued.setPrefWidth(100);

        TableColumn<StockRow, String> colTotal = new TableColumn<>("Всего");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setPrefWidth(80);

        table.getColumns().addAll(colType, colModel, colPrice, colOnStock, colIssued, colTotal);

        String sql = "SELECT device_type AS type, device_name AS model, price, " +
                "SUM(CASE WHEN status = 'на складе' THEN 1 ELSE 0 END) AS on_stock, " +
                "SUM(CASE WHEN status = 'выдано' THEN 1 ELSE 0 END) AS issued, " +
                "COUNT(*) AS total " +
                "FROM equipment GROUP BY device_type, device_name, price ORDER BY device_type";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            ObservableList<StockRow> data = FXCollections.observableArrayList();
            while (rs.next()) {
                data.add(new StockRow(
                        rs.getString("type"),
                        rs.getString("model"),
                        rs.getBigDecimal("price").toPlainString() + " руб",
                        rs.getString("on_stock"),
                        rs.getString("issued"),
                        rs.getString("total")
                ));
            }
            table.setItems(data);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Button btnEdit = new Button("✏️ Редактировать оборудование");
        btnEdit.getStyleClass().add("btn-primary");
        btnEdit.setOnAction(e -> new DirectorEquipmentWindow().show());

        Button btnBack = new Button("◀ Закрыть");
        btnBack.getStyleClass().add("btn-danger");
        btnBack.setOnAction(e -> stage.close());

        VBox layout = new VBox(12, title, table, new HBox(10, btnEdit, btnBack));
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 850, 450));
        Nav.show(stage);
    }

    public static class StockRow {
        private final String type, model, price, onStock, issued, total;
        public StockRow(String type, String model, String price, String onStock, String issued, String total) {
            this.type = type; this.model = model; this.price = price;
            this.onStock = onStock; this.issued = issued; this.total = total;
        }
        public String getType() { return type; }
        public String getModel() { return model; }
        public String getPrice() { return price; }
        public String getOnStock() { return onStock; }
        public String getIssued() { return issued; }
        public String getTotal() { return total; }
    }
}