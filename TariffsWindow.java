package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.dao.TariffDAO;
import org.example.providersystem.model.Tariff;

import java.util.List;

public class TariffsWindow {
    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Тарифные планы");

        Label title = new Label("Тарифные планы");
        title.getStyleClass().add("page-title");

        TableView<Tariff> table = new TableView<>();
        TableStyles.apply(table);

        TableColumn<Tariff, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Tariff, String> colName = new TableColumn<>("Название");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setPrefWidth(150);

        TableColumn<Tariff, String> colIn = new TableColumn<>("Скорость (вход)");
        colIn.setCellValueFactory(new PropertyValueFactory<>("speedIn"));
        colIn.setPrefWidth(150);

        TableColumn<Tariff, String> colOut = new TableColumn<>("Скорость (исход)");
        colOut.setCellValueFactory(new PropertyValueFactory<>("speedOut"));
        colOut.setPrefWidth(150);

        TableColumn<Tariff, String> colFee = new TableColumn<>("Абон. плата (руб)");
        colFee.setCellValueFactory(new PropertyValueFactory<>("monthlyFee"));
        colFee.setPrefWidth(150);

        table.getColumns().addAll(colId, colName, colIn, colOut, colFee);

        TariffDAO dao = new TariffDAO();
        List<Tariff> tariffs = dao.getAllTariffs();
        table.setItems(FXCollections.observableArrayList(tariffs));

        Button btnBack = new Button("◀ Назад");
        btnBack.getStyleClass().addAll("btn-danger", "btn-md");
        btnBack.setOnAction(e -> stage.close());

        HBox bottom = new HBox(btnBack);
        bottom.setAlignment(Pos.CENTER_RIGHT);

        VBox layout = new VBox(12, title, table, bottom);
        layout.setPadding(new Insets(18));
        layout.getStyleClass().add("app-bg");
        VBox.setVgrow(table, Priority.ALWAYS);

        Scene scene = Ui.scene(layout, 760, 460);
        stage.setScene(scene);
        Nav.show(stage);
    }
}
