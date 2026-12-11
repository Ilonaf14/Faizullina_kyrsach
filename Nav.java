package org.example.providersystem.ui;

import javafx.stage.Stage;

import java.util.ArrayDeque;
import java.util.Deque;

/** Переключение окон: новое показываем, старое прячем. */
public final class Nav {

    private static final Deque<Stage> HISTORY = new ArrayDeque<>();
    private static Stage current;

    private Nav() {
    }

    /** Показать окно, предыдущее скрыть. */
    public static void show(Stage stage) {
        if (current != null && current != stage) {
            Stage previous = current;
            // hide() тоже вызывает onHidden — на время скрытия снимаем обработчик,
            // иначе предыдущее окно будет считаться закрытым и потеряется из истории.
            previous.setOnHidden(null);
            previous.hide();
            previous.setOnHidden(e -> onHidden(previous));
        }
        if (current != stage) {
            HISTORY.push(stage);
        }
        current = stage;
        stage.setOnHidden(e -> onHidden(stage));
        if (!stage.isShowing()) {
            stage.show();
        }
    }

    private static void onHidden(Stage stage) {
        if (current != stage) {
            return;
        }
        if (!HISTORY.isEmpty() && HISTORY.peek() == stage) {
            HISTORY.pop();
        }
        Stage previous = HISTORY.peek();
        current = previous;
        if (previous != null && !previous.isShowing()) {
            previous.show();
        }
    }
}
