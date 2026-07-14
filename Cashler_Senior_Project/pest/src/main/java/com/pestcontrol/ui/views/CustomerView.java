package com.pestcontrol.ui.views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.pestcontrol.controllers.NavigationController;
import com.pestcontrol.database.DatabaseManager;
import com.pestcontrol.ui.components.ServiceTable;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CustomerView extends BorderPane {

    private int customerId;

    // Labels to update dynamically
    private Label labelName = new Label();
    private Label labelAccount = new Label();
    private Label labelAddress = new Label();
    private Label labelPhone = new Label();
    private Label labelEmail = new Label();
    private Label labelBalance = new Label("Account Balance: $0.00");

    // Service tables
    private ServiceTable upcomingTable = new ServiceTable("Upcoming Services", "#4A90E2");
    private ServiceTable completedTable = new ServiceTable("Completed Services", "#F06292");

    //Change SQL date format to MM-DD-YYYY
    private String formatDate(String sqlDate) {
    String[] parts = sqlDate.split("-");
    return parts[1] + "-" + parts[2] + "-" + parts[0]; // MM-DD-YYYY
    }
    //General method for deletetion of data
    private void deleteCustomer() {
        //Ask for confirmation for security before deleting
        javafx.scene.control.Alert confirm = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this customer and ALL their service orders?"
        );
        confirm.setHeaderText("Confirm Delete");

        confirm.showAndWait().ifPresent(response -> {

            if (response.getButtonData().isCancelButton()) {
                return;
            }

            try (Connection conn = DatabaseManager.getConnection()) {

                conn.setAutoCommit(false);

                // Delete one-time services
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM onetimeservices WHERE CustomerID = ?")) {
                    stmt.setInt(1, customerId);
                    stmt.executeUpdate();
                }

                //Delete recurring services
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM recurringservices WHERE CustomerID = ?")) {
                    stmt.setInt(1, customerId);
                    stmt.executeUpdate();
                }

                // Delete the customer
                try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM customers WHERE CustomerID = ?")) {
                    stmt.setInt(1, customerId);
                    stmt.executeUpdate();
                }

                conn.commit();
                //Show confirmation of deletion
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION,
                    "Customer and all related services deleted successfully.").show();

                NavigationController.showMainMenu();

            } 
            catch (Exception ex) {
                ex.printStackTrace();
                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.ERROR,
                        "Error deleting customer."
                ).show();
            }
        });
    }
    //Deleted selected service while in customer view
    private void deleteSelectedService() {
        //Cannot delete if not selected
        Integer serviceId = upcomingTable.getSelectedServiceId();
        if (serviceId == null) {
            new Alert(Alert.AlertType.ERROR, "No service selected.").show();
            return;
        }
        //Confirm delete for safety purposes
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,"Delete this service order?");
        confirm.setHeaderText("Confirm Delete");

        confirm.showAndWait().ifPresent(response -> {
            if (response.getButtonData().isCancelButton()) return;

            try (Connection conn = DatabaseManager.getConnection()) {
                //Run SQL delete command
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM onetimeservices WHERE ServiceID = ?");
                stmt.setInt(1, serviceId);
                stmt.executeUpdate();
                //Confirmation of deletion
                new Alert(Alert.AlertType.INFORMATION, "Service deleted.").show();

                // Refresh the table
                upcomingTable.clear();
                loadUpcomingServices();

            } 
            catch (Exception ex) {
                ex.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Error deleting service.").show();
            }
        });
    }
    //Run methods to build page
    public CustomerView(int customerId) {
        this.customerId = customerId;

        buildUI();
        loadCustomerInfo();
        loadUpcomingServices();
        loadCompletedServices();
    }

    private void buildUI() {

        // Top bar for UI
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        //Back to Schedule View
        Button btnHome = new Button("Back to Schedule");
        btnHome.getStyleClass().addAll("home-button", "red");
        btnHome.setOnAction(e -> NavigationController.showMainMenu());
        //Create one time service button
        Button addOneTimeBtn = new Button("Add One-Time Service");
        addOneTimeBtn.getStyleClass().addAll("top-button", "green");
        addOneTimeBtn.setOnAction(e -> NavigationController.showOneTimeService(customerId));
        //Create recurring service button
        Button btnAddRecurring = new Button("Add Recurring Service");
        btnAddRecurring.getStyleClass().addAll("top-button", "blue");
        btnAddRecurring.setOnAction(e -> NavigationController.showRecurringService(customerId));
        //Delete customer
        Button deleteBtn = new Button("Delete Customer");
        deleteBtn.getStyleClass().addAll("top-button", "red");
        deleteBtn.setOnAction(e -> deleteCustomer());
        //Delete service order
        Button deleteServiceBtn = new Button("Delete Selected Service");
        deleteServiceBtn.getStyleClass().addAll("top-button", "red");
        deleteServiceBtn.setDisable(true); // disabled until a row is selected
        deleteServiceBtn.setOnAction(e -> deleteSelectedService());
        
        upcomingTable.getTableView().getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
        deleteServiceBtn.setDisable(newSel == null);
        });
        topBar.getChildren().addAll(btnHome, addOneTimeBtn, btnAddRecurring, deleteBtn);

        // Customer Info Grid
        GridPane info = new GridPane();
        info.setPadding(new Insets(20));
        info.setHgap(20);
        info.setVgap(10);

        info.add(new Label("Customer Name:"), 0, 0);
        info.add(labelName, 1, 0);

        info.add(new Label("Account Number:"), 0, 1);
        info.add(labelAccount, 1, 1);

        info.add(new Label("Address:"), 0, 2);
        info.add(labelAddress, 1, 2);

        info.add(new Label("Phone Number:"), 0, 3);
        info.add(labelPhone, 1, 3);

        info.add(new Label("Email Address:"), 0, 4);
        info.add(labelEmail, 1, 4);

        labelBalance.setStyle("-fx-background-color: #F06292; -fx-text-fill: white; -fx-padding: 5;");
        info.add(labelBalance, 0, 5);

        VBox topSection = new VBox(10, topBar, info);
        this.setTop(topSection);

        // Service Tables
        VBox tables = new VBox(20);
        tables.setPadding(new Insets(20));
        tables.getChildren().add(deleteServiceBtn);
        tables.getChildren().add(upcomingTable);
        tables.getChildren().add(completedTable);

        this.setCenter(tables);
    }

    // Load customer info
    private void loadCustomerInfo() {
        try (Connection conn = DatabaseManager.getConnection()) {

            String sql = "SELECT * FROM customers WHERE CustomerID = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                labelName.setText(rs.getString("FirstName") + " " + rs.getString("LastName"));
                labelAccount.setText(String.valueOf(customerId));
                labelAddress.setText(rs.getString("HomeAddr"));
                labelPhone.setText(rs.getString("PhoneNum"));
                labelEmail.setText(rs.getString("EmailAddr"));
            }

        } 
        catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Load upcoming services 
    private void loadUpcomingServices() {
        try (Connection conn = DatabaseManager.getConnection()) {

            // One-time services within next 30 days
            String sqlOneTime = """
                SELECT o.ServiceID, s.ServiceName, o.ServiceDate, o.Technician, o.Price
                FROM onetimeservices o
                JOIN services s ON o.ServiceID = s.ServiceID
                WHERE o.CustomerID = ?
                AND o.ServiceDate BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
                ORDER BY o.ServiceDate ASC
            """;

            PreparedStatement stmt1 = conn.prepareStatement(sqlOneTime);
            stmt1.setInt(1, customerId);
            ResultSet rs1 = stmt1.executeQuery();


            //Add data to upcoming table
            while (rs1.next()) {
                upcomingTable.addRow(
                    rs1.getInt("ServiceID"),
                    rs1.getString("ServiceName"),
                    formatDate(rs1.getString("ServiceDate")),
                    rs1.getString("Technician"),
                    "$" + String.format("%.2f", rs1.getDouble("Price"))
                );
            }



            // Recurring services - NextServiceDate
            String sqlRecurring = """
                SELECT r.RecurrID, r.ServiceID, s.ServiceName, r.NextServiceDate, r.Frequency, r.Price
                FROM recurringservices r
                JOIN services s ON r.ServiceID = s.ServiceID
                WHERE r.CustomerID = ?
                AND r.NextServiceDate BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
                ORDER BY r.NextServiceDate ASC
            """;

            PreparedStatement stmt2 = conn.prepareStatement(sqlRecurring);
            stmt2.setInt(1, customerId);
            ResultSet rs2 = stmt2.executeQuery();


            //add data to upcoming table

            while (rs2.next()) {
                upcomingTable.addRow(
                    rs2.getInt("ServiceID"),   
                    rs2.getString("ServiceName"),
                    formatDate(rs2.getString("NextServiceDate")),
                    rs2.getString("Frequency"),
                    "$" + String.format("%.2f", rs2.getDouble("Price"))
                );
            }



        } 
        catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Load past services (Will represent completed services until project is expanded in the future)
    private void loadCompletedServices() {
        try (Connection conn = DatabaseManager.getConnection()) {

            // One-time services in the past
            String sqlOneTime = """
                SELECT o.ServiceID, s.ServiceName, o.ServiceDate, o.Technician, o.Price
                FROM onetimeservices o
                JOIN services s ON o.ServiceID = s.ServiceID
                WHERE o.CustomerID = ?
                AND o.ServiceDate < CURDATE()
                ORDER BY o.ServiceDate DESC
            """;

            PreparedStatement stmt1 = conn.prepareStatement(sqlOneTime);
            stmt1.setInt(1, customerId);
            ResultSet rs1 = stmt1.executeQuery();
            //add data to completed table
            while (rs1.next()) {
                completedTable.addRow(
                    rs1.getInt("ServiceID"),
                    rs1.getString("ServiceName"),
                    formatDate(rs1.getString("ServiceDate")),
                    rs1.getString("Technician"),
                    "$" + String.format("%.2f", rs1.getDouble("Price"))
                );
            }

            // Recurring services in the past
            String sqlRecurring = """
                SELECT r.RecurrID, r.ServiceID, s.ServiceName, r.NextServiceDate, r.Frequency, r.Price
                FROM recurringservices r
                JOIN services s ON r.ServiceID = s.ServiceID
                WHERE r.CustomerID = ?
                AND r.NextServiceDate < CURDATE()
                ORDER BY r.NextServiceDate DESC
            """;

            PreparedStatement stmt2 = conn.prepareStatement(sqlRecurring);
            stmt2.setInt(1, customerId);
            ResultSet rs2 = stmt2.executeQuery();

            //Add found data to completed table
            while (rs2.next()) {
                completedTable.addRow(
                    rs2.getInt("ServiceID"),
                    rs2.getString("ServiceName"),
                    formatDate(rs2.getString("NextServiceDate")),
                    rs2.getString("Frequency"),
                    "$" + String.format("%.2f", rs2.getDouble("Price"))
                );
            }

        } 
        catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}