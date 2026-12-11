package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Рабочее место менеджера по продажам.
 */
public class ManagerWindow {

    public void show(Stage primaryStage, String userName) {
        Stage stage = new Stage();
        stage.setTitle("Рабочее место менеджера");

        Label welcomeLabel = new Label("Здравствуйте, " + userName + "!");
        welcomeLabel.getStyleClass().add("text-success-italic");

        Label title = new Label("Менеджер по продажам");
        title.getStyleClass().add("app-title");
        Label subtitle = new Label("Выберите действие:");
        subtitle.getStyleClass().add("text-muted-lg");

        Button btnTariffs = createMenuButton("Посмотреть тарифы", "Просмотр доступных тарифных планов");
        Button btnEquipment = createMenuButton("Посмотреть оборудование", "Оборудование в наличии на складе");
        Button btnAddRequest = createMenuButton("Создать заявку", "Регистрация заявки и выбор времени выезда");
        Button btnViewRequests = createMenuButton("Посмотреть заявки", "Просмотр и обработка заявок");
        Button btnSchedule = createMenuButton("🕒 Свободные окна", "Расписание подключений 10:00–19:00");

        btnTariffs.setOnAction(e -> new TariffsWindow().show());
        btnEquipment.setOnAction(e -> new AvailableEquipmentWindow().show());
        btnAddRequest.setOnAction(e -> new AddRequestWindow(stage, null).show());
        btnViewRequests.setOnAction(e -> new RequestsListWindow().show());
        btnSchedule.setOnAction(e -> new ScheduleWindow().show());

        Button btnBack = new Button("◀ Назад в главное меню");
        btnBack.getStyleClass().addAll("btn-danger", "btn-lg");
        btnBack.setPrefWidth(320);
        btnBack.setOnAction(e -> stage.close());

        VBox layout = new VBox(14, title, welcomeLabel, subtitle, new Label(" "),
                btnTariffs, btnEquipment, btnAddRequest, btnViewRequests, btnSchedule,
                new Label(" "), btnBack);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(35));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 460, 680));
        stage.setResizable(false);
        Nav.show(stage);
    }

    private Button createMenuButton(String title, String description) {
        Button button = new Button();
        button.setPrefWidth(320);
        button.setPrefHeight(60);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-title");
        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("text-hint");

        VBox content = new VBox(3, titleLabel, descLabel);
        content.setAlignment(Pos.CENTER);
        button.setGraphic(content);

        button.getStyleClass().add("menu-card");
        return button;
    }
}