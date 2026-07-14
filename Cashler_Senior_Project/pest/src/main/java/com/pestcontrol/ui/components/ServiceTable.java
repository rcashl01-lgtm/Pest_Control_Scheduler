package com.pestcontrol.ui.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

public class ServiceTable extends VBox {

    private final TableView<ServiceRow> table = new TableView<>();
    private final ObservableList<ServiceRow> data = FXCollections.observableArrayList();
    //Method used to create tables for upcoming and completed services
    public ServiceTable(String title, String color) {

        this.setSpacing(10);
        this.setPadding(new Insets(10));

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        // Hidden ID column
        TableColumn<ServiceRow, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getServiceId()))
        );
        idCol.setVisible(false);

        TableColumn<ServiceRow, String> serviceCol = new TableColumn<>("Service");
        serviceCol.setCellValueFactory(cell -> cell.getValue().serviceProperty());

        TableColumn<ServiceRow, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell -> cell.getValue().dateProperty());

        TableColumn<ServiceRow, String> techCol = new TableColumn<>("Technician");
        techCol.setCellValueFactory(cell -> cell.getValue().techProperty());

        TableColumn<ServiceRow, String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(cell -> cell.getValue().priceProperty());

        table.getColumns().addAll(idCol, serviceCol, dateCol, techCol, priceCol);
        table.setItems(data);

        this.getChildren().addAll(lblTitle, table);
    }

    // Add row 
    public void addRow(int serviceId, String service, String date, String tech, String price) {
        data.add(new ServiceRow(serviceId, service, date, tech, price));
    }

    //Clear table
    public void clear() {
        data.clear();
    }

    //Get selected ServiceID
    public Integer getSelectedServiceId() {
        ServiceRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return null;
        return selected.getServiceId();
    }

    //Expose TableView for selection listeners
    public TableView<ServiceRow> getTableView() {
        return table;
    }
}