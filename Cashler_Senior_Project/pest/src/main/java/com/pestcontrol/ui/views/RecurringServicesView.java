package com.pestcontrol.ui.views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

import com.pestcontrol.controllers.NavigationController;
import com.pestcontrol.database.DatabaseManager;
import com.pestcontrol.util.Validation;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class RecurringServicesView extends VBox {

    private Integer preselectedCustomerId = null;

    // Fields
    private TextField customerField;
    private ComboBox<ServiceItem> serviceDropdown;
    private TextField priceField;
    private DatePicker startDatePicker;
    private TextField technicianField;
    private ComboBox<String> frequencyBox;
    private TextField timeField;

    // Helper class to represent a service from services table
    private static class ServiceItem {
        int id;
        String name;
        double defaultPrice;

        ServiceItem(int id, String name, double defaultPrice) {
            this.id = id;
            this.name = name;
            this.defaultPrice = defaultPrice;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // Constructor for ScheduleView (no customer selected)
    public RecurringServicesView() {
        this.preselectedCustomerId = null;
        buildUI();
        loadServices();
    }

    // Constructor for CustomerView (customer pre-selected)
    public RecurringServicesView(int customerId) {
        this.preselectedCustomerId = customerId;
        buildUI();
        loadServices();
    }

    private void buildUI() {

        this.setSpacing(15);
        this.setPadding(new Insets(20));

        // Top bar
        HBox topBar = new HBox(10);
        Button btnBack = new Button("Back");

        btnBack.getStyleClass().addAll("home-button", "red");

        if (preselectedCustomerId == null) {
            btnBack.setOnAction(e -> NavigationController.showMainMenu());
        } 
        else {
            btnBack.setOnAction(e -> NavigationController.showCustomerView(preselectedCustomerId));
        }

        topBar.getChildren().add(btnBack);

        Label title = new Label("Add Recurring Service");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Fields
        customerField = new TextField();
        customerField.setPrefWidth(300);
        customerField.setPromptText("Customer ID");

        timeField = new TextField();
        timeField.setPrefWidth(300);
        timeField.setPromptText("Service Time (e.g., 8:00 AM)");

        if (preselectedCustomerId != null) {
            customerField.setText(String.valueOf(preselectedCustomerId));
            customerField.setEditable(false);
        }

        serviceDropdown = new ComboBox<>();
        serviceDropdown.setPrefWidth(300);
        serviceDropdown.setPromptText("Select Service");

        priceField = new TextField();
        priceField.setPrefWidth(300);
        priceField.setPromptText("Price (leave blank for default)");

        startDatePicker = new DatePicker();
        startDatePicker.setPrefWidth(300);

        technicianField = new TextField();
        technicianField.setPrefWidth(300);
        technicianField.setPromptText("Technician Name");

        frequencyBox = new ComboBox<>();
        frequencyBox.getItems().addAll("Monthly", "Bi-Monthly", "Quarterly");
        frequencyBox.setPrefWidth(300);

        // Auto-fill price when service selected
        serviceDropdown.setOnAction(e -> {
            ServiceItem selected = serviceDropdown.getValue();
            if (selected != null) {
                priceField.setText(String.format("%.2f", selected.defaultPrice));
            }
        });

        // Save button
        Button submit = new Button("Save Recurring Service");
        submit.getStyleClass().addAll("top-button", "green");
        submit.setOnAction(e -> saveRecurringService());

        this.getChildren().addAll(
                topBar,
                title,
                makeRow("Customer Number", customerField),
                makeRow("Service", serviceDropdown),
                makeRow("Price", priceField),
                makeRow("Start Date", startDatePicker),
                makeRow("Assigned Technician", technicianField),
                makeRow("Frequency", frequencyBox),
                makeRow("Service Time", timeField),
                submit
        );
    }

    private HBox makeRow(String labelText, Control field) {
        Label label = new Label(labelText + ":");
        label.setMinWidth(150);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        HBox row = new HBox(10);
        row.getChildren().addAll(label, field);
        return row;
    }
    //Load services from database
    private void loadServices() {
        try (Connection conn = DatabaseManager.getConnection()) {

            String sql = "SELECT ServiceID, ServiceName, DefaultPrice FROM services";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                serviceDropdown.getItems().add(
                    new ServiceItem(
                        rs.getInt("ServiceID"),
                        rs.getString("ServiceName"),
                        rs.getDouble("DefaultPrice")
                    )
                );
            }

        } 
        catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    //Save to database
    private void saveRecurringService() {
        try (Connection conn = DatabaseManager.getConnection()) {

            int customerId = Integer.parseInt(customerField.getText());
            ServiceItem selected = serviceDropdown.getValue();
            if (customerId <= 0) {
                new Alert(Alert.AlertType.ERROR, "Customer ID is required.").show();
                return;
            }

            if (selected == null) {
                new Alert(Alert.AlertType.ERROR, "Please select a service.").show();
                return;
            }
            //Validate price input to ensure it's a non-negative number
            double price = priceField.getText().isBlank()
                    ? selected.defaultPrice
                    : Double.parseDouble(priceField.getText());
            if (!Validation.isValidPrice(priceField.getText())) {
                new Alert(Alert.AlertType.ERROR, "Invalid price. Enter a non-negative number.").show();
                return;
            }

            LocalDate startDate = startDatePicker.getValue();
            String tech = technicianField.getText();
            String frequency = frequencyBox.getValue();

            if (startDate == null || frequency == null) {
                new Alert(Alert.AlertType.ERROR, "Please select a start date and frequency.").show();
                return;
            }

            // Calculate next service date
            LocalDate nextServiceDate = switch (frequency) {
                case "Monthly" -> startDate.plusMonths(1);
                case "Bi-Monthly" -> startDate.plusMonths(2);
                case "Quarterly" -> startDate.plusMonths(3);
                default -> startDate;
            };

            String sql = """
                INSERT INTO recurringservices
                (CustomerID, ServiceID, Frequency, StartDate, ServiceTime, NextServiceDate, Price, Technician)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            stmt.setInt(2, selected.id);
            stmt.setString(3, frequency);
            stmt.setString(4, startDate.toString());
            stmt.setString(5, timeField.getText());
            stmt.setString(6, nextServiceDate.toString());
            stmt.setDouble(7, price);
            stmt.setString(8, tech);

            stmt.executeUpdate();

            new Alert(Alert.AlertType.INFORMATION, "Recurring service created successfully!").show();

            if (preselectedCustomerId == null) {
                NavigationController.showMainMenu();
            } 
            else {
                NavigationController.showCustomerView(preselectedCustomerId);
            }

        } 
        catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error saving recurring service.").show();
        }
    }
}