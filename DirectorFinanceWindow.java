package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Финансовая аналитика с пояснениями расчётов.
 */
public class DirectorFinanceWindow {

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Финансы");

        Label title = new Label("💵 Финансовая аналитика");
        title.getStyleClass().add("page-title");

        Label hint = new Label("💡 Все показатели рассчитываются автоматически на основе данных из БД");
        hint.getStyleClass().add("text-hint-italic");

        VBox statsBox = new VBox(15);
        statsBox.setPadding(new Insets(15));

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Ежемесячный доход = сумма абонентских плат всех активных договоров
            String totalIncome = queryScalar(conn,
                    "SELECT COALESCE(SUM(t.monthly_fee), 0) FROM contracts c " +
                            "JOIN tariffs t ON c.tariff_id = t.id WHERE c.status = 'активно'");

            // Средний чек = общий доход / количество активных договоров
            String avgCheck = queryScalar(conn,
                    "SELECT COALESCE(AVG(t.monthly_fee), 0)::numeric(10,2) FROM contracts c " +
                            "JOIN tariffs t ON c.tariff_id = t.id WHERE c.status = 'активно'");

            // Количество активных договоров
            String activeContracts = queryScalar(conn,
                    "SELECT COUNT(*) FROM contracts WHERE status = 'активно'");

            // Стоимость оборудования на складе
            String stockValue = queryScalar(conn,
                    "SELECT COALESCE(SUM(price), 0) FROM equipment WHERE status = 'на складе'");

            // Количество оборудования на складе
            String stockCount = queryScalar(conn,
                    "SELECT COUNT(*) FROM equipment WHERE status = 'на складе'");

            // Стоимость выданного оборудования
            String issuedValue = queryScalar(conn,
                    "SELECT COALESCE(SUM(price), 0) FROM equipment WHERE status = 'выдано'");

            // Количество выданного оборудования
            String issuedCount = queryScalar(conn,
                    "SELECT COUNT(*) FROM equipment WHERE status = 'выдано'");

            // Общая стоимость всего оборудования
            String totalEquipment = queryScalar(conn,
                    "SELECT COALESCE(SUM(price), 0) FROM equipment");

            statsBox.getChildren().addAll(
                    makeRow("💵 Ежемесячный доход", totalIncome + " руб",
                            "Сумма абонентских плат " + activeContracts + " активных договоров"),
                    makeRow("📊 Средний чек абонента", avgCheck + " руб",
                            "Средняя абонентская плата по активным договорам"),
                    makeRow("📦 Оборудование на складе", stockValue + " руб (" + stockCount + " ед.)",
                            "Стоимость оборудования, доступного для выдачи"),
                    makeRow("🔧 Выданное оборудование", issuedValue + " руб (" + issuedCount + " ед.)",
                            "Стоимость оборудования у абонентов"),
                    makeRow("💰 Общая стоимость оборудования", totalEquipment + " руб",
                            "Суммарная стоимость всего оборудования компании")
            );
        } catch (Exception e) {
            e.printStackTrace();
            statsBox.getChildren().add(new Label("Ошибка: " + e.getMessage()));
        }

        Button btnBack = new Button("◀ Закрыть");
        btnBack.getStyleClass().add("btn-danger");
        btnBack.setOnAction(e -> stage.close());

        VBox layout = new VBox(15, title, hint, statsBox, btnBack);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 600, 500));
        Nav.show(stage);
    }

    private String queryScalar(Connection conn, String sql) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getString(1);
        }
        return "0";
    }

    private HBox makeRow(String label, String value, String description) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(3);
        Label l = new Label(label);
        l.getStyleClass().add("text-14");
        Label desc = new Label(description);
        desc.getStyleClass().add("text-hint-italic");
        content.getChildren().addAll(l, desc);
        Label v = new Label(value);
        v.getStyleClass().add("text-success-lg");
        row.getChildren().addAll(content, v);
        return row;
    }
}