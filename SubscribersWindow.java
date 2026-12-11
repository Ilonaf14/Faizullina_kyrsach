package org.example.providersystem.ui;

import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.dao.SubscriberDAO;
import org.example.providersystem.model.Subscriber;

import java.util.List;

/**
 * Окно со списком абонентов.
 */
public class SubscribersWindow {

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Список абонентов");

        // Создаём таблицу
        TableView<Subscriber> table = new TableView<>();
        TableStyles.apply(table);

        // Колонки таблицы
        TableColumn<Subscriber, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Subscriber, String> colName = new TableColumn<>("ФИО");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setPrefWidth(200);

        TableColumn<Subscriber, String> colAddress = new TableColumn<>("Адрес");
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colAddress.setPrefWidth(250);

        TableColumn<Subscriber, String> colPhone = new TableColumn<>("Телефон");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPhone.setPrefWidth(150);

        TableColumn<Subscriber, String> colAccount = new TableColumn<>("Лицевой счёт");
        colAccount.setCellValueFactory(new PropertyValueFactory<>("accountNumber"));
        colAccount.setPrefWidth(120);

        TableColumn<Subscriber, LocalDate> colDate = new TableColumn<>("Дата подключения");
        colDate.setCellValueFactory(new PropertyValueFactory<>("contractDate"));
        colDate.setPrefWidth(130);

        table.getColumns().addAll(colId, colName, colAddress, colPhone, colAccount, colDate);

        // Загружаем данные из БД
        SubscriberDAO dao = new SubscriberDAO();
        List<Subscriber> subscribers = dao.getAllSubscribers();
        ObservableList<Subscriber> data = FXCollections.observableArrayList(subscribers);
        table.setItems(data);

        // Размещение
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().add(table);

        Scene scene = Ui.scene(layout, 920, 400);
        stage.setScene(scene);
        Nav.show(stage);
    }
}