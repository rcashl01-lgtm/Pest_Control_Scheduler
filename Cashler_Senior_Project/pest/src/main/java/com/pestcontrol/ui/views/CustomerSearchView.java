package com.pestcontrol.ui.views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.pestcontrol.controllers.NavigationController;
import com.pestcontrol.database.DatabaseManager;
import com.pestcontrol.ui.components.CustomerRow;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
//Page where users can search customers
public class CustomerSearchView extends VBox {

    private TextField customerIdField;
    private TableView<CustomerRow> table;
    private ObservableList<CustomerRow> customers = FXCollections.observableArrayList();
    private Label messageLabel = new Label();

    public CustomerSearchView() {

        this.setSpacing(15);
        this.setPadding(new Insets(20));
        

        // Top bar
        HBox topBar = new HBox(10);
        Button btnHome = new Button("Back to Schedule");
        btnHome.getStyleClass().addAll("home-button", "red");
        btnHome.setOnAction(e -> NavigationController.showMainMenu());
        topBar.getChildren().add(btnHome);

        // Title
        Label title = new Label("Search Customer");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Input field
        customerIdField = new TextField();
        customerIdField.setPromptText("Enter Customer Number");
        customerIdField.setPrefWidth(200);

        // Search button
        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().addAll("top-button", "blue");
        searchBtn.setOnAction(e -> searchCustomer());

        // Customer table
        table = new TableView<>();
        table.setItems(customers);
        table.setPrefHeight(300);
        //Using CustomerRow class to prepare list of existing customers
        TableColumn<CustomerRow, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> data.getValue().idProperty());
        colId.setPrefWidth(60);

        TableColumn<CustomerRow, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colName.setPrefWidth(150);

        TableColumn<CustomerRow, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(data -> data.getValue().phoneProperty());
        colPhone.setPrefWidth(120);

        table.getColumns().addAll(colId, colName, colPhone);

        // Clicking row opens CustomerView of specified customer
        table.setRowFactory(tv -> {
            TableRow<CustomerRow> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty()) {
                    int id = Integer.parseInt(row.getItem().idProperty().get());
                    NavigationController.showCustomerView(id);
                }
            });
            return row;
        });

         //add ui elements
        this.getChildren().addAll(topBar, title, customerIdField, searchBtn, messageLabel, table);
    }

    private void searchCustomer() {
        customers.clear(); // clear previous results

        String input = customerIdField.getText().trim();
        //Show list of customers if no input given
        if (input.isEmpty()) {
            messageLabel.setText("Customer number not found. Please select from existing customer numbers.");
            loadAllCustomers();
            return;
        }

        try {
            int id = Integer.parseInt(input);
            //Try search by customer Id number
            try (Connection conn = DatabaseManager.getConnection()) {

                String sql = "SELECT * FROM customers WHERE CustomerID = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, id);

                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    // Found = go directly to customer page and clear message
                    messageLabel.setText("");
                    NavigationController.showCustomerView(id);
                } 
                else {
                    // Not found = show all customers
                    messageLabel.setText("Customer number not found. Please select from existing customer numbers.");
                    loadAllCustomers();
                }
            }

        } 
        catch (NumberFormatException ex) {
            loadAllCustomers(); // treat invalid input as "show list"
        } 
        catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    //Method to get all customers if input is invalid
    private void loadAllCustomers() {
        customers.clear();

        try (Connection conn = DatabaseManager.getConnection()) {

            String sql = "SELECT CustomerID, FirstName, LastName, PhoneNum FROM customers ORDER BY CustomerID ASC";
            PreparedStatement stmt = conn.prepareStatement(sql);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                customers.add(new CustomerRow(
                    String.valueOf(rs.getInt("CustomerID")),
                    rs.getString("FirstName") + " " + rs.getString("LastName"),
                    rs.getString("PhoneNum")
                ));
            }

        } 
        catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}