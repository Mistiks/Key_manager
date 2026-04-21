package org.example.key_manager.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.example.key_manager.entity.AccessKey;
import org.example.key_manager.entity.Organization;
import org.example.key_manager.service.AccessKeyService;
import org.example.key_manager.service.OrganizationService;
import org.example.key_manager.service.ReportService;
import org.example.key_manager.validator.AccessKeyValidator;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class AccessKeyView extends VBox {

    private final AccessKeyService service;
    private final OrganizationService organizationService;
    private final AccessKeyValidator validator;
    private final TableView<AccessKey> table = new TableView<>();
    private final ComboBox<Organization> orgFilter = new ComboBox<>();
    private final TextField searchField = new TextField();
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private Button add;
    private Button edit;
    private Button delete;
    private Button block;
    private Button unblock;
    private Button report;

    public AccessKeyView(AccessKeyService service,
                         OrganizationService organizationService,
                         AccessKeyValidator validator,
                         ReportService reportService) {

        this.service = service;
        this.organizationService = organizationService;
        this.validator = validator;

        initTableColumns();
        initOrganizationFilter();
        initSearch();
        initButtons(reportService);

        getChildren().addAll(
                new Label("Организация:"),
                orgFilter,
                searchField,
                table,
                new HBox(10, add, edit, delete, block, unblock, report)
        );

        refresh();
    }

    private void initTableColumns() {
        TableColumn<AccessKey, String> orgCol = new TableColumn<>("Организация");
        orgCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getOrganization().getName()));

        TableColumn<AccessKey, String> keyCol = new TableColumn<>("Ключ");
        keyCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getKey().toString()));

        TableColumn<AccessKey, String> startCol = new TableColumn<>("Начало");
        startCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStartDate().format(dateTimeFormatter)));

        TableColumn<AccessKey, String> endCol = new TableColumn<>("Конец");
        endCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getEndDate().format(dateTimeFormatter)));

        TableColumn<AccessKey, String> blockedCol = new TableColumn<>("Статус");
        blockedCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        Boolean.TRUE.equals(c.getValue().getBlocked()) ? "Заблокирован" : "Активен"
                ));

        table.getColumns().addAll(List.of(orgCol, keyCol, startCol, endCol, blockedCol));
    }

    private void initOrganizationFilter() {
        orgFilter.getItems().clear();
        orgFilter.getItems().add(null);
        orgFilter.getItems().addAll(organizationService.findAll());

        orgFilter.setOnAction(actionEvent -> filter());

        orgFilter.setCellFactory(organizationListView -> new ListCell<>() {
            @Override
            protected void updateItem(Organization item, boolean empty) {
                super.updateItem(item, empty);
                setText(getOrganizationName(item, empty));
            }
        });

        orgFilter.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Organization item, boolean empty) {
                super.updateItem(item, empty);
                setText(getOrganizationName(item, empty));
            }
        });
    }

    private void initSearch() {
        searchField.setPromptText("Поиск по UUID");
        searchField.textProperty().addListener((observableValue, oldValue, newValue) -> filter());
    }

    private void initButtons(ReportService reportService) {
        add = new Button("Добавить");
        edit = new Button("Редактировать");
        delete = new Button("Удалить");
        block = new Button("Заблокировать");
        unblock = new Button("Разблокировать");
        report = new Button("Создать отчёт");

        add.setOnAction(actionEvent -> openForm(null));

        edit.setOnAction(actionEvent -> {
            AccessKey selected = table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                openForm(selected);
            }
        });

        delete.setOnAction(e -> delete());
        block.setOnAction(e -> block());
        unblock.setOnAction(e -> unblock());
        report.setOnAction(e -> createReport(reportService));
    }

    private void delete() {
        try {
            AccessKey selected = table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                service.delete(selected.getId());
                refresh();
            }
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void block() {
        try {
            AccessKey selected = table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                service.block(selected.getId());
                refresh();
            }
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void unblock() {
        try {
            AccessKey selected = table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                service.unblock(selected.getId());
                refresh();
            }
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void createReport(ReportService reportService) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить отчёт");

        fileChooser.setInitialFileName(
                "access_keys_report_" +
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm-ss")) + ".docx"
        );

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Word Document", "*.docx")
        );

        File file = fileChooser.showSaveDialog(getScene().getWindow());

        if (file != null) {
            try {
                reportService.generateAccessKeyReport(table.getItems(), file);
            } catch (IOException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void filter() {
        List<AccessKey> data = service.getAll();

        if (orgFilter.getValue() != null) {
            data = data.stream()
                    .filter(k -> k.getOrganization().getId()
                            .equals(orgFilter.getValue().getId()))
                    .toList();
        }

        if (!searchField.getText().isEmpty()) {
            try {
                UUID uuid = UUID.fromString(searchField.getText());
                data = data.stream()
                        .filter(k -> k.getKey().equals(uuid))
                        .toList();
            } catch (Exception exception) {
                showError(exception.getMessage());
            }
        }

        table.getItems().setAll(data);
    }

    private void refresh() {
        table.getItems().setAll(service.getAll());
    }

    private void openForm(AccessKey key) {
        Dialog<AccessKey> dialog = createDialog();
        TextField keyField = new TextField();
        TextField startField = new TextField();
        TextField endField = new TextField();
        TextField orgField = new TextField();
        ComboBox<Boolean> blockedBox = createBlockedBox();

        fillAccessKeyEditFields(key, keyField, startField, endField, orgField, blockedBox);

        dialog.getDialogPane().setContent(createFormLayout(
                keyField, startField, endField, orgField, blockedBox));

        convertToAccessKey(dialog, key, keyField, startField, endField, orgField, blockedBox);

        dialog.showAndWait().ifPresent(this::saveAccessKey);
    }

    private Dialog<AccessKey> createDialog() {
        Dialog<AccessKey> dialog = new Dialog<>();
        dialog.setTitle("Ключ");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        return dialog;
    }

    private ComboBox<Boolean> createBlockedBox() {
        ComboBox<Boolean> box = new ComboBox<>();
        box.getItems().addAll(false, true);

        box.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                setText(formatBoolean(item, empty));
            }
        });

        box.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                setText(formatBoolean(item, empty));
            }
        });

        return box;
    }

    private String formatBoolean(Boolean item, boolean empty) {
        if (empty || item == null) {
            return null;
        }

        return item ? "Да" : "Нет";
    }

    private void fillAccessKeyEditFields(AccessKey key,
                                         TextField keyField,
                                         TextField startField,
                                         TextField endField,
                                         TextField orgField,
                                         ComboBox<Boolean> blockedBox) {
        if (key == null) {
            return;
        }

        keyField.setText(key.getKey().toString());
        startField.setText(key.getStartDate().format(dateTimeFormatter));
        endField.setText(key.getEndDate().format(dateTimeFormatter));
        orgField.setText(key.getOrganization().getName());
        blockedBox.setValue(key.getBlocked());
    }

    private VBox createFormLayout(TextField keyField,
                                  TextField startField,
                                  TextField endField,
                                  TextField orgField,
                                  ComboBox<Boolean> blockedBox) {

        return new VBox(10,
                new Label("UUID:"), keyField,
                new Label("Дата начала (дд.мм.гггг):"), startField,
                new Label("Дата окончания (дд.мм.гггг):"), endField,
                new Label("Организация:"), orgField,
                new Label("Заблокирован:"), blockedBox
        );
    }

    private void convertToAccessKey(Dialog<AccessKey> dialog,
                                    AccessKey key,
                                    TextField keyField,
                                    TextField startField,
                                    TextField endField,
                                    TextField orgField,
                                    ComboBox<Boolean> blockedBox) {

        dialog.setResultConverter(buttonType -> {
            if (buttonType != ButtonType.OK) return null;

            try {
                validator.validate(
                        keyField.getText(),
                        startField.getText(),
                        endField.getText(),
                        orgField.getText(),
                        blockedBox.getValue()
                );

                AccessKey accessKey = (key == null) ? new AccessKey() : key;

                accessKey.setKey(UUID.fromString(keyField.getText()));
                accessKey.setStartDate(LocalDate.parse(startField.getText(), dateTimeFormatter));
                accessKey.setEndDate(LocalDate.parse(endField.getText(), dateTimeFormatter));
                accessKey.setOrganization(organizationService.findByName(orgField.getText()));
                accessKey.setBlocked(blockedBox.getValue());

                return accessKey;
            } catch (Exception e) {
                showError(e.getMessage());
                return null;
            }
        });
    }

    private void saveAccessKey(AccessKey accessKey) {
        try {
            service.save(accessKey);
            refresh();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String getOrganizationName(Organization item, boolean empty) {
        if (empty) {
            return null;
        }

        if (item == null) {
            return "Все организации";
        }

        return item.getName();
    }
}
