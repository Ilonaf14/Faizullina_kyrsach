package org.example.providersystem.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.providersystem.dao.EquipmentDAO;
import org.example.providersystem.model.Equipment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/** Список оборудования с поиском и редактированием. */
public class DirectorEquipmentWindow {

    private final ObservableList<Equipment> all = FXCollections.observableArrayList();
    private final ObservableList<Equipment> shown = FXCollections.observableArrayList();
    private TableView<Equipment> table;
    private TextField txtSearch;
    private Label info;
    private Stage stage;
    private String statusFilter;

    public void show() {
        show(null);
    }

    /** Открыть список с фильтром по статусу. */
    public void show(String statusFilter) {
        this.statusFilter = statusFilter;
        stage = new Stage();
        stage.setTitle("Оборудование");

        Label title = new Label(statusFilter == null
                ? "📡 Оборудование"
                : "📡 Оборудование: " + statusFilter);
        title.getStyleClass().add("page-title");

        txtSearch = new TextField();
        txtSearch.setPromptText("Поиск по названию или серийному номеру");
        txtSearch.setPrefWidth(320);
        txtSearch.textProperty().addListener((o, a, b) -> applyFilter());

        table = new TableView<>(shown);
        TableStyles.apply(table);

        TableColumn<Equipment, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(45);

        TableColumn<Equipment, String> colName = new TableColumn<>("Название");
        colName.setCellValueFactory(new PropertyValueFactory<>("deviceName"));
        colName.setPrefWidth(200);

        TableColumn<Equipment, String> colSerial = new TableColumn<>("Серийный номер");
        colSerial.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));
        colSerial.setPrefWidth(140);

        TableColumn<Equipment, String> colMac = new TableColumn<>("MAC-адрес");
        colMac.setCellValueFactory(new PropertyValueFactory<>("macAddress"));
        colMac.setPrefWidth(150);

        TableColumn<Equipment, String> colType = new TableColumn<>("Тип");
        colType.setCellValueFactory(new PropertyValueFactory<>("deviceType"));
        colType.setPrefWidth(120);

        TableColumn<Equipment, BigDecimal> colPrice = new TableColumn<>("Цена (руб)");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(100);

        TableColumn<Equipment, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(110);

        table.getColumns().addAll(colId, colName, colSerial, colMac, colType, colPrice, colStatus);

        Button btnEdit = new Button("✏️ Редактировать");
        Button btnRefresh = new Button("🔄 Обновить");
        Button btnBack = new Button("◀ Назад");
        btnEdit.getStyleClass().add("btn-primary");
        btnRefresh.getStyleClass().add("btn-warning");
        btnBack.getStyleClass().add("btn-danger");

        btnEdit.setOnAction(e -> editSelected());
        btnRefresh.setOnAction(e -> load());
        btnBack.setOnAction(e -> stage.close());

        this.info = new Label();
        this.info.getStyleClass().add("text-muted");

        HBox top = new HBox(10, new Label("Поиск:"), txtSearch);
        HBox bottom = new HBox(8, btnEdit, btnRefresh, btnBack);
        VBox layout = new VBox(12, title, top, table, bottom, this.info);
        layout.setPadding(new Insets(18));
        layout.getStyleClass().add("app-bg");
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);

        stage.setScene(Ui.scene(layout, 980, 560));
        load();
        Nav.show(stage);
    }

    private void load() {
        List<Equipment> list = new EquipmentDAO().getAllEquipment();
        if (statusFilter != null) {
            list = list.stream()
                    .filter(item -> statusFilter.equals(item.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
        }
        all.setAll(list);
        applyFilter();
    }

    private void applyFilter() {
        String query = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase(Locale.ROOT);
        shown.setAll(all.filtered(item ->
                query.isEmpty()
                        || (item.getDeviceName() != null && item.getDeviceName().toLowerCase(Locale.ROOT).contains(query))
                        || (item.getSerialNumber() != null && item.getSerialNumber().toLowerCase(Locale.ROOT).contains(query))));
        if (info != null) {
            info.setText("Показано единиц оборудования: " + shown.size());
        }
    }

    private void editSelected() {
        Equipment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("Внимание");
            alert.setHeaderText(null);
            alert.setContentText("Выберите оборудование из списка!");
            alert.showAndWait();
            return;
        }
        new EditEquipmentWindow(stage, this::load, selected.getId()).show();
    }
}
