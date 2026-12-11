package org.example.providersystem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;
import org.example.providersystem.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.regex.Pattern;

public class LoginWindow {

    private final Stage primaryStage;

    // Разрешённые символы для логина: латиница, цифры, _, .
    private static final Pattern LOGIN_PATTERN = Pattern.compile("^[a-zA-Z0-9_.]*$");

    private TextField txtLogin;
    private PasswordField txtPassword;
    private TextField txtPasswordVisible; // Поле для отображения пароля
    private Label errLabel;
    private boolean passwordVisible = false; // Состояние видимости пароля

    public LoginWindow(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void show() {
        primaryStage.setTitle("АИС Провайдер — Вход в систему");

        Label titleLabel = new Label("АИС учёта подключений провайдера");
        titleLabel.getStyleClass().add("page-title");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(360);

        Label subtitleLabel = new Label("Введите логин и пароль");
        subtitleLabel.getStyleClass().add("text-muted");

        // ===== ЛОГИН =====
        txtLogin = new TextField();
        txtLogin.setPromptText("Логин (латиница, цифры, _ .)");
        txtLogin.setPrefWidth(280);

        // Ограничение: максимум 20 символов + только разрешённые
        txtLogin.setTextFormatter(new TextFormatter<String>(change -> {
            String newText = change.getControlNewText();
            if (newText.length() > 20) return null;
            if (!LOGIN_PATTERN.matcher(newText).matches()) return null;
            return change;
        }));

        // Enter в логине → переход к паролю
        txtLogin.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                txtPassword.requestFocus();
            }
        });

        // ===== ПАРОЛЬ (скрытый) =====
        txtPassword = new PasswordField();
        txtPassword.setPromptText("Пароль");
        txtPassword.setPrefWidth(240);

        // ===== ПАРОЛЬ (видимый) - скрыт по умолчанию =====
        txtPasswordVisible = new TextField();
        txtPasswordVisible.setPromptText("Пароль");
        txtPasswordVisible.setPrefWidth(240);
        txtPasswordVisible.setVisible(false);
        txtPasswordVisible.setManaged(false);

        // Синхронизация между полями пароля
        txtPassword.textProperty().addListener((obs, old, val) -> {
            if (passwordVisible) {
                txtPasswordVisible.setText(val);
            }
        });
        txtPasswordVisible.textProperty().addListener((obs, old, val) -> {
            if (passwordVisible) {
                txtPassword.setText(val);
            }
        });


        // Enter в пароле → сразу вход!
        txtPassword.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                doLogin();
            }
        });
        txtPasswordVisible.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                doLogin();
            }
        });

        // ===== КНОПКА-ГЛАЗИК =====
        Button btnEye = new Button("👁");
        btnEye.getStyleClass().add("btn-icon");
        btnEye.setPrefWidth(30);
        btnEye.setOnAction(e -> togglePasswordVisibility());

        // ===== КНОПКИ =====
        Button btnLogin = new Button("🔐 Войти");
        btnLogin.getStyleClass().addAll("btn-primary", "btn-lg");
        btnLogin.setDefaultButton(true);
        btnLogin.setOnAction(e -> doLogin());

        Button btnCancel = new Button("Выход");
        btnCancel.getStyleClass().addAll("btn-danger", "btn-md");
        btnCancel.setOnAction(e -> primaryStage.close());

        errLabel = new Label();
        errLabel.getStyleClass().add("error-text");
        errLabel.setWrapText(true);
        errLabel.setMaxWidth(300);
        errLabel.setVisible(false);

        // Быстрый вход: логин и пароль тестового пользователя подставляются сами
        Label quickTitle = new Label("Быстрый вход — пароль подставится автоматически:");
        quickTitle.getStyleClass().add("text-hint");
        quickTitle.setWrapText(true);
        quickTitle.setMaxWidth(320);

        VBox quickBox = new VBox(6,
                quickLoginButton("Менеджер — manager", "manager", "manager123"),
                quickLoginButton("Кладовщик — storekeeper", "storekeeper", "store123"),
                quickLoginButton("Инженер — engineer", "engineer", "eng123"),
                quickLoginButton("Директор — director", "director", "dir123"));
        quickBox.setMaxWidth(300);
        quickBox.setAlignment(Pos.CENTER);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Логин:"), 0, 0);
        form.add(txtLogin, 1, 0);
        form.add(new Label("Пароль:"), 0, 1);

        // Поле пароля + кнопка-глазик в одной строке
        HBox passwordBox = new HBox(5, txtPassword, txtPasswordVisible, btnEye);
        form.add(passwordBox, 1, 1);

        HBox buttons = new HBox(10, btnLogin, btnCancel);
        buttons.setAlignment(Pos.CENTER);

        VBox layout = new VBox(12, titleLabel, subtitleLabel, form, errLabel, buttons, quickTitle, quickBox);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(26));
        layout.getStyleClass().add("app-bg");

        Scene scene = Ui.scene(layout, 420, 660);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        Nav.show(primaryStage);
        primaryStage.centerOnScreen();

        // Фокус сразу на логин при открытии
        txtLogin.requestFocus();
    }

    /** Переключение видимости пароля */
    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;

        if (passwordVisible) {
            // Показываем пароль
            txtPasswordVisible.setText(txtPassword.getText());
            txtPassword.setVisible(false);
            txtPassword.setManaged(false);
            txtPasswordVisible.setVisible(true);
            txtPasswordVisible.setManaged(true);
            txtPasswordVisible.requestFocus();
        } else {
            // Скрываем пароль
            txtPassword.setText(txtPasswordVisible.getText());
            txtPasswordVisible.setVisible(false);
            txtPasswordVisible.setManaged(false);
            txtPassword.setVisible(true);
            txtPassword.setManaged(true);
            txtPassword.requestFocus();
        }
    }

    /** Кнопка быстрого входа. */
    private Button quickLoginButton(String title, String login, String password) {
        Button button = new Button(title);
        button.getStyleClass().addAll("btn-neutral", "btn-md");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> {
            txtLogin.setText(login);
            txtPassword.setText(password);
            txtPasswordVisible.setText(password);
            doLogin();
        });
        return button;
    }

    /** Основная логика входа (вызывается и кнопкой, и Enter) */
    private void doLogin() {
        // Получаем пароль из видимого поля, если оно активно
        String password = passwordVisible ? txtPasswordVisible.getText() : txtPassword.getText();
        String login = txtLogin.getText().trim();

        if (login.isEmpty() || password.isEmpty()) {
            showErr("Заполните логин и пароль!");
            return;
        }
        if (login.length() > 20) {
            showErr("Логин не может быть длиннее 20 символов!");
            return;
        }
        if (!LOGIN_PATTERN.matcher(login).matches()) {
            showErr("Логин: только латиница, цифры, _ и .");
            return;
        }
        authenticate(login, password);
    }

    /** Проверка логина и пароля. */
    private void authenticate(String login, String password) {
        String sql = "SELECT id, password, role, full_name FROM users WHERE login = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, login);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password"))) {
                    String role = rs.getString("role");
                    String fullName = rs.getString("full_name");
                    int userId = rs.getInt("id");
                    String stored = rs.getString("password");

                    // Старый открытый пароль заменяем хешем при первом успешном входе
                    if (!PasswordUtil.isHashed(stored)) {
                        upgradePassword(conn, userId, password);
                    }

                    errLabel.setVisible(false);
                    openWorkspace(role, fullName);
                } else {
                    showErr("Неверный логин или пароль!");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErr("Ошибка подключения к БД: " + e.getMessage());
        }
    }

    private void upgradePassword(Connection conn, int userId, String password) {
        try (PreparedStatement update = conn.prepareStatement(
                "UPDATE users SET password = ? WHERE id = ?")) {
            update.setString(1, PasswordUtil.hash(password));
            update.setInt(2, userId);
            update.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Открывает рабочее место в зависимости от роли */
    private void openWorkspace(String role, String fullName) {
        switch (role) {
            case "менеджер":
                new ManagerWindow().show(primaryStage, fullName);
                break;
            case "кладовщик":
                new StorekeeperWindow().show(primaryStage, fullName);
                break;
            case "инженер":
                new EngineerWindow().show(primaryStage, fullName);
                break;
            case "директор":
                new DirectorWindow().show(primaryStage, fullName);
                break;
            default:
                showAlert("Ошибка", "Неизвестная роль: " + role);
        }
    }


    private void showErr(String message) {
        errLabel.setText(message);
        errLabel.setVisible(true);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}