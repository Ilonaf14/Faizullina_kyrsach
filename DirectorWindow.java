package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Рабочее место директора филиала.
 * Меню с кнопками для аналитики и управления.
 */
public class DirectorWindow {

    public void show(Stage primaryStage, String userName) {
        Stage stage = new Stage();
        stage.setTitle("Рабочее место директора филиала");

        Label title = new Label("Директор филиала — " + userName);
        title.getStyleClass().add("title-lg");

        Label subtitle = new Label("Аналитика и управление системой");
        subtitle.getStyleClass().add("text-muted");

        // ===== Кнопки меню =====
        Button btnSummary = createMenuButton("Общая сводка", "Ключевые показатели системы");
        Button btnTariffs = createMenuButton("Управление тарифами", "Добавление и редактирование тарифов");
        Button btnUsers = createMenuButton("Управление пользователями", "Создание сотрудников, генерация паролей");
        Button btnStock = createMenuButton("Склад", "Остатки оборудования и стоимость");
        Button btnRequests = createMenuButton("Заявки", "Распределение заявок по статусам");
        Button btnFinance = createMenuButton("Финансы", "Доход, средний чек, стоимость оборудования");

        // ===== Обработчики =====
        btnSummary.setOnAction(e -> new DirectorSummaryWindow().show());
        btnTariffs.setOnAction(e -> new DirectorTariffsWindow().show());
        btnUsers.setOnAction(e -> new DirectorUsersWindow().show());
        btnStock.setOnAction(e -> new DirectorStockWindow().show());
        btnRequests.setOnAction(e -> new DirectorRequestsWindow().show());
        btnFinance.setOnAction(e -> new DirectorFinanceWindow().show());

        Button btnBack = new Button("◀ Назад в главное меню");
        btnBack.getStyleClass().addAll("btn-danger", "btn-lg");
        btnBack.setPrefWidth(320);
        btnBack.setOnAction(e -> stage.close());

        VBox layout = new VBox(14, title, subtitle, new Label(" "),
                btnSummary, btnTariffs, btnUsers, btnStock, btnRequests, btnFinance,
                new Label(" "), btnBack);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(35));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 460, 700));
        stage.setResizable(false);
        Nav.show(stage);
    }

    private Button createMenuButton(String title, String description) {
        Button button = new Button();
        button.setPrefWidth(340);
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