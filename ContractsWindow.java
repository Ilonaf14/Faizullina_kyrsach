package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.dao.ContractDAO;
import org.example.providersystem.model.Contract;

import java.time.LocalDate;
import java.util.List;

public class ContractsWindow {
    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Договоры / Подключения");
        TableView<Contract> table = new TableView<>();
        TableStyles.apply(table);

        TableColumn<Contract, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(40);

        TableColumn<Contract, String> colSub = new TableColumn<>("Абонент");
        colSub.setCellValueFactory(new PropertyValueFactory<>("subscriberName"));
        colSub.setPrefWidth(180);

        TableColumn<Contract, String> colTariff = new TableColumn<>("Тариф");
        colTariff.setCellValueFactory(new PropertyValueFactory<>("tariffName"));
        colTariff.setPrefWidth(130);

        TableColumn<Contract, String> colEq = new TableColumn<>("Оборудование");
        colEq.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        colEq.setPrefWidth(180);

        TableColumn<Contract, LocalDate> colDate = new TableColumn<>("Дата");
        colDate.setCellValueFactory(new PropertyValueFactory<>("contractDate"));
        colDate.setPrefWidth(100);

        TableColumn<Contract, String> colIp = new TableColumn<>("IP-адрес");
        colIp.setCellValueFactory(new PropertyValueFactory<>("ipAddress"));
        colIp.setPrefWidth(120);

        TableColumn<Contract, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(100);

        table.getColumns().addAll(colId, colSub, colTariff, colEq, colDate, colIp, colStatus);

        ContractDAO dao = new ContractDAO();
        List<Contract> list = dao.getAllContracts();
        table.setItems(FXCollections.observableArrayList(list));

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().add(table);

        Scene scene = Ui.scene(layout, 900, 350);
        stage.setScene(scene);
        Nav.show(stage);
    }
}