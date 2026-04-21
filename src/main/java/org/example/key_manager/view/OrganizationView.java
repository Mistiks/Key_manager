package org.example.key_manager.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.example.key_manager.entity.Organization;
import org.example.key_manager.service.OrganizationService;
import org.example.key_manager.service.ReportService;
import org.example.key_manager.validator.OrganizationValidator;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrganizationView extends VBox {

    private final OrganizationService service;
    private final OrganizationValidator validator;
    private final TableView<Organization> table = new TableView<>();

    public OrganizationView(OrganizationService service, OrganizationValidator validator, ReportService reportService) {
        this.service = service;
        this.validator = validator;

        TableColumn<Organization, String> nameColumn = new TableColumn<>("Название");
        nameColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getName()));

        table.getColumns().add(nameColumn);

        Button add = new Button("Добавить");
        Button edit = new Button("Редактировать");
        Button delete = new Button("Удалить");
        Button report = new Button("Создать отчёт");

        add.setOnAction(actionEvent -> openForm(null));

        edit.setOnAction(actionEvent -> {
            Organization selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                openForm(selected);
            }
        });

        delete.setOnAction(e -> {
            try {
                Organization o = table.getSelectionModel().getSelectedItem();
                if (o != null) {
                    service.delete(o.getId());
                    refresh();
                }
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        report.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Сохранить отчёт");
            fileChooser.setInitialFileName("organizations_report_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".docx");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Word Document", "*.docx")
            );

            File file = fileChooser.showSaveDialog(getScene().getWindow());

            if (file != null) {
                try {
                    reportService.generateOrganizationReport(table.getItems(), file);
                } catch (IOException ex) {
                    showError(ex.getMessage());
                }
            }
        });

        getChildren().addAll(table, new HBox(10, add, edit, delete, report));
        refresh();
    }

    private void openForm(Organization org) {
        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Организация");
        dialog.setHeaderText("Введите название организации");

        if (org != null) {
            dialog.getEditor().setText(org.getName());
        }

        dialog.showAndWait().ifPresent(name -> {
            try {
                validator.validate(name, org != null ? org.getId() : null);

                Organization organization = (org == null)
                        ? new Organization()
                        : org;

                organization.setName(name);

                service.save(organization);
                refresh();

            } catch (Exception e) {
                showError(e.getMessage());
            }
        });
    }

    private void refresh() {
        table.getItems().setAll(service.findAll());
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
