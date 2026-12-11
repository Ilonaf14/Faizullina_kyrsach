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

public class DirectorTariffsWindow {

    private final ObservableList<TariffRow> data = FXCollections.observableArrayList();
    private TableView<TariffRow> table;
    private Label info;

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Управление тарифами");

        Label title = new Label("💰 Управление тарифными планами");
        title.getStyleClass().add("page-title");

        table = new TableView<>(data);
        TableStyles.apply(table);


        TableColumn<TariffRow, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(40);

        TableColumn<TariffRow, String> colName = new TableColumn<>("Название");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setPrefWidth(150);

        TableColumn<TariffRow, String> colSpeedIn = new TableColumn<>("Скорость входа (Мбит/с)");
        colSpeedIn.setCellValueFactory(new PropertyValueFactory<>("speedIn"));
        colSpeedIn.setPrefWidth(150);

        TableColumn<TariffRow, String> colSpeedOut = new TableColumn<>("Скорость выхода (Мбит/с)");
        colSpeedOut.setCellValueFactory(new PropertyValueFactory<>("speedOut"));
        colSpeedOut.setPrefWidth(150);

        TableColumn<TariffRow, String> colFee = new TableColumn<>("Абон. плата (руб)");
        colFee.setCellValueFactory(new PropertyValueFactory<>("fee"));
        colFee.setPrefWidth(130);

        table.getColumns().addAll(colId, colName, colSpeedIn, colSpeedOut, colFee);

        Button btnRefresh = new Button("🔄 Обновить");
        Button btnAdd = new Button("➕ Добавить тариф");
        Button btnEdit = new Button("✏️ Редактировать");
        Button btnDelete = new Button("🗑 Удалить");
        Button btnBack = new Button("◀ Закрыть");

        btnRefresh.getStyleClass().add("btn-warning");
        btnAdd.getStyleClass().add("btn-success");
        btnEdit.getStyleClass().add("btn-primary");
        btnDelete.getStyleClass().add("btn-delete");
        btnBack.getStyleClass().add("btn-danger");

        btnRefresh.setOnAction(e -> load());
        btnAdd.setOnAction(e -> showAddEditDialog(null));
        btnEdit.setOnAction(e -> {
            TariffRow s = table.getSelectionModel().getSelectedItem();
            if (s == null) { showAlert("Внимание", "Выберите тариф!"); return; }
            showAddEditDialog(s);
        });
        btnDelete.setOnAction(e -> deleteTariff());
        btnBack.setOnAction(e -> stage.close());

        info = new Label();
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title, table,
                new HBox(8, btnRefresh, btnAdd, btnEdit, btnDelete, btnBack),
                info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 750, 450));
        Nav.show(stage);
        load();
    }

    private void load() {
        data.clear();
        String sql = "SELECT id, name, speed_in, speed_out, monthly_fee FROM tariffs ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                data.add(new TariffRow(
                        rs.getInt("id"), rs.getString("name"),
                        rs.getString("speed_in"), rs.getString("speed_out"),
                        rs.getBigDecimal("monthly_fee").toPlainString()
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        info.setText("Всего тарифов: " + data.size());
    }

    private void showAddEditDialog(TariffRow existing) {
        Stage dialog = new Stage();
        dialog.setTitle(existing == null ? "Добавление тарифа" : "Редактирование тарифа");

        TextField txtName = new TextField();
        txtName.setPromptText("Название тарифа");
        txtName.setPrefWidth(300);

        TextField txtSpeedIn = new TextField();
        txtSpeedIn.setPromptText("Только число, например: 200");
        txtSpeedIn.setPrefWidth(300);

        TextField txtSpeedOut = new TextField();
        txtSpeedOut.setPromptText("Только число, например: 150");
        txtSpeedOut.setPrefWidth(300);

        TextField txtFee = new TextField();
        txtFee.setPromptText("Абонентская плата (руб)");
        txtFee.setPrefWidth(300);

        if (existing != null) {
            txtName.setText(existing.getName());
            txtSpeedIn.setText(extractNumber(existing.getSpeedIn()));
            txtSpeedOut.setText(extractNumber(existing.getSpeedOut()));
            txtFee.setText(existing.getFee());
        }

        Button btnSave = new Button("💾 Сохранить");
        btnSave.getStyleClass().add("btn-success");
        btnSave.setOnAction(e -> {
            String name = txtName.getText().trim();
            String speedInStr = txtSpeedIn.getText().trim();
            String speedOutStr = txtSpeedOut.getText().trim();
            String feeStr = txtFee.getText().trim();

            if (name.isEmpty()) { showAlert("Ошибка", "Введите название тарифа!"); return; }

            int speedIn, speedOut;
            try { speedIn = Integer.parseInt(speedInStr); }
            catch (NumberFormatException ex) { showAlert("Ошибка", "Скорость входа должна быть целым числом (Мбит/с)!"); return; }

            try { speedOut = Integer.parseInt(speedOutStr); }
            catch (NumberFormatException ex) { showAlert("Ошибка", "Скорость выхода должна быть целым числом (Мбит/с)!"); return; }

            if (speedIn <= 0 || speedIn > 2000) { showAlert("Ошибка", "Скорость входа должна быть от 1 до 2000 Мбит/с!"); return; }
            if (speedOut <= 0 || speedOut > 2000) { showAlert("Ошибка", "Скорость выхода должна быть от 1 до 2000 Мбит/с!"); return; }
            if (speedOut > speedIn) { showAlert("Ошибка", "Скорость выхода не может быть больше скорости входа!"); return; }

            double fee;
            try { fee = Double.parseDouble(feeStr.replace(",", ".")); }
            catch (NumberFormatException ex) { showAlert("Ошибка", "Неверный формат цены!"); return; }
            if (fee < 0) { showAlert("Ошибка", "Цена не может быть отрицательной!"); return; }

            String speedInFormatted = speedIn + " Мбит/с";
            String speedOutFormatted = speedOut + " Мбит/с";

            try (Connection conn = DatabaseConnection.getConnection()) {
                if (existing == null) {
                    String sql = "INSERT INTO tariffs (name, speed_in, speed_out, monthly_fee) VALUES (?, ?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, name); stmt.setString(2, speedInFormatted);
                    stmt.setString(3, speedOutFormatted); stmt.setDouble(4, fee);
                    stmt.executeUpdate();
                } else {
                    String sql = "UPDATE tariffs SET name=?, speed_in=?, speed_out=?, monthly_fee=? WHERE id=?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, name); stmt.setString(2, speedInFormatted);
                    stmt.setString(3, speedOutFormatted); stmt.setDouble(4, fee);
                    stmt.setInt(5, existing.getId());
                    stmt.executeUpdate();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Ошибка БД", ex.getMessage());
                return;
            }

            showAlert("Успех", existing == null ? "Тариф добавлен!" : "Тариф обновлён!");
            dialog.close();
            load();
        });

        Button btnCancel = new Button("Отмена");
        btnCancel.getStyleClass().add("btn-danger");
        btnCancel.setOnAction(e -> dialog.close());

        Label hint = new Label("⚠️ Скорость указывается только в Мбит/с. Выход ≤ Вход. Максимум 2000 Мбит/с.");
        hint.getStyleClass().add("text-warning-sm");
        hint.setWrapText(true);

        VBox form = new VBox(10,
                new Label("Название:"), txtName,
                new Label("Скорость входа (Мбит/с):"), txtSpeedIn,
                new Label("Скорость выхода (Мбит/с):"), txtSpeedOut,
                new Label("Абонентская плата (руб):"), txtFee,
                hint,
                new HBox(10, btnSave, btnCancel)
        );
        form.setPadding(new Insets(20));
        form.getStyleClass().add("app-bg");

        dialog.setScene(Ui.scene(form, 400, 420));
        dialog.show();
    }

    private String extractNumber(String speed) {
        if (speed == null) return "";
        return speed.replaceAll("[^0-9]", "");
    }

    private void deleteTariff() {
        TariffRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Внимание", "Выберите тариф!"); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить тариф '" + selected.getName() + "'?");
        confirm.setContentText("Если на тариф есть ссылки в договорах или заявках — удаление будет запрещено.");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                String sql = "DELETE FROM tariffs WHERE id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, selected.getId());
                    stmt.executeUpdate();
                } catch (Exception e) {
                    e.printStackTrace();
                    if (e.getMessage().contains("foreign key") || e.getMessage().contains("restrict")) {
                        showAlert("Ошибка", "Нельзя удалить тариф: на него есть ссылки в договорах или заявках!");
                    } else {
                        showAlert("Ошибка БД", e.getMessage());
                    }
                    return;
                }
                showAlert("Успех", "Тариф удалён!");
                load();
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class TariffRow {
        private final int id;
        private final String name, speedIn, speedOut, fee;

        public TariffRow(int id, String name, String speedIn, String speedOut, String fee) {
            this.id = id; this.name = name; this.speedIn = speedIn;
            this.speedOut = speedOut; this.fee = fee;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        public String getSpeedIn() { return speedIn; }
        public String getSpeedOut() { return speedOut; }
        public String getFee() { return fee; }
    }
}