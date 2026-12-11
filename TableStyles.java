package org.example.providersystem.ui;

import javafx.scene.control.TableView;

/**
 * Единый стиль таблиц: спокойное выделение строк, при котором
 * цветные статусы и суммы остаются читаемыми.
 */
public final class TableStyles {

    private TableStyles() {
    }

    public static void apply(TableView<?> table) {
        if (!table.getStyleClass().contains("data-table")) {
            table.getStyleClass().add("data-table");
        }
    }
}
