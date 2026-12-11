package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;
import org.example.providersystem.util.PasswordGenerator;
import org.example.providersystem.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.function.Consumer;

/** Окно управления пользователями. */
public class DirectorUsersWindow {

    private final ObservableList<UserRow> data = FXCollections.observableArrayList();
    private TableView<UserRow> table;
    private Label info;
    private Stage stage;

    public void show() {
        DatabaseConnection.ensureUsersPasswordStorage();

        stage = new Stage();
        stage.setTitle("Управление пользователями");

        Label title = new Label("👥 Управление пользователями системы");
        title.getStyleClass().add("page-title");

        table = new TableView<>(data);
        TableStyles.apply(table);

        TableColumn<UserRow, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(40);

        TableColumn<UserRow, String> colLogin = new TableColumn<>("Логин");
        colLogin.setCellValueFactory(new PropertyValueFactory<>("login"));
        colLogin.setPrefWidth(120);

        TableColumn<UserRow, String> colFullName = new TableColumn<>("ФИО");
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colFullName.setPrefWidth(220);

        TableColumn<UserRow, String> colRole = new TableColumn<>("Роль");
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colRole.setPrefWidth(120);
        colRole.setCellFactory(c -> new TableCell<UserRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                if ("директор".equals(item)) setStyle("-fx-text-fill: #9c27b0; -fx-font-weight: bold;");
                else if ("менеджер".equals(item)) setStyle("-fx-text-fill: #2196f3; -fx-font-weight: bold;");
                else if ("инженер".equals(item)) setStyle("-fx-text-fill: #4caf50; -fx-font-weight: bold;");
                else if ("кладовщик".equals(item)) setStyle("-fx-text-fill: #ff9800; -fx-font-weight: bold;");
            }
        });

        table.getColumns().addAll(colId, colLogin, colFullName, colRole);

        Button btnRefresh = new Button("🔄 Обновить");
        Button btnAdd = new Button("➕ Создать пользователя");
        Button btnEditRole = new Button("✏️ Изменить роль");
        Button btnGenPassword = new Button("🔑 Сгенерировать пароль");
        Button btnResetPassword = new Button("🔐 Сбросить пароль");
        Button btnDelete = new Button("🗑 Удалить");
        Button btnBack = new Button("◀ Закрыть");

        btnRefresh.getStyleClass().add("btn-warning");
        btnAdd.getStyleClass().add("btn-success");
        btnEditRole.getStyleClass().add("btn-edit");
        btnGenPassword.getStyleClass().add("btn-primary");
        btnResetPassword.getStyleClass().add("btn-neutral");
        btnDelete.getStyleClass().add("btn-delete");
        btnBack.getStyleClass().add("btn-danger");

        btnRefresh.setOnAction(e -> load());
        btnAdd.setOnAction(e -> showAddUserDialog());
        btnEditRole.setOnAction(e -> editUserRole());
        btnGenPassword.setOnAction(e -> showGeneratePasswordDialog());
        btnResetPassword.setOnAction(e -> resetPassword());
        btnDelete.setOnAction(e -> deleteUser());
        btnBack.setOnAction(e -> stage.close());

        info = new Label();
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title, table,
                new HBox(8, btnRefresh, btnAdd, btnEditRole, btnGenPassword, btnResetPassword, btnDelete, btnBack),
                info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");
        VBox.setVgrow(table, Priority.ALWAYS);

        stage.setScene(Ui.scene(layout, 1180, 520));
        Nav.show(stage);
        load();
    }

    private void load() {
        data.clear();
        String sql = "SELECT id, login, full_name, role FROM users ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                data.add(new UserRow(
                        rs.getInt("id"), rs.getString("login"),
                        rs.getString("full_name"), rs.getString("role")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        info.setText("Всего пользователей: " + data.size());
    }

    // ------------------------------------------------------------------ диалоги
    /** Модальное окно в общем стиле. */
    private void modal(String title, String subtitle, Node body, String okText, String okStyle,
                       Consumer<Stage> onOk, double width, double height) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(stage);
        dialog.setTitle(title);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("text-muted");
        subtitleLabel.setWrapText(true);

        Button btnOk = new Button(okText);
        btnOk.getStyleClass().addAll(okStyle, "btn-md");
        Button btnCancel = new Button("Отмена");
        btnCancel.getStyleClass().addAll("btn-danger", "btn-md");

        btnOk.setOnAction(e -> onOk.accept(dialog));
        btnCancel.setOnAction(e -> dialog.close());

        HBox buttons = new HBox(10, btnOk, btnCancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox layout = new VBox(12, titleLabel, subtitleLabel, body, buttons);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        dialog.setScene(Ui.scene(layout, width, height));
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    /** Окно с сообщением. */
    private void showInfo(String title, String message) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(stage);
        dialog.setTitle(title);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");
        Label text = new Label(message);
        text.getStyleClass().add("text-14");
        text.setWrapText(true);

        Button btnOk = new Button("ОК");
        btnOk.getStyleClass().addAll("btn-primary", "btn-md");
        btnOk.setOnAction(e -> dialog.close());
        HBox buttons = new HBox(btnOk);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox layout = new VBox(14, titleLabel, text, buttons);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        dialog.setScene(Ui.scene(layout, 480, 205));
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    private void showAddUserDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(stage);
        dialog.setTitle("Создание нового пользователя");

        Label title = new Label("Создание нового пользователя");
        title.getStyleClass().add("page-title");

        TextField txtLogin = new TextField();
        txtLogin.setPromptText("Логин (латиница, цифры, _)");
        txtLogin.setPrefWidth(300);

        TextField txtFullName = new TextField();
        txtFullName.setPromptText("ФИО сотрудника");
        txtFullName.setPrefWidth(300);

        ComboBox<String> cmbRole = new ComboBox<>();
        cmbRole.getItems().addAll("менеджер", "кладовщик", "инженер");
        cmbRole.setPromptText("Выберите роль");
        cmbRole.setPrefWidth(300);

        TextField txtPassword = new TextField();
        txtPassword.setPromptText("Пароль");
        txtPassword.setPrefWidth(225);

        Button btnGen = new Button("Сгенерировать");
        btnGen.getStyleClass().add("btn-primary");
        btnGen.setOnAction(e -> txtPassword.setText(PasswordGenerator.generate()));

        Button btnSave = new Button("Создать");
        btnSave.getStyleClass().addAll("btn-success", "btn-md");
        btnSave.setOnAction(e -> {
            String login = txtLogin.getText().trim();
            String fullName = txtFullName.getText().trim();
            String role = cmbRole.getValue();
            String password = txtPassword.getText();

            if (login.isEmpty() || fullName.isEmpty() || role == null || password.isEmpty()) {
                showInfo("Внимание", "Заполните все поля!");
                return;
            }
            if (!login.matches("^[a-zA-Z0-9_]+$")) {
                showInfo("Внимание", "Логин: только латиница, цифры и _");
                return;
            }

            String sql = "INSERT INTO users (login, password, role, full_name) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, login);
                stmt.setString(2, PasswordUtil.hash(password));
                stmt.setString(3, role);
                stmt.setString(4, fullName);
                stmt.executeUpdate();
            } catch (Exception ex) {
                ex.printStackTrace();
                if (ex.getMessage() != null && ex.getMessage().contains("duplicate")) {
                    showInfo("Ошибка", "Логин '" + login + "' уже существует!");
                } else {
                    showInfo("Ошибка БД", ex.getMessage());
                }
                return;
            }
            dialog.close();
            showInfo("Пользователь создан",
                    "Логин: " + login + "\nПароль (показан один раз): " + password
                            + "\nРоль: " + role
                            + "\n\nВ базе пароль хранится в зашифрованном виде (PBKDF2).");
            load();
        });

        Button btnCancel = new Button("Отмена");
        btnCancel.getStyleClass().addAll("btn-danger", "btn-md");
        btnCancel.setOnAction(e -> dialog.close());

        HBox buttons = new HBox(10, btnSave, btnCancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox form = new VBox(8,
                title,
                new Label("Логин:"), txtLogin,
                new Label("ФИО:"), txtFullName,
                new Label("Роль:"), cmbRole,
                new Label("Пароль:"), new HBox(10, txtPassword, btnGen),
                buttons
        );
        form.setPadding(new Insets(20));
        form.getStyleClass().add("app-bg");

        dialog.setScene(Ui.scene(form, 480, 470));
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    private void editUserRole() {
        UserRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Внимание", "Выберите пользователя из списка!");
            return;
        }
        if ("директор".equals(selected.getRole())) {
            showInfo("Внимание", "Нельзя изменить роль директора!");
            return;
        }

        ComboBox<String> cmbRole = new ComboBox<>();
        cmbRole.getItems().addAll("менеджер", "кладовщик", "инженер");
        cmbRole.setValue(selected.getRole());
        cmbRole.setPrefWidth(300);

        modal("Изменение роли",
                "Пользователь: " + selected.getFullName() + "\nТекущая роль: " + selected.getRole(),
                cmbRole, "Сохранить", "btn-success", dialog -> {
                    String newRole = cmbRole.getValue();
                    if (newRole == null) {
                        showInfo("Внимание", "Выберите роль!");
                        return;
                    }
                    if (updateRole(selected.getId(), newRole)) {
                        dialog.close();
                        showInfo("Роль изменена", "Пользователь: " + selected.getFullName()
                                + "\nНовая роль: " + newRole);
                        load();
                    }
                }, 480, 265);
    }

    private boolean updateRole(int userId, String role) {
        String sql = "UPDATE users SET role = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, role);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Ошибка БД", e.getMessage());
            return false;
        }
    }

    private void showGeneratePasswordDialog() {
        UserRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Внимание", "Выберите пользователя из списка!");
            return;
        }

        String newPass = PasswordGenerator.generate();
        Label passwordLabel = new Label(newPass);
        passwordLabel.getStyleClass().add("text-info-lg");

        Label note = new Label("Пароль показывается один раз. В базе сохранится только его хеш (PBKDF2).");
        note.getStyleClass().add("text-muted");
        note.setWrapText(true);

        VBox body = new VBox(6, new Label("Новый пароль:"), passwordLabel, note);

        modal("Генерация пароля",
                "Пользователь: " + selected.getFullName() + " (" + selected.getLogin() + ")",
                body, "Сохранить", "btn-success", dialog -> {
                    if (updatePassword(selected.getId(), newPass)) {
                        dialog.close();
                        showInfo("Пароль изменён",
                                "Логин: " + selected.getLogin()
                                        + "\nНовый пароль (показан один раз): " + newPass
                                        + "\n\nВ базе сохранён только хеш, посмотреть пароль позже нельзя.");
                    }
                }, 520, 290);
    }

    private void resetPassword() {
        UserRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Внимание", "Выберите пользователя из списка!");
            return;
        }

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Новый пароль");
        txtPassword.setPrefWidth(320);

        VBox body = new VBox(6, new Label("Новый пароль:"), txtPassword);

        modal("Сброс пароля",
                "Пользователь: " + selected.getFullName() + " (" + selected.getLogin() + ")",
                body, "Сохранить", "btn-success", dialog -> {
                    String newPass = txtPassword.getText();
                    if (newPass == null || newPass.trim().isEmpty()) {
                        showInfo("Внимание", "Пароль не может быть пустым!");
                        return;
                    }
                    if (updatePassword(selected.getId(), newPass)) {
                        dialog.close();
                        showInfo("Пароль изменён",
                                "Логин: " + selected.getLogin()
                                        + "\n\nВ базе сохранён только хеш пароля (PBKDF2).");
                    }
                }, 480, 265);
    }

    private boolean updatePassword(int userId, String password) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, PasswordUtil.hash(password));
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Ошибка БД", e.getMessage());
            return false;
        }
    }

    private void deleteUser() {
        UserRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Внимание", "Выберите пользователя из списка!");
            return;
        }
        if ("директор".equals(selected.getRole())) {
            showInfo("Внимание", "Нельзя удалить директора!");
            return;
        }

        Label text = new Label("Логин: " + selected.getLogin() + "\nРоль: " + selected.getRole());
        text.getStyleClass().add("text-14");

        modal("Удаление пользователя",
                "Удалить пользователя " + selected.getFullName() + "?",
                text, "Удалить", "btn-delete", dialog -> {
                    String sql = "DELETE FROM users WHERE id = ?";
                    try (Connection conn = DatabaseConnection.getConnection();
                         PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setInt(1, selected.getId());
                        stmt.executeUpdate();
                    } catch (Exception e) {
                        e.printStackTrace();
                        showInfo("Ошибка БД", e.getMessage());
                        return;
                    }
                    dialog.close();
                    showInfo("Пользователь удалён", "Учётная запись " + selected.getLogin() + " удалена.");
                    load();
                }, 480, 245);
    }

    public static class UserRow {
        private final int id;
        private final String login, fullName, role;

        public UserRow(int id, String login, String fullName, String role) {
            this.id = id;
            this.login = login;
            this.fullName = fullName;
            this.role = role;
        }

        public int getId() { return id; }
        public String getLogin() { return login; }
        public String getFullName() { return fullName; }
        public String getRole() { return role; }
    }
}
