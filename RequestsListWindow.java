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
import org.example.providersystem.db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RequestsListWindow {

    private TableView<RequestRow> requestsTable;
    private ObservableList<RequestRow> requestsData = FXCollections.observableArrayList();
    private TextField txtSearch;
    private DatePicker dpDateFrom;
    private DatePicker dpDateTo;
    private ComboBox<String> cmbStatus;
    private ComboBox<String> cmbTariff;

    public void show() {
        show(null);
    }

    /** Открывает список с заранее выбранным статусом (например, «новая»). */
    public void show(String statusFilter) {
        Stage stage = new Stage();
        stage.setTitle("Список заявок на подключение");

        Label titleLabel = new Label("📋 Заявки на подключение");
        titleLabel.getStyleClass().add("page-title");

        // ===== ФИЛЬТРЫ =====
        Label filterTitle = new Label("🔎 Фильтры поиска:");
        filterTitle.getStyleClass().add("form-section");

        txtSearch = new TextField();
        txtSearch.setPromptText("🔍 ФИО, телефон, адрес...");
        txtSearch.setPrefWidth(220);

        dpDateFrom = new DatePicker();
        dpDateFrom.setPromptText("Дата с");
        dpDateFrom.setPrefWidth(130);

        dpDateTo = new DatePicker();
        dpDateTo.setPromptText("Дата по");
        dpDateTo.setPrefWidth(130);

        cmbStatus = new ComboBox<>();
        cmbStatus.getItems().addAll("Все статусы", "новая", "оформлена", "закрыта");
        cmbStatus.setValue(statusFilter == null ? "Все статусы" : statusFilter);
        cmbStatus.setPrefWidth(140);

        cmbTariff = new ComboBox<>();
        cmbTariff.getItems().add("Все тарифы");
        loadTariffFilter();
        cmbTariff.setValue("Все тарифы");
        cmbTariff.setPrefWidth(160);

        Button btnApply = new Button("🔍 Найти");
        btnApply.getStyleClass().addAll("btn-primary", "btn-md");
        btnApply.setOnAction(e -> loadRequests());

        Button btnReset = new Button("🔄 Сбросить");
        btnReset.getStyleClass().addAll("btn-warning", "btn-md");
        btnReset.setOnAction(e -> resetFilters());

        txtSearch.textProperty().addListener((o, old, val) -> loadRequests());
        cmbStatus.setOnAction(e -> loadRequests());
        cmbTariff.setOnAction(e -> loadRequests());

        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(8);
        filterGrid.setVgap(8);
        filterGrid.add(new Label("Поиск:"), 0, 0);
        filterGrid.add(txtSearch, 1, 0, 3, 1);
        filterGrid.add(new Label("Дата с:"), 4, 0);
        filterGrid.add(dpDateFrom, 5, 0);
        filterGrid.add(new Label("по:"), 6, 0);
        filterGrid.add(dpDateTo, 7, 0);

        filterGrid.add(new Label("Статус:"), 0, 1);
        filterGrid.add(cmbStatus, 1, 1);
        filterGrid.add(new Label("Тариф:"), 2, 1);
        filterGrid.add(cmbTariff, 3, 1);

        HBox filterButtons = new HBox(8, btnApply, btnReset);
        filterGrid.add(filterButtons, 6, 1, 2, 1);

        HBox filterBox = new HBox(10, filterTitle);
        filterBox.setPadding(new Insets(0, 0, 5, 0));

        // ===== ТАБЛИЦА =====
        requestsTable = new TableView<>();
        TableStyles.apply(requestsTable);
        requestsTable.setItems(requestsData);


        TableColumn<RequestRow, Integer> colId = new TableColumn<>("№");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(40);

        TableColumn<RequestRow, String> colName = new TableColumn<>("ФИО заявителя");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setPrefWidth(170);

        TableColumn<RequestRow, String> colPhone = new TableColumn<>("Телефон");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPhone.setPrefWidth(120);

        TableColumn<RequestRow, String> colAddress = new TableColumn<>("Адрес");
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colAddress.setPrefWidth(200);

        TableColumn<RequestRow, String> colTariff = new TableColumn<>("Тариф");
        colTariff.setCellValueFactory(new PropertyValueFactory<>("tariffName"));
        colTariff.setPrefWidth(100);

        TableColumn<RequestRow, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(90);
        colStatus.setCellFactory(column -> new TableCell<RequestRow, String>() {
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

        TableColumn<RequestRow, LocalDate> colDate = new TableColumn<>("Дата заявки");
        colDate.setCellValueFactory(new PropertyValueFactory<>("requestDate"));
        colDate.setPrefWidth(100);

        requestsTable.getColumns().addAll(colId, colName, colPhone, colAddress, colTariff, colStatus, colDate);

        // ===== КНОПКИ =====
        Button btnRefresh = new Button("🔄 Обновить");
        Button btnEdit = new Button("✏️ Редактировать");
        Button btnProcess = new Button("✅ Оформить договор");
        Button btnClose = new Button("❌ Закрыть заявку");
        Button btnDelete = new Button("🗑 Удалить");
        Button btnBack = new Button("◀ Назад");

        btnRefresh.getStyleClass().addAll("btn-warning", "btn-md");
        btnEdit.getStyleClass().addAll("btn-primary", "btn-md");
        btnProcess.getStyleClass().add("btn-success");
        btnClose.getStyleClass().addAll("btn-neutral", "btn-md");
        btnDelete.getStyleClass().addAll("btn-delete", "btn-md");
        btnBack.getStyleClass().add("btn-danger");

        btnRefresh.setOnAction(e -> { resetFilters(); loadRequests(); });
        btnEdit.setOnAction(e -> editSelectedRequest(stage));
        btnProcess.setOnAction(e -> processSelectedRequest());
        btnClose.setOnAction(e -> closeSelectedRequest());
        btnDelete.setOnAction(e -> deleteSelectedRequest());
        btnBack.setOnAction(e -> stage.close());

        HBox buttons = new HBox(8, btnRefresh, btnEdit, btnProcess, btnClose, btnDelete, btnBack);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        Label infoLabel = new Label();
        infoLabel.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, titleLabel, filterBox, filterGrid, requestsTable, buttons, infoLabel);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        Scene scene = Ui.scene(layout, 1200, 580);
        stage.setScene(scene);
        Nav.show(stage);

        loadRequests();
        infoLabel.setText("Найдено заявок: " + requestsData.size());
    }

    private void loadTariffFilter() {
        String sql = "SELECT DISTINCT name FROM tariffs ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) cmbTariff.getItems().add(rs.getString("name"));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void resetFilters() {
        txtSearch.clear();
        dpDateFrom.setValue(null);
        dpDateTo.setValue(null);
        cmbStatus.setValue("Все статусы");
        cmbTariff.setValue("Все тарифы");
        loadRequests();
    }

    private void loadRequests() {
        requestsData.clear();
        String search = txtSearch == null ? "" : txtSearch.getText().trim().toLowerCase();
        LocalDate dateFrom = dpDateFrom == null ? null : dpDateFrom.getValue();
        LocalDate dateTo = dpDateTo == null ? null : dpDateTo.getValue();
        String status = cmbStatus == null ? "Все статусы" : cmbStatus.getValue();
        String tariff = cmbTariff == null ? "Все тарифы" : cmbTariff.getValue();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT r.id, r.full_name, r.phone, r.address, t.name AS tariff_name, ");
        sql.append("r.status, r.request_date ");
        sql.append("FROM requests r JOIN tariffs t ON r.tariff_id = t.id ");

        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (!search.isEmpty()) {
            conditions.add("(LOWER(r.full_name) LIKE ? OR LOWER(r.phone) LIKE ? OR LOWER(r.address) LIKE ?)");
            String pattern = "%" + search + "%";
            params.add(pattern); params.add(pattern); params.add(pattern);
        }
        if (dateFrom != null) {
            conditions.add("r.request_date >= ?");
            params.add(java.sql.Date.valueOf(dateFrom));
        }
        if (dateTo != null) {
            conditions.add("r.request_date <= ?");
            params.add(java.sql.Date.valueOf(dateTo));
        }
        if (status != null && !"Все статусы".equals(status)) {
            conditions.add("r.status = ?");
            params.add(status);
        }
        if (tariff != null && !"Все тарифы".equals(tariff)) {
            conditions.add("t.name = ?");
            params.add(tariff);
        }

        if (!conditions.isEmpty()) {
            sql.append(" WHERE ");
            sql.append(String.join(" AND ", conditions));
        }
        sql.append(" ORDER BY r.request_date DESC, r.id DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) stmt.setObject(i + 1, params.get(i));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                requestsData.add(new RequestRow(
                        rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"),
                        rs.getString("address"), rs.getString("tariff_name"),
                        rs.getString("status"), rs.getObject("request_date", LocalDate.class)
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void editSelectedRequest(Stage owner) {
        RequestRow selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Внимание", "Выберите заявку из списка!"); return; }
        new EditRequestWindow(owner, this::loadRequests, selected.getId()).show();
    }

    private void deleteSelectedRequest() {
        RequestRow selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Внимание", "Выберите заявку из списка!"); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удалить заявку №" + selected.getId() + " (" + selected.getFullName() + ")?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement("DELETE FROM requests WHERE id = ?")) {
                    stmt.setInt(1, selected.getId());
                    stmt.executeUpdate();
                } catch (Exception e) { e.printStackTrace(); }
                showAlert("Успех", "Заявка №" + selected.getId() + " удалена!");
                loadRequests();
            }
        });
    }

    private void processSelectedRequest() {
        RequestRow selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Внимание", "Выберите заявку из списка!"); return; }
        if (!"новая".equals(selected.getStatus())) {
            showAlert("Внимание", "Оформить договор можно только для заявки со статусом 'новая'!");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Оформить договор для " + selected.getFullName() + "?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                updateStatus(selected.getId(), "оформлена");
                showAlert("Успех", "Заявка №" + selected.getId() + " оформлена!");
                loadRequests();
            }
        });
    }

    private void closeSelectedRequest() {
        RequestRow selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Внимание", "Выберите заявку из списка!"); return; }
        if ("закрыта".equals(selected.getStatus())) {
            showAlert("Внимание", "Эта заявка уже закрыта!");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Закрыть заявку №" + selected.getId() + "?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                updateStatus(selected.getId(), "закрыта");
                showAlert("Успех", "Заявка №" + selected.getId() + " закрыта!");
                loadRequests();
            }
        });
    }

    private void updateStatus(int requestId, String newStatus) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE requests SET status = ? WHERE id = ?")) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, requestId);
            stmt.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class RequestRow {
        private final int id;
        private final String fullName, phone, address, tariffName, status;
        private final LocalDate requestDate;

        public RequestRow(int id, String fullName, String phone, String address,
                          String tariffName, String status, LocalDate requestDate) {
            this.id = id; this.fullName = fullName; this.phone = phone;
            this.address = address; this.tariffName = tariffName;
            this.status = status; this.requestDate = requestDate;
        }
        public int getId() { return id; }
        public String getFullName() { return fullName; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getTariffName() { return tariffName; }
        public String getStatus() { return status; }
        public LocalDate getRequestDate() { return requestDate; }
    }
}