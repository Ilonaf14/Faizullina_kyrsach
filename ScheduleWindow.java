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
import org.example.providersystem.dao.ScheduleDAO;

import java.time.LocalDate;
import java.util.Map;

/**
 * Расписание подключений на выбранную дату: свободные и занятые окна.
 */
public class ScheduleWindow {

    private final ScheduleDAO dao = new ScheduleDAO();
    private final ObservableList<SlotRow> data = FXCollections.observableArrayList();
    private Label info;

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Расписание подключений");

        Label title = new Label("🕒 Свободные окна для подключения");
        title.getStyleClass().add("page-title");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setOnAction(e -> load(datePicker.getValue()));

        Button btnRefresh = new Button("🔄 Обновить");
        btnRefresh.getStyleClass().add("btn-warning");
        btnRefresh.setOnAction(e -> load(datePicker.getValue()));

        Button btnBack = new Button("◀ Закрыть");
        btnBack.getStyleClass().add("btn-danger");
        btnBack.setOnAction(e -> stage.close());

        HBox top = new HBox(10, new Label("Дата:"), datePicker, btnRefresh, btnBack);
        top.setPadding(new Insets(5, 0, 5, 0));

        TableView<SlotRow> table = new TableView<>(data);
        TableStyles.apply(table);

        TableColumn<SlotRow, String> colTime = new TableColumn<>("Окно");
        colTime.setCellValueFactory(new PropertyValueFactory<>("time"));
        colTime.setPrefWidth(140);

        TableColumn<SlotRow, String> colStatus = new TableColumn<>("Состояние");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("state"));
        colStatus.setPrefWidth(120);
        colStatus.setCellFactory(c -> new TableCell<SlotRow, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                if ("Свободно".equals(item)) {
                    setStyle("-fx-text-fill: #4caf50; -fx-font-weight: bold;");
                } else if ("Занято".equals(item)) {
                    setStyle("-fx-text-fill: #e53935; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #9e9e9e;");
                }
            }
        });

        TableColumn<SlotRow, String> colDetails = new TableColumn<>("Заявка / адрес");
        colDetails.setCellValueFactory(new PropertyValueFactory<>("details"));
        colDetails.setPrefWidth(520);

        table.getColumns().addAll(colTime, colStatus, colDetails);

        info = new Label();
        info.getStyleClass().add("text-muted");

        VBox layout = new VBox(12, title, top, table, info);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("app-bg");

        stage.setScene(Ui.scene(layout, 820, 480));
        Nav.show(stage);

        load(LocalDate.now());
    }

    private void load(LocalDate date) {
        data.clear();
        if (date == null) return;

        Map<Integer, String> busy = dao.busySlots(date);
        int free = 0;
        for (int h : ScheduleDAO.allHours()) {
            if (busy.containsKey(h)) {
                data.add(new SlotRow(ScheduleDAO.label(h), "Занято", busy.get(h)));
            } else {
                data.add(new SlotRow(ScheduleDAO.label(h), "Свободно", "—"));
                free++;
            }
        }
        int available = dao.freeHours(date).size();
        info.setText("Дата: " + date + "   |   свободных окон всего: " + free
                + "   |   доступно для записи (с учётом текущего времени): " + available);
    }

    public static class SlotRow {
        private final String time;
        private final String state;
        private final String details;

        public SlotRow(String time, String state, String details) {
            this.time = time;
            this.state = state;
            this.details = details;
        }
        public String getTime() { return time; }
        public String getState() { return state; }
        public String getDetails() { return details; }
    }
}