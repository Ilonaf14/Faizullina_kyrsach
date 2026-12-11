package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** Закрепление оборудования за заявкой. */
public class RequestEquipmentWindow {

    private final Stage ownerStage;
    private final Runnable refreshCallback;
    private final int requestId;

    private ComboBox<Option> cmbEquipment;
    private Label lblInfo;
    private Integer oldEquipmentId;

    public RequestEquipmentWindow(Stage ownerStage, Runnable refreshCallback, int requestId) {
        this.ownerStage = ownerStage;
        this.refreshCallback = refreshCallback;
        this.requestId = requestId;
    }

    public void show() {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        if (ownerStage != null) {
            stage.initOwner(ownerStage);
        }
        stage.setTitle("Оборудование по заявке №" + requestId);

        Label title = new Label("🔌 Оборудование по заявке №" + requestId);
        title.getStyleClass().add("page-title");

        lblInfo = new Label("Загрузка…");
        lblInfo.getStyleClass().add("text-muted");
        lblInfo.setWrapText(true);

        cmbEquipment = new ComboBox<>();
        cmbEquipment.setPrefWidth(400);
        cmbEquipment.setPromptText("Выберите оборудование со склада");

        loadData();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.add(new Label("Оборудование:"), 0, 0);
        grid.add(cmbEquipment, 1, 0);

        Button btnSave = new Button("💾 Закрепить");
        btnSave.getStyleClass().addAll("btn-success", "btn-lg");
        Button btnCancel = new Button("Отмена");
        btnCancel.getStyleClass().addAll("btn-danger", "btn-lg");

        btnSave.setOnAction(e -> {
            if (save()) {
                if (refreshCallback != null) {
                    refreshCallback.run();
                }
                stage.close();
            }
        });
        btnCancel.setOnAction(e -> stage.close());

        HBox buttons = new HBox(10, btnSave, btnCancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox layout = new VBox(14, title, lblInfo, grid, buttons);
        layout.setPadding(new Insets(22));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 600, 280));
        stage.show();
    }

    private void loadData() {
        DatabaseConnection.ensureRequestEquipmentColumn();

        String sql = "SELECT full_name, address, status, equipment_id FROM requests WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, requestId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        lblInfo.setText("Заявка не найдена.");
                        return;
                    }
                    lblInfo.setText("Абонент: " + rs.getString("full_name")
                            + "\nАдрес: " + rs.getString("address")
                            + "\nСтатус заявки: " + rs.getString("status"));
                    int eq = rs.getInt("equipment_id");
                    oldEquipmentId = rs.wasNull() ? null : eq;
                }
            }
            loadEquipment(conn);
        } catch (Exception e) {
            e.printStackTrace();
            lblInfo.setText("Ошибка загрузки: " + e.getMessage());
        }
    }

    private void loadEquipment(Connection conn) throws Exception {
        cmbEquipment.getItems().clear();
        Option none = new Option(null, "— не закреплено —");
        cmbEquipment.getItems().add(none);

        String sql = "SELECT id, device_name, serial_number FROM equipment " +
                "WHERE status = 'на складе' OR id = ? ORDER BY device_name, id";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, oldEquipmentId == null ? -1 : oldEquipmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    cmbEquipment.getItems().add(new Option(
                            rs.getInt("id"),
                            rs.getString("device_name") + "  (SN " + rs.getString("serial_number") + ")"));
                }
            }
        }

        Option selected = none;
        if (oldEquipmentId != null) {
            for (Option option : cmbEquipment.getItems()) {
                if (oldEquipmentId.equals(option.id)) {
                    selected = option;
                    break;
                }
            }
        }
        cmbEquipment.setValue(selected);
    }

    private boolean save() {
        Option option = cmbEquipment.getValue();
        Integer newId = option == null ? null : option.id;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (oldEquipmentId != null && !oldEquipmentId.equals(newId)) {
                    try (PreparedStatement st = conn.prepareStatement(
                            "UPDATE equipment SET status = 'на складе' WHERE id = ?")) {
                        st.setInt(1, oldEquipmentId);
                        st.executeUpdate();
                    }
                }
                if (newId != null) {
                    try (PreparedStatement st = conn.prepareStatement(
                            "UPDATE equipment SET status = 'выдано' WHERE id = ?")) {
                        st.setInt(1, newId);
                        st.executeUpdate();
                    }
                }
                try (PreparedStatement st = conn.prepareStatement(
                        "UPDATE requests SET equipment_id = ? WHERE id = ?")) {
                    if (newId == null) {
                        st.setNull(1, java.sql.Types.INTEGER);
                    } else {
                        st.setInt(1, newId);
                    }
                    st.setInt(2, requestId);
                    st.executeUpdate();
                }
                conn.commit();
            } catch (Exception inner) {
                conn.rollback();
                throw inner;
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка БД", "Не удалось сохранить оборудование: " + e.getMessage());
            return false;
        }

        showAlert("Успех", "Оборудование по заявке №" + requestId + " обновлено.");
        return true;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static final class Option {
        private final Integer id;
        private final String title;

        private Option(Integer id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }
}
