package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.regex.Pattern;

/** Редактирование договора: оборудование и IP-адрес. */
public class ContractEditWindow {

    private static final Pattern IP_PATTERN = Pattern.compile("^(\\d{1,3}\\.){3}\\d{1,3}$");

    private final Stage ownerStage;
    private final Runnable refreshCallback;
    private final int contractId;

    private ComboBox<EquipmentOption> cmbEquipment;
    private TextField txtIp;
    private Label lblInfo;
    private Integer oldEquipmentId;

    public ContractEditWindow(Stage ownerStage, Runnable refreshCallback, int contractId) {
        this.ownerStage = ownerStage;
        this.refreshCallback = refreshCallback;
        this.contractId = contractId;
    }

    public void show() {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        if (ownerStage != null) {
            stage.initOwner(ownerStage);
        }
        stage.setTitle("Редактирование договора №" + contractId);

        Label title = new Label("✏️ Редактирование договора №" + contractId);
        title.getStyleClass().add("page-title");

        lblInfo = new Label("Загрузка…");
        lblInfo.getStyleClass().add("text-muted");
        lblInfo.setWrapText(true);

        cmbEquipment = new ComboBox<>();
        cmbEquipment.setPrefWidth(380);
        cmbEquipment.setPromptText("Выберите оборудование");

        txtIp = new TextField();
        txtIp.setPromptText("например, 192.168.1.25");
        txtIp.setPrefWidth(380);

        loadData();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.add(new Label("Оборудование:"), 0, 0);
        grid.add(cmbEquipment, 1, 0);
        grid.add(new Label("IP-адрес:"), 0, 1);
        grid.add(txtIp, 1, 1);

        Button btnSave = new Button("💾 Сохранить");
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

        stage.setScene(Ui.scene(layout, 580, 340));
        stage.show();
    }

    private void loadData() {
        String contractSql = "SELECT s.full_name, t.name AS tariff_name, c.contract_date, " +
                "c.ip_address, c.equipment_id, c.status " +
                "FROM contracts c " +
                "JOIN subscribers s ON c.subscriber_id = s.id " +
                "JOIN tariffs t ON c.tariff_id = t.id " +
                "WHERE c.id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(contractSql)) {
                stmt.setInt(1, contractId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        lblInfo.setText("Договор не найден.");
                        return;
                    }
                    lblInfo.setText("Абонент: " + rs.getString("full_name")
                            + "\nТариф: " + rs.getString("tariff_name")
                            + "   ·   договор от " + rs.getObject("contract_date")
                            + "   ·   статус: " + rs.getString("status"));
                    txtIp.setText(rs.getString("ip_address") == null ? "" : rs.getString("ip_address"));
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
        EquipmentOption none = new EquipmentOption(null, "— не выдано —");
        cmbEquipment.getItems().add(none);

        String sql = "SELECT id, device_name, serial_number, status FROM equipment " +
                "WHERE status = 'на складе' OR id = ? ORDER BY device_name, id";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, oldEquipmentId == null ? -1 : oldEquipmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    cmbEquipment.getItems().add(new EquipmentOption(
                            rs.getInt("id"),
                            rs.getString("device_name") + "  (SN " + rs.getString("serial_number") + ")"));
                }
            }
        }

        EquipmentOption selected = none;
        if (oldEquipmentId != null) {
            for (EquipmentOption option : cmbEquipment.getItems()) {
                if (oldEquipmentId.equals(option.id)) {
                    selected = option;
                    break;
                }
            }
        }
        cmbEquipment.setValue(selected);
    }

    private boolean save() {
        String ip = txtIp.getText().trim();
        if (!ip.isEmpty() && (!IP_PATTERN.matcher(ip).matches() || !validOctets(ip))) {
            showAlert("Ошибка", "IP-адрес должен быть в формате 192.168.1.25 (каждое число от 0 до 255).");
            return false;
        }

        EquipmentOption option = cmbEquipment.getValue();
        Integer newId = option == null ? null : option.id;

        String updateOld = "UPDATE equipment SET status = 'на складе' WHERE id = ?";
        String updateNew = "UPDATE equipment SET status = 'выдано' WHERE id = ?";
        String updateContract = "UPDATE contracts SET equipment_id = ?, ip_address = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (oldEquipmentId != null && !oldEquipmentId.equals(newId)) {
                    try (PreparedStatement st = conn.prepareStatement(updateOld)) {
                        st.setInt(1, oldEquipmentId);
                        st.executeUpdate();
                    }
                }
                if (newId != null) {
                    try (PreparedStatement st = conn.prepareStatement(updateNew)) {
                        st.setInt(1, newId);
                        st.executeUpdate();
                    }
                }
                try (PreparedStatement st = conn.prepareStatement(updateContract)) {
                    if (newId == null) {
                        st.setNull(1, java.sql.Types.INTEGER);
                    } else {
                        st.setInt(1, newId);
                    }
                    st.setString(2, ip.isEmpty() ? null : ip);
                    st.setInt(3, contractId);
                    st.executeUpdate();
                }
                conn.commit();
            } catch (Exception inner) {
                conn.rollback();
                throw inner;
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка БД", "Не удалось сохранить договор: " + e.getMessage());
            return false;
        }

        showAlert("Успех", "Договор №" + contractId + " обновлён.");
        return true;
    }

    private boolean validOctets(String ip) {
        for (String part : ip.split("\\.")) {
            if (Integer.parseInt(part) > 255) {
                return false;
            }
        }
        return true;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static final class EquipmentOption {
        private final Integer id;
        private final String title;

        private EquipmentOption(Integer id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }
}
