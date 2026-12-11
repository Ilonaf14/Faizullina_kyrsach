package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Рабочее место сервис-инженера.
 */
public class EngineerWindow {

    public void show(Stage primaryStage, String userName) {
        Stage stage = new Stage();
        stage.setTitle("Рабочее место сервис-инженера");

        Label title = new Label("Сервис-инженер");
        title.getStyleClass().add("app-title");
        Label subtitle = new Label("Выберите действие:");
        subtitle.getStyleClass().add("text-muted-lg");

        Button btnJobs = createMenuButton("Заявки на монтаж", "Адреса и отметка о выполнении");
        Button btnEquipment = createMenuButton("Оборудование в наличии", "Что можно взять со склада");
        Button btnContracts = createMenuButton("Договоры", "Просмотр и закрытие договоров");
        Button btnSchedule = createMenuButton("🕒 Свободные окна", "Расписание подключений 10:00–19:00");

        btnJobs.setOnAction(e -> new EngineerRequestsWindow().show());
        btnEquipment.setOnAction(e -> new AvailableEquipmentWindow().show());
        btnContracts.setOnAction(e -> new ContractsManageWindow().show());
        btnSchedule.setOnAction(e -> new ScheduleWindow().show());

        Button btnBack = new Button("◀ Назад в главное меню");
        btnBack.getStyleClass().addAll("btn-danger", "btn-lg");
        btnBack.setPrefWidth(320);
        btnBack.setOnAction(e -> stage.close());

        VBox layout = new VBox(15, title, subtitle, new Label(" "),
                btnJobs, btnEquipment, btnContracts, btnSchedule, new Label(" "), btnBack);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 460, 600));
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