package com.pestcontrol.ui.views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.pestcontrol.controllers.NavigationController;
import com.pestcontrol.database.DatabaseManager;
import com.pestcontrol.util.Validation;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class AddCustomerView extends VBox {

    // Store fields so saveCustomer() can access them
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField phoneField;
    private TextField emailField;
    private TextField addressField;
    private TextField billingAddressField;

    public AddCustomerView() {

        this.setSpacing(15);
        this.setPadding(new Insets(20));

        // Top bar
        HBox topBar = new HBox(10);
        Button btnHome = new Button("Back to Schedule");
        btnHome.getStyleClass().addAll("home-button", "red");
        btnHome.setOnAction(e -> NavigationController.showMainMenu());
        topBar.getChildren().add(btnHome);

        // Title
        Label title = new Label("Add New Customer");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Input fields
        firstNameField = new TextField();
        lastNameField = new TextField();
        phoneField = new TextField();
        emailField = new TextField();
        addressField = new TextField();
        billingAddressField = new TextField();

        HBox firstName = makeFieldRow("First Name", firstNameField);
        HBox lastName = makeFieldRow("Last Name", lastNameField);
        HBox phone = makeFieldRow("Phone Number(NO DASHES)", phoneField);
        HBox email = makeFieldRow("Email Address", emailField);
        HBox address = makeFieldRow("Street Address", addressField);
        HBox billingAddress = makeFieldRow("Billing Address", billingAddressField);

        // Save button
        Button submit = new Button("Save Customer");
        submit.getStyleClass().addAll("top-button", "green");
        submit.setOnAction(e -> saveCustomer());

        // Add to screen
        this.getChildren().addAll(
            topBar,
            title,
            firstName,
            lastName,
            phone,
            email,
            address,
            billingAddress,
            submit
        );
    }

    // Creates label for text field
    private HBox makeFieldRow(String labelText, TextField field) {
        Label label = new Label(labelText + ":");
        label.setMinWidth(150);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        field.setPrefWidth(300);

        HBox row = new HBox(10);
        row.getChildren().addAll(label, field);
        return row;
    }

    // Save customer to database w/ validation
    private void saveCustomer() {
        //Read values first before sql insert
        String first = firstNameField.getText();
        String last = lastNameField.getText();
            if (first.isEmpty() || last.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "First and Last Name are required.");
                alert.show();
                return;
            }
        String phone = phoneField.getText();
        if (!phone.isEmpty() && !Validation.isValidPhoneNumber(phone)) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid phone number format.");
            alert.show();
            return;
        }
        String email = emailField.getText();
        if (!email.isEmpty() && !Validation.isValidEmail(email)) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid email format.");
            alert.show();
            return;
        }
        String address = addressField.getText();
        String billingAddress = billingAddressField.getText();

        try (Connection conn = DatabaseManager.getConnection()) {
            //insert new customer into database
            String sql = "INSERT INTO Customers (FirstName, LastName, PhoneNum, EmailAddr, HomeAddr, BillAddr) " + "VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, first);
            stmt.setString(2, last);
            stmt.setString(3, phone);
            stmt.setString(4, email);
            stmt.setString(5, address);
            stmt.setString(6, billingAddress);

            stmt.executeUpdate();

            System.out.println("Customer saved successfully!");
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Customer saved successfully!");
            alert.show();

            NavigationController.showMainMenu();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}