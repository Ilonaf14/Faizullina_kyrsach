package org.example.providersystem;

import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.example.providersystem.db.DatabaseConnection;
import org.example.providersystem.ui.LoginWindow;

public class HelloApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        if (!DatabaseConnection.testConnection()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("АИС Провайдер");
            alert.setHeaderText("Не удалось подключиться к базе данных");
            alert.setContentText(
                    "Проверьте, что сервер PostgreSQL запущен, а база данных создана.\n\n"
                            + "Параметры подключения по умолчанию заданы в классе DatabaseConnection.\n"
                            + "Их можно переопределить переменными окружения DB_URL, DB_USER, DB_PASSWORD."
            );
            alert.showAndWait();
            return;
        }
        DatabaseConnection.ensureRequestEquipmentColumn();
        DatabaseConnection.ensureUsersPasswordStorage();
        new LoginWindow(primaryStage).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
