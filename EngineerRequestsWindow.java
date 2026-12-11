package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.dao.ScheduleDAO;
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EngineerRequestsWindow {

    private final ObservableList<JobRow> data = FXCollections.observableArrayList();
    private TableView<JobRow> table;
    private ComboBox<String> cmbFilter;
    private TextField txtSearch;
    private DatePicker dpDateFrom;
    private DatePicker dpDateTo;
    private Label info;

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Заявки на монтаж");

        Label title = new Label("🔧 Мои заявки на монтаж");
        title.getStyleClass().add("page-title");

        // ===== ФИЛЬТРЫ =====
        Label filterTitle = new Label("🔎 Фильтры поиска:");
        filterTitle.getStyleClass().add("form-section");

        txtSearch = new TextField();
        txtSearch.setPromptText("🔍 ФИО, адрес, телефон...");
        txtSearch.setPrefWidth(200);
        txtSearch.textProperty().addListener((o, old, val) -> load());

        dpDateFrom = new DatePicker();
        dpDateFrom.setPromptText("Дата с");
        dpDateFrom.setPrefWidth(120);

        dpDateTo = new DatePicker();
        dpDateTo.setPromptText("Дата по");
        dpDateTo.setPrefWidth(120);

        cmbFilter = new ComboBox<>();
        cmbFilter.getItems().addAll("На монтаж (оформлена)", "Новые", "Закрытые", "Все заявки");
        cmbFilter.setValue("На монтаж (оформлена)");
        cmbFilter.setOnAction(e -> load());

        Button btnApply = new Button("🔍 Найти");
        btnApply.getStyleClass().addAll("btn-primary", "btn-md");
        btnApply.setOnAction(e -> load());

        Button btnReset = new Button("🔄 Сбросить");
        btnReset.getStyleClass().addAll("btn-warning", "btn-md");
        btnReset.setOnAction(e -> resetFilters());

        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(8);
        filterGrid.setVgap(6);
        filterGrid.add(new Label("Поиск:"), 0, 0);
        filterGrid.add(txtSearch, 1, 0);
        filterGrid.add(new Label("Дата выезда с:"), 2, 0);
        filterGrid.add(dpDateFrom, 3, 0);
        filterGrid.add(new Label("по:"), 4, 0);
        filterGrid.add(dpDateTo, 5, 0);
        filterGrid.add(new Label("Статус:"), 6, 0);
        filterGrid.add(cmbFilter, 7, 0);
        filterGrid.add(btnApply, 8, 0);
        filterGrid.add(btnReset, 9, 0);

        HBox filterBox = new HBox(10, filterTitle);
        filterBox.setPadding(new Insets(0, 0, 5, 0));

        // ===== ТАБЛИЦА =====
        table = new TableView<>(data);
        TableStyles.apply(table);


        TableColumn<JobRow, Integer> colId = new TableColumn<>("№");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(45);

        TableColumn<JobRow, LocalDate> colDate = new TableColumn<>("Дата выезда");
        colDate.setCellValueFactory(new PropertyValueFactory<>("visitDate"));
        colDate.setPrefWidth(100);

        TableColumn<JobRow, String> colTime = new TableColumn<>("Время");
        colTime.setCellValueFactory(new PropertyValueFactory<>("time"));
        colTime.setPrefWidth(110);

        TableColumn<JobRow, String> colName = new TableColumn<>("ФИО");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setPrefWidth(150);

        TableColumn<JobRow, String> colPhone = new TableColumn<>("Телефон");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPhone.setPrefWidth(125);

        TableColumn<JobRow, String> colAddress = new TableColumn<>("Адрес");
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colAddress.setPrefWidth(205);

        TableColumn<JobRow, String> colTariff = new TableColumn<>("Тариф");
        colTariff.setCellValueFactory(new PropertyValueFactory<>("tariffName"));
        colTariff.setPrefWidth(100);

        TableColumn<JobRow, String> colEquipment = new TableColumn<>("Оборудование");
        colEquipment.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        colEquipment.setPrefWidth(140);

        TableColumn<JobRow, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(95);
        colStatus.setCellFactory(c -> new TableCell<JobRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                if ("новая".equals(item)) setStyle("-fx-text-fill: #2196f3; -fx-font-weight: bold;");
                else if ("оформлена".equals(item)) setStyle("-fx-text-fill: #4caf50; -fx-font-weight: bold;");
                else if ("закрыта".equals(item)) setStyle("-fx-text-fill: #9e9e9e; -fx-font-weight: bold;");
            }
        });

        table.getColumns().addAll(colId, colDate, colTime, colName, colPhone, colAddress, colTariff, colEquipment, colStatus);

        // ===== КНОПКИ =====
        Button btnRefresh = new Button("🔄 Обновить");
        Button btnDone = new Button("✅ Монтаж выполнен");
        Button btnEquipment = new Button("🔌 Оборудование");
        Button btnSchedule = new Button("🕒 Расписание");
        Button btnBack = new Button("◀ Закрыть");

        btnRefresh.getStyleClass().add("btn-warning");
        btnDone.getStyleClass().add("btn-success");
        btnEquipment.getStyleClass().add("btn-edit");
        btnSchedule.getStyleClass().add("btn-primary");
        btnBack.getStyleClass().add("btn-danger");

        btnRefresh.setOnAction(e -> { resetFilters(); load(); });
        btnDone.setOnAction(e -> finishSelected());
        btnEquipment.setOnAction(e -> assignEquipment(stage));
        btnSchedule.setOnAction(e -> new ScheduleWindow().show());
        btnBack.setOnAction(e -> stage.close());

        info = new Label();
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title, filterBox, filterGrid,
                table, new HBox(8, btnRefresh, btnDone, btnEquipment, btnSchedule, btnBack), info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 1200, 560));
        Nav.show(stage);
        load();
    }

    private void resetFilters() {
        txtSearch.clear();
        dpDateFrom.setValue(null);
        dpDateTo.setValue(null);
        cmbFilter.setValue("На монтаж (оформлена)");
        load();
    }

    private void load() {
        data.clear();
        String filter = cmbFilter.getValue();
        String search = txtSearch.getText().trim().toLowerCase();
        LocalDate dateFrom = dpDateFrom.getValue();
        LocalDate dateTo = dpDateTo.getValue();

        String where;
        if ("Новые".equals(filter)) where = "WHERE r.status = 'новая' ";
        else if ("Закрытые".equals(filter)) where = "WHERE r.status = 'закрыта' ";
        else if ("Все заявки".equals(filter)) where = "";
        else where = "WHERE r.status = 'оформлена' ";

        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (!search.isEmpty()) {
            conditions.add("(LOWER(r.full_name) LIKE ? OR LOWER(r.address) LIKE ? OR LOWER(r.phone) LIKE ?)");
            String pattern = "%" + search + "%";
            params.add(pattern); params.add(pattern); params.add(pattern);
        }
        if (dateFrom != null) {
            conditions.add("r.visit_date >= ?");
            params.add(java.sql.Date.valueOf(dateFrom));
        }
        if (dateTo != null) {
            conditions.add("r.visit_date <= ?");
            params.add(java.sql.Date.valueOf(dateTo));
        }

        if (!conditions.isEmpty()) {
            where = (where.isEmpty() ? "WHERE " : where + " AND ") + String.join(" AND ", conditions) + " ";
        }

        DatabaseConnection.ensureRequestEquipmentColumn();

        String sql = "SELECT r.id, r.full_name, r.phone, r.address, t.name AS tariff_name, " +
                "r.status, r.visit_date, r.visit_hour, e.device_name AS equipment_name " +
                "FROM requests r JOIN tariffs t ON r.tariff_id = t.id " +
                "LEFT JOIN equipment e ON r.equipment_id = e.id " + where +
                "ORDER BY r.visit_date NULLS LAST, r.visit_hour NULLS LAST, r.id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) stmt.setObject(i + 1, params.get(i));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int hour = rs.getInt("visit_hour");
                Integer h = rs.wasNull() ? null : hour;
                data.add(new JobRow(
                        rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"),
                        rs.getString("address"), rs.getString("tariff_name"),
                        rs.getString("status"), rs.getObject("visit_date", LocalDate.class), h,
                        rs.getString("equipment_name")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        info.setText("Найдено заявок: " + data.size() +
                "   |   После «Монтаж выполнен» заявка закрывается и окно освобождается.");
    }

    private void finishSelected() {
        JobRow s = table.getSelectionModel().getSelectedItem();
        if (s == null) { showAlert("Внимание", "Выберите заявку из списка!"); return; }
        if (!"оформлена".equals(s.getStatus())) {
            showAlert("Внимание", "Закрыть монтаж можно только для заявки со статусом 'оформлена'!");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Монтаж выполнен по заявке №" + s.getId() + "?");
        confirm.setContentText(s.getFullName() + "\n" + s.getAddress() + "\nЗаявка будет закрыта, окно выезда освободится.");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement("UPDATE requests SET status = 'закрыта' WHERE id = ?")) {
                    stmt.setInt(1, s.getId());
                    stmt.executeUpdate();
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Ошибка БД", "Не удалось закрыть заявку: " + e.getMessage());
                    return;
                }
                showAlert("Успех", "Заявка №" + s.getId() + " закрыта. Подключение выполнено!");
                load();
            }
        });
    }

    /** Закрепить оборудование за выбранной заявкой. */
    private void assignEquipment(Stage stage) {
        JobRow s = table.getSelectionModel().getSelectedItem();
        if (s == null) {
            showAlert("Внимание", "Выберите заявку из списка!");
            return;
        }
        new RequestEquipmentWindow(stage, this::load, s.getId()).show();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class JobRow {
        private final int id;
        private final String fullName, phone, address, tariffName, status, equipmentName;
        private final LocalDate visitDate;
        private final Integer visitHour;

        public JobRow(int id, String fullName, String phone, String address, String tariffName,
                      String status, LocalDate visitDate, Integer visitHour, String equipmentName) {
            this.id = id; this.fullName = fullName; this.phone = phone;
            this.address = address; this.tariffName = tariffName;
            this.status = status; this.visitDate = visitDate; this.visitHour = visitHour;
            this.equipmentName = equipmentName;
        }
        public int getId() { return id; }
        public String getFullName() { return fullName; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getTariffName() { return tariffName; }
        public String getStatus() { return status; }
        public String getEquipmentName() { return equipmentName == null ? "—" : equipmentName; }
        public LocalDate getVisitDate() { return visitDate; }
        public String getTime() {
            return visitHour == null ? "—" : ScheduleDAO.label(visitHour);
        }
    }
}