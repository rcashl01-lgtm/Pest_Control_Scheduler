package com.pestcontrol.ui.views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.pestcontrol.controllers.NavigationController;
import com.pestcontrol.database.DatabaseManager;
import com.pestcontrol.util.Validation;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class OneTimeServiceView extends VBox {

    private TextField customerIdField;
    private ComboBox<ServiceItem> serviceDropdown;
    private DatePicker serviceDatePicker;
    private TextField technicianField;
    private TextField priceField;
    private TextField timeField;

    private Integer preselectedCustomerId = null;

    // Helper class to store service info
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
    public OneTimeServiceView() {
        this.preselectedCustomerId = null;
        buildUI();
        loadServices();
    }

    // Constructor for CustomerView (customer pre-selected)
    public OneTimeServiceView(int customerId) {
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

        // Title
        Label title = new Label("Create One-Time Service");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Form
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);

        customerIdField = new TextField();
        customerIdField.setPromptText("Enter Customer ID");

        if (preselectedCustomerId != null) {
            customerIdField.setText(String.valueOf(preselectedCustomerId));
            customerIdField.setEditable(false);
        }

        serviceDropdown = new ComboBox<>();
        serviceDropdown.setPromptText("Select Service");

        serviceDatePicker = new DatePicker();

        technicianField = new TextField();
        technicianField.setPromptText("Technician Name");

        priceField = new TextField();
        priceField.setPromptText("Price");

        timeField = new TextField();
        timeField.setPromptText("Service Time");

        // Auto-fill price when service selected (based on default price in SQL table)
        serviceDropdown.setOnAction(e -> {
            ServiceItem selected = serviceDropdown.getValue();
            if (selected != null) {
                priceField.setText(String.format("%.2f", selected.defaultPrice));
            }
        });

        form.add(new Label("Customer ID:"), 0, 0);
        form.add(customerIdField, 1, 0);

        form.add(new Label("Service:"), 0, 1);
        form.add(serviceDropdown, 1, 1);

        form.add(new Label("Service Date:"), 0, 2);
        form.add(serviceDatePicker, 1, 2);

        form.add(new Label("Technician:"), 0, 3);
        form.add(technicianField, 1, 3);

        form.add(new Label("Price:"), 0, 4);
        form.add(priceField, 1, 4);

        form.add(new Label("Service Time:"), 0, 5);
        form.add(timeField, 1, 5);

        //Save button adds service
        Button saveBtn = new Button("Save Service");
        saveBtn.getStyleClass().addAll("top-button", "blue");
        saveBtn.setOnAction(e -> saveService());

        this.getChildren().addAll(topBar, title, form, saveBtn);
    }
    //Get services, serviceIDs and prices from SQL table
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
    //Method for saving service into database w/ validation for price
    private void saveService() {
        try (Connection conn = DatabaseManager.getConnection()) {

            ServiceItem selected = serviceDropdown.getValue();
            if (selected == null) {
                new Alert(Alert.AlertType.ERROR, "Please select a service.").show();
                return;
            }

            double price = priceField.getText().isBlank() ? selected.defaultPrice: Double.parseDouble(priceField.getText());
            // Validate price input
            if (!Validation.isValidPrice(priceField.getText())) {
                new Alert(Alert.AlertType.ERROR, "Invalid price. Enter a non-negative number.").show();
                return;
            }

            String sql = """
                INSERT INTO onetimeservices
                (CustomerID, ServiceID, ServiceDate, ServiceTime, Technician, Price)
                VALUES (?, ?, ?, ?, ?, ?)
            """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(customerIdField.getText()));
            stmt.setInt(2, selected.id);
            stmt.setString(3, serviceDatePicker.getValue().toString());
            stmt.setString(4, timeField.getText());
            stmt.setString(5, technicianField.getText());
            stmt.setDouble(6, price);

            stmt.executeUpdate();
            //Confirmation of service creation
            new Alert(Alert.AlertType.INFORMATION, "One-time service created successfully!").show();

            if (preselectedCustomerId == null) {
                NavigationController.showMainMenu();
            } 
            else {
                NavigationController.showCustomerView(preselectedCustomerId);
            }

        } 
        catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error saving service.").show();
        }
    }
}