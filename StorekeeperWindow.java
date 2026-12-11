package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Рабочее место кладовщика.
 */
public class StorekeeperWindow {

    public void show(Stage primaryStage, String userName) {
        Stage stage = new Stage();
        stage.setTitle("Рабочее место кладовщика");

        Label title = new Label("📦 Кладовщик");
        title.getStyleClass().add("app-title");

        Label welcomeLabel = new Label("👋 Здравствуйте, " + userName + "!");
        welcomeLabel.getStyleClass().add("text-success-italic");

        Label subtitle = new Label("Выберите действие:");
        subtitle.getStyleClass().add("text-muted-lg");

        Button btnEquipment = createMenuButton("📡 Оборудование на складе", "Что есть в наличии");
        Button btnAdd = createMenuButton("➕ Добавить оборудование", "Поступление нового на склад");
        Button btnIssue = createMenuButton("📤 Выдать инженеру", "Выдача под монтаж");
        Button btnReturn = createMenuButton("🔄 Принять обратно", "Возврат от инженера");
        Button btnInventory = createMenuButton("📋 Инвентаризация", "Сверка склада с базой");
        Button btnWriteOff = createMenuButton("🗑 Списать непригодное", "Удалить сломанное из базы");

        btnEquipment.setOnAction(e -> new AvailableEquipmentWindow().show());
        btnAdd.setOnAction(e -> new AddEquipmentWindow().show());
        btnIssue.setOnAction(e -> new IssueEquipmentWindow().show());
        btnReturn.setOnAction(e -> new ReturnEquipmentWindow().show());
        btnInventory.setOnAction(e -> new InventoryWindow().show());
        btnWriteOff.setOnAction(e -> new WriteOffEquipmentWindow().show());

        Button btnBack = new Button("◀ Назад в главное меню");
        btnBack.getStyleClass().addAll("btn-danger", "btn-lg");
        btnBack.setPrefWidth(320);
        btnBack.setOnAction(e -> stage.close());

        VBox layout = new VBox(12, title, welcomeLabel, subtitle, new Label(" "),
                btnEquipment, btnAdd, btnIssue, btnReturn, btnInventory, btnWriteOff,
                new Label(" "), btnBack);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 460, 720));
        stage.setResizable(false);
        Nav.show(stage);
    }

    private Button createMenuButton(String title, String description) {
        Button button = new Button();
        button.setPrefWidth(320);
        button.setPrefHeight(56);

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