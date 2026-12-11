package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Распределение заявок по статусам.
 */
public class DirectorRequestsWindow {

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Заявки");

        Label title = new Label("📋 Распределение заявок по статусам");
        title.getStyleClass().add("page-title");

        TableView<RequestStatRow> table = new TableView<>();
        TableStyles.apply(table);

        TableColumn<RequestStatRow, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(200);

        TableColumn<RequestStatRow, String> colCount = new TableColumn<>("Количество");
        colCount.setCellValueFactory(new PropertyValueFactory<>("count"));
        colCount.setPrefWidth(150);

        table.getColumns().addAll(colStatus, colCount);

        String sql = "SELECT status, COUNT(*) AS count FROM requests GROUP BY status ORDER BY count DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            ObservableList<RequestStatRow> data = FXCollections.observableArrayList();
            while (rs.next()) {
                data.add(new RequestStatRow(rs.getString("status"), rs.getString("count")));
            }
            table.setItems(data);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Button btnEdit = new Button("✏️ Редактировать заявки");
        btnEdit.getStyleClass().add("btn-primary");
        btnEdit.setOnAction(e -> new RequestsListWindow().show());

        Button btnBack = new Button("◀ Закрыть");
        btnBack.getStyleClass().add("btn-danger");
        btnBack.setOnAction(e -> stage.close());

        VBox layout = new VBox(12, title, table, new HBox(10, btnEdit, btnBack));
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 500, 400));
        Nav.show(stage);
    }

    public static class RequestStatRow {
        private final String status, count;
        public RequestStatRow(String status, String count) {
            this.status = status; this.count = count;
        }
        public String getStatus() { return status; }
        public String getCount() { return count; }
    }
}