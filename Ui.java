package org.example.providersystem.ui;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Общие настройки окон: стили и создание сцены. */
public final class Ui {

    private static final String STYLESHEET = "/org/example/providersystem/style.css";

    private Ui() {
    }

    /** Создаёт сцену и подключает стили. */
    public static Scene scene(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        apply(scene);
        return scene;
    }

    /** Сцена без фиксированного размера. */
    public static Scene scene(Parent root) {
        Scene scene = new Scene(root);
        apply(scene);
        return scene;
    }

    /** Подключает style.css к сцене. */
    public static void apply(Scene scene) {
        var url = Ui.class.getResource(STYLESHEET);
        if (url != null) {
            String css = url.toExternalForm();
            if (!scene.getStylesheets().contains(css)) {
                scene.getStylesheets().add(css);
            }
        }
    }

    /** Ставит окно по центру. */
    public static void center(Stage stage) {
        stage.centerOnScreen();
    }
}
