package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Общая сводка: прежний список показателей, но каждую строку можно нажать
 * и посмотреть соответствующие записи.
 */
public class DirectorSummaryWindow {

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Общая сводка");

        Label title = new Label("📈 Общая сводка по системе");
        title.getStyleClass().add("page-title");

        Label hint = new Label("Нажмите на показатель, чтобы открыть список записей.");
        hint.getStyleClass().add("text-hint");

        VBox statsBox = new VBox(6);
        statsBox.setPadding(new Insets(4, 0, 0, 0));

        try (Connection conn = DatabaseConnection.getConnection()) {
            addRow(statsBox, "👥 Всего абонентов",
                    count(conn, "SELECT COUNT(*) FROM subscribers"),
                    () -> new SubscribersWindow().show());
            addRow(statsBox, "📄 Активных договоров",
                    count(conn, "SELECT COUNT(*) FROM contracts WHERE status = 'активно'"),
                    () -> new ContractsManageWindow().show());
            addRow(statsBox, "📋 Новых заявок",
                    count(conn, "SELECT COUNT(*) FROM requests WHERE status = 'новая'"),
                    () -> new RequestsListWindow().show("новая"));
            addRow(statsBox, "✅ Оформленных заявок",
                    count(conn, "SELECT COUNT(*) FROM requests WHERE status = 'оформлена'"),
                    () -> new RequestsListWindow().show("оформлена"));
            addRow(statsBox, "📡 Оборудования на складе",
                    count(conn, "SELECT COUNT(*) FROM equipment WHERE status = 'на складе'"),
                    () -> new DirectorEquipmentWindow().show("на складе"));
            addRow(statsBox, "🔧 Оборудования выдано",
                    count(conn, "SELECT COUNT(*) FROM equipment WHERE status = 'выдано'"),
                    () -> new DirectorEquipmentWindow().show("выдано"));
            addRow(statsBox, "💰 Всего тарифных планов",
                    count(conn, "SELECT COUNT(*) FROM tariffs"),
                    () -> new TariffsWindow().show());
            addRow(statsBox, "👤 Пользователей системы",
                    count(conn, "SELECT COUNT(*) FROM users"),
                    () -> new DirectorUsersWindow().show());
        } catch (Exception e) {
            e.printStackTrace();
            statsBox.getChildren().add(new Label("Ошибка загрузки: " + e.getMessage()));
        }

        Button btnBack = new Button("◀ Закрыть");
        btnBack.getStyleClass().add("btn-danger");
        btnBack.setOnAction(e -> stage.close());

        VBox layout = new VBox(10, title, hint, statsBox, btnBack);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 560, 560));
        Nav.show(stage);
    }

    private void addRow(VBox box, String title, String value, Runnable action) {
        Hyperlink link = new Hyperlink(title);
        link.getStyleClass().add("summary-link");
        link.setOnAction(e -> action.run());

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("text-info-lg");

        HBox row = new HBox(14, link, valueLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().add(row);
    }

    private String count(Connection conn, String sql) throws Exception {
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getString(1) : "0";
        }
    }
}
