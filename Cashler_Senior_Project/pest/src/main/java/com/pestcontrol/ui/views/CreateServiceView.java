package com.pestcontrol.ui.views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.pestcontrol.controllers.NavigationController;
import com.pestcontrol.database.DatabaseManager;
import com.pestcontrol.util.Validation;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class CreateServiceView extends VBox {

    private TableView<ServiceItem> table;
    private TextField nameField;
    private TextField priceField;
    private Button deleteBtn;

    public CreateServiceView() {

        this.setSpacing(15);
        this.setPadding(new Insets(20));

        // Top bar for back button
        HBox topBar = new HBox(10);
        Button btnBack = new Button("Back");
        btnBack.getStyleClass().addAll("home-button", "red");
        btnBack.setOnAction(e -> NavigationController.showMainMenu());
        topBar.getChildren().add(btnBack);

        Label title = new Label("Manage Services");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Input fields for new service
        nameField = new TextField();
        nameField.setPromptText("Service Name");
        nameField.setPrefWidth(200);

        priceField = new TextField();
        priceField.setPromptText("Default Price");
        priceField.setPrefWidth(120);

        Button addBtn = new Button("Add Service");
        addBtn.getStyleClass().addAll("top-button", "green");
        addBtn.setOnAction(e -> addService());

        deleteBtn = new Button("Delete Selected");
        deleteBtn.getStyleClass().addAll("top-button", "red");
        deleteBtn.setDisable(true); // disabled until a row is selected

        deleteBtn.setOnAction(e -> deleteService());

        HBox inputRow = new HBox(10, nameField, priceField, addBtn, deleteBtn);

        // Create table for showing existing services
        table = new TableView<>();
        table.setPrefHeight(400);

        TableColumn<ServiceItem, String> nameCol = new TableColumn<>("Service Name");
        nameCol.setCellValueFactory(c -> c.getValue().nameProperty());
        nameCol.setPrefWidth(250);

        TableColumn<ServiceItem, String> priceCol = new TableColumn<>("Default Price");
        priceCol.setCellValueFactory(c -> c.getValue().priceProperty());
        priceCol.setPrefWidth(150);

        table.getColumns().addAll(nameCol, priceCol);

        // Enable delete button when a row is selected
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            deleteBtn.setDisable(newSel == null);
        });

        loadServices();

        // ===== LAYOUT =====
        this.getChildren().addAll(topBar, title, inputRow, table);
    }
    // Load services from database and display in table
    private void loadServices() {
        table.getItems().clear();

        try (Connection conn = DatabaseManager.getConnection()) {

            String sql = "SELECT ServiceID, ServiceName, DefaultPrice FROM services";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                table.getItems().add(new ServiceItem(
                    rs.getInt("ServiceID"),
                    rs.getString("ServiceName"),
                    rs.getDouble("DefaultPrice")
                ));
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    // Add new service to database w/ validation
    private void addService() {
        //Read to validate before inserting into sql database
        String name = nameField.getText();
        if (name.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Service name is required.");
            alert.show();
            return;
        }
        String priceText = priceField.getText();
        if (!Validation.isValidPrice(priceText)) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid price. Enter a non-negative number.");
            alert.show();
            return;
        }
        try (Connection conn = DatabaseManager.getConnection()) {

            String sql = "INSERT INTO services (ServiceName, DefaultPrice) VALUES (?, ?)";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setDouble(2, Double.parseDouble(priceText));
            stmt.executeUpdate();

            new Alert(Alert.AlertType.INFORMATION, "Service added!").show();
            loadServices();

        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error adding service.").show();
        }
    }
    // Delete selected service
    private void deleteService() {
        ServiceItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try (Connection conn = DatabaseManager.getConnection()) {

            String sql = "DELETE FROM services WHERE ServiceID = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, selected.id);
            stmt.executeUpdate();

            new Alert(Alert.AlertType.INFORMATION, "Service deleted!").show();
            loadServices();

        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error deleting service.").show();
        }
    }

    // Inner class to represent a service item in the table
    public static class ServiceItem {
        int id;
        SimpleStringProperty name;
        SimpleStringProperty price;

        public ServiceItem(int id, String name, double price) {
            this.id = id;
            this.name = new SimpleStringProperty(name);
            this.price = new SimpleStringProperty(String.format("%.2f", price));
        }

        public SimpleStringProperty nameProperty() { return name; }
        public SimpleStringProperty priceProperty() { return price; }
    }
}