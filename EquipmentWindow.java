package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.dao.EquipmentDAO;
import org.example.providersystem.model.Equipment;

import java.math.BigDecimal;
import java.util.List;

public class EquipmentWindow {
    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Оборудование");

        TableView<Equipment> table = new TableView<>();
        TableStyles.apply(table);

        TableColumn<Equipment, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(40);

        TableColumn<Equipment, String> colName = new TableColumn<>("Название");
        colName.setCellValueFactory(new PropertyValueFactory<>("deviceName"));
        colName.setPrefWidth(220);

        TableColumn<Equipment, String> colSerial = new TableColumn<>("Серийный номер");
        colSerial.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));
        colSerial.setPrefWidth(140);

        TableColumn<Equipment, String> colMac = new TableColumn<>("MAC-адрес");
        colMac.setCellValueFactory(new PropertyValueFactory<>("macAddress"));
        colMac.setPrefWidth(150);

        TableColumn<Equipment, String> colType = new TableColumn<>("Тип");
        colType.setCellValueFactory(new PropertyValueFactory<>("deviceType"));
        colType.setPrefWidth(120);

        TableColumn<Equipment, BigDecimal> colPrice = new TableColumn<>("Цена (руб)");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(100);

        TableColumn<Equipment, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(100);

        table.getColumns().addAll(colId, colName, colSerial, colMac, colType, colPrice, colStatus);

        EquipmentDAO dao = new EquipmentDAO();
        List<Equipment> list = dao.getAllEquipment();
        table.setItems(FXCollections.observableArrayList(list));

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().add(table);

        Scene scene = Ui.scene(layout, 950, 350);
        stage.setScene(scene);
        Nav.show(stage);
    }
}