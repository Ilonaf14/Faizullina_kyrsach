package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

/**
 * Договоры: просмотр и закрытие.
 * При закрытии оборудование возвращается на склад (одна транзакция).
 */
public class ContractsManageWindow {

    private final ObservableList<ContractRow> data = FXCollections.observableArrayList();
    private TableView<ContractRow> table;
    private ComboBox<String> cmbFilter;
    private Label info;
    private Stage stage;

    public void show() {
        stage = new Stage();
        stage.setTitle("Договоры");

        Label title = new Label("📄 Договоры на подключение");
        title.getStyleClass().add("page-title");

        cmbFilter = new ComboBox<>();
        cmbFilter.getItems().addAll("Активные", "Закрытые", "Все");
        cmbFilter.setValue("Активные");
        cmbFilter.setOnAction(e -> load());

        table = new TableView<>(data);
        TableStyles.apply(table);

        TableColumn<ContractRow, Integer> colId = new TableColumn<>("№");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(45);

        TableColumn<ContractRow, String> colSub = new TableColumn<>("Абонент");
        colSub.setCellValueFactory(new PropertyValueFactory<>("subscriberName"));
        colSub.setPrefWidth(180);

        TableColumn<ContractRow, String> colTariff = new TableColumn<>("Тариф");
        colTariff.setCellValueFactory(new PropertyValueFactory<>("tariffName"));
        colTariff.setPrefWidth(120);

        TableColumn<ContractRow, String> colEq = new TableColumn<>("Оборудование");
        colEq.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        colEq.setPrefWidth(210);

        TableColumn<ContractRow, LocalDate> colDate = new TableColumn<>("Дата");
        colDate.setCellValueFactory(new PropertyValueFactory<>("contractDate"));
        colDate.setPrefWidth(110);

        TableColumn<ContractRow, String> colIp = new TableColumn<>("IP-адрес");
        colIp.setCellValueFactory(new PropertyValueFactory<>("ipAddress"));
        colIp.setPrefWidth(130);

        TableColumn<ContractRow, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(100);
        colStatus.setCellFactory(c -> new TableCell<ContractRow, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("активно".equals(item)
                        ? "-fx-text-fill: #4caf50; -fx-font-weight: bold;"
                        : "-fx-text-fill: #9e9e9e; -fx-font-weight: bold;");
            }
        });

        table.getColumns().addAll(colId, colSub, colTariff, colEq, colDate, colIp, colStatus);

        Button btnRefresh = new Button("🔄 Обновить");
        Button btnEdit = new Button("✏️ Редактировать");
        Button btnClose = new Button("🔒 Закрыть договор");
        Button btnBack = new Button("◀ Закрыть окно");

        btnRefresh.getStyleClass().add("btn-warning");
        btnEdit.getStyleClass().add("btn-primary");
        btnClose.getStyleClass().add("btn-neutral");
        btnBack.getStyleClass().add("btn-danger");

        btnRefresh.setOnAction(e -> load());
        btnEdit.setOnAction(e -> editSelected());
        btnClose.setOnAction(e -> closeSelected());
        btnBack.setOnAction(e -> stage.close());

        info = new Label();
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title,
                new HBox(10, new Label("Показать:"), cmbFilter),
                table, new HBox(8, btnRefresh, btnEdit, btnClose, btnBack), info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 1000, 520));
        Nav.show(stage);
        load();
    }

    private void load() {
        data.clear();
        String filter = cmbFilter.getValue();
        String where = "Закрытые".equals(filter) ? "WHERE c.status = 'закрыт' "
                : "Все".equals(filter) ? "" : "WHERE c.status = 'активно' ";

        String sql = "SELECT c.id, s.full_name, t.name AS tariff_name, e.device_name, " +
                "c.equipment_id, c.contract_date, c.ip_address, c.status " +
                "FROM contracts c " +
                "JOIN subscribers s ON c.subscriber_id = s.id " +
                "JOIN tariffs t ON c.tariff_id = t.id " +
                "LEFT JOIN equipment e ON c.equipment_id = e.id " + where +
                "ORDER BY c.id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int eqId = rs.getInt("equipment_id");
                Integer equipmentId = rs.wasNull() ? null : eqId;
                String eqName = rs.getString("device_name");
                data.add(new ContractRow(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("tariff_name"),
                        eqName == null ? "—" : eqName,
                        equipmentId,
                        rs.getObject("contract_date", LocalDate.class),
                        rs.getString("ip_address"),
                        rs.getString("status")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        info.setText("Записей: " + data.size()
                + "   |   При закрытии договора оборудование автоматически возвращается на склад.");
    }

    private void closeSelected() {
        ContractRow s = table.getSelectionModel().getSelectedItem();
        if (s == null) {
            showAlert("Внимание", "Выберите договор из списка!");
            return;
        }
        if ("закрыт".equals(s.getStatus())) {
            showAlert("Внимание", "Этот договор уже закрыт!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Закрыть договор №" + s.getId() + " (" + s.getSubscriberName() + ")?");
        confirm.setContentText("Договор станет 'закрыт', оборудование \"" + s.getEquipmentName()
                + "\" вернётся на склад.");
        confirm.showAndWait().ifPresent(r -> {
            if (r != ButtonType.OK) return;

            String sqlContract = "UPDATE contracts SET status = 'закрыт' WHERE id = ?";
            String sqlEquipment = "UPDATE equipment SET status = 'на складе' WHERE id = ?";

            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);   // начало транзакции
                try {
                    try (PreparedStatement st = conn.prepareStatement(sqlContract)) {
                        st.setInt(1, s.getId());
                        st.executeUpdate();
                    }
                    if (s.getEquipmentId() != null) {
                        try (PreparedStatement st = conn.prepareStatement(sqlEquipment)) {
                            st.setInt(1, s.getEquipmentId());
                            st.executeUpdate();
                        }
                    }
                    conn.commit();           // подтверждение
                } catch (Exception inner) {
                    conn.rollback();         // откат при ошибке
                    throw inner;
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Ошибка БД", "Не удалось закрыть договор: " + e.getMessage());
                return;
            }

            showAlert("Успех", "Договор №" + s.getId() + " закрыт. Оборудование возвращено на склад.");
            load();
        });
    }

    private void editSelected() {
        ContractRow s = table.getSelectionModel().getSelectedItem();
        if (s == null) {
            showAlert("Внимание", "Выберите договор из списка!");
            return;
        }
        new ContractEditWindow(stage, this::load, s.getId()).show();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class ContractRow {
        private final int id;
        private final String subscriberName;
        private final String tariffName;
        private final String equipmentName;
        private final Integer equipmentId;
        private final LocalDate contractDate;
        private final String ipAddress;
        private final String status;

        public ContractRow(int id, String subscriberName, String tariffName, String equipmentName,
                           Integer equipmentId, LocalDate contractDate, String ipAddress, String status) {
            this.id = id;
            this.subscriberName = subscriberName;
            this.tariffName = tariffName;
            this.equipmentName = equipmentName;
            this.equipmentId = equipmentId;
            this.contractDate = contractDate;
            this.ipAddress = ipAddress;
            this.status = status;
        }
        public int getId() { return id; }
        public String getSubscriberName() { return subscriberName; }
        public String getTariffName() { return tariffName; }
        public String getEquipmentName() { return equipmentName; }
        public Integer getEquipmentId() { return equipmentId; }
        public LocalDate getContractDate() { return contractDate; }
        public String getIpAddress() { return ipAddress; }
        public String getStatus() { return status; }
    }
}