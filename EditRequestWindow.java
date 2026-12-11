package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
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
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Окно редактирования существующей заявки.
 * Телефон можно исправить в любом месте номера.
 */
public class EditRequestWindow {

    private final Stage ownerStage;
    private final Runnable refreshCallback;
    private final int requestId;

    private TextField txtName;
    private TextField txtPhone;
    private TextField txtAddress;
    private ComboBox<String> cmbTariff;
    private ComboBox<String> cmbStatus;
    private TextArea txtComment;

    private final Map<String, Integer> tariffIds = new LinkedHashMap<>();

    public EditRequestWindow(Stage ownerStage, Runnable refreshCallback, int requestId) {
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
        stage.setTitle("Редактирование заявки №" + requestId);

        txtName = new TextField();
        txtName.setPrefWidth(320);

        txtPhone = PhoneMask.create();
        txtPhone.setPrefWidth(320);

        txtAddress = new TextField();
        txtAddress.setPrefWidth(320);

        cmbTariff = new ComboBox<>();
        cmbTariff.setPrefWidth(320);
        loadTariffs();

        cmbStatus = new ComboBox<>();
        cmbStatus.getItems().addAll("новая", "оформлена", "закрыта");
        cmbStatus.setPrefWidth(320);

        txtComment = new TextArea();
        txtComment.setPrefRowCount(3);
        txtComment.setPrefWidth(320);
        txtComment.setWrapText(true);

        loadRequest();

        Button btnSave = new Button("💾 Сохранить изменения");
        btnSave.getStyleClass().addAll("btn-success", "btn-lg");
        Button btnCancel = new Button("Отмена");
        btnCancel.getStyleClass().addAll("btn-danger", "btn-lg");

        btnSave.setOnAction(e -> {
            if (validate() && save()) {
                stage.close();
            }
        });
        btnCancel.setOnAction(e -> stage.close());

        HBox buttons = new HBox(10, btnSave, btnCancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.add(new Label("ФИО заявителя:"), 0, 0);
        grid.add(txtName, 1, 0);
        grid.add(new Label("Телефон:"), 0, 1);
        grid.add(txtPhone, 1, 1);
        grid.add(new Label("Адрес:"), 0, 2);
        grid.add(txtAddress, 1, 2);
        grid.add(new Label("Тариф:"), 0, 3);
        grid.add(cmbTariff, 1, 3);
        grid.add(new Label("Статус:"), 0, 4);
        grid.add(cmbStatus, 1, 4);
        grid.add(new Label("Комментарий:"), 0, 5);
        grid.add(txtComment, 1, 5);

        Label hint = new Label("Телефон можно исправить: кликни в нужное место и вводи цифры — маска +7 сохранится.");
        hint.getStyleClass().add("text-hint");
        hint.setWrapText(true);

        VBox layout = new VBox(16, grid, hint, buttons);
        layout.setPadding(new Insets(22));
        layout.getStyleClass().add("app-bg");

        Scene scene = Ui.scene(layout, 560, 500);
        stage.setScene(scene);
        stage.showAndWait();
    }

    private void loadTariffs() {
        String sql = "SELECT id, name FROM tariffs ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String name = rs.getString("name");
                tariffIds.put(name, rs.getInt("id"));
                cmbTariff.getItems().add(name);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRequest() {
        String sql = "SELECT full_name, phone, address, tariff_id, status, comment FROM requests WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, requestId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                txtName.setText(rs.getString("full_name"));
                PhoneMask.setDigits(txtPhone, rs.getString("phone"));
                txtAddress.setText(rs.getString("address"));
                int tid = rs.getInt("tariff_id");
                for (Map.Entry<String, Integer> entry : tariffIds.entrySet()) {
                    if (entry.getValue() == tid) {
                        cmbTariff.setValue(entry.getKey());
                        break;
                    }
                }
                cmbStatus.setValue(rs.getString("status"));
                txtComment.setText(rs.getString("comment"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean validate() {
        if (txtName.getText().trim().isEmpty()) {
            showAlert("Внимание", "Введите ФИО заявителя!");
            return false;
        }
        if (!PhoneMask.isComplete(txtPhone)) {
            showAlert("Внимание", "Введите номер полностью: +7 (XXX) XXX-XX-XX");
            return false;
        }
        if (txtAddress.getText().trim().isEmpty()) {
            showAlert("Внимание", "Введите адрес подключения!");
            return false;
        }
        if (cmbTariff.getValue() == null) {
            showAlert("Внимание", "Выберите тарифный план!");
            return false;
        }
        if (cmbStatus.getValue() == null) {
            showAlert("Внимание", "Выберите статус заявки!");
            return false;
        }
        return true;
    }

    private boolean save() {
        String sql = "UPDATE requests SET full_name = ?, phone = ?, address = ?, tariff_id = ?, status = ?, comment = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, txtName.getText().trim());
            stmt.setString(2, PhoneMask.compact(txtPhone));
            stmt.setString(3, txtAddress.getText().trim());
            stmt.setInt(4, tariffIds.get(cmbTariff.getValue()));
            stmt.setString(5, cmbStatus.getValue());
            stmt.setString(6, txtComment.getText().trim());
            stmt.setInt(7, requestId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка БД", "Не удалось сохранить изменения: " + e.getMessage());
            return false;
        }

        showAlert("Успех", "Заявка №" + requestId + " обновлена!");
        if (refreshCallback != null) {
            refreshCallback.run();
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
}