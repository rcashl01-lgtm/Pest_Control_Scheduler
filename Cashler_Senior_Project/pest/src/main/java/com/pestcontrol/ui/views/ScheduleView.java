package com.pestcontrol.ui.views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.pestcontrol.controllers.NavigationController;
import com.pestcontrol.database.DatabaseManager;
import com.pestcontrol.services.RecurringServiceGenerator;
import com.pestcontrol.ui.components.Appointment;
import com.pestcontrol.ui.components.TechnicianScheduleCard;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ScheduleView extends BorderPane {

    private HBox techColumns;
    private DatePicker datePicker;
    private final String headercolor = "#314964";

    public ScheduleView() {

        // Generate recurring service orders
        RecurringServiceGenerator.processDueRecurringServices();

        // Build UI shell
        buildUI();

        // Load today's appointments
        refreshTechnicianColumns(loadAppointmentsFor(LocalDate.now()));
    }


    // Load appointments for the day
    private Map<String, List<Appointment>> loadAppointmentsFor(LocalDate date) {

        Map<String, List<Appointment>> map = new HashMap<>();

        try (Connection conn = DatabaseManager.getConnection()) {

            // One time services
            String sqlOneTime = """
                SELECT 
                    o.ServiceID,
                    s.ServiceName,
                    o.ServiceDate,
                    o.ServiceTime,
                    o.Technician,
                    c.CustomerID,
                    CONCAT(c.FirstName, ' ', c.LastName) AS CustomerName,
                    c.HomeAddr AS Address,
                    c.PhoneNum AS Phone
                FROM onetimeservices o
                JOIN services s ON o.ServiceID = s.ServiceID
                JOIN customers c ON o.CustomerID = c.CustomerID
                WHERE o.ServiceDate = ?
                ORDER BY o.Technician, o.ServiceTime
            """;

            PreparedStatement stmt1 = conn.prepareStatement(sqlOneTime);
            stmt1.setString(1, date.toString());
            ResultSet rs1 = stmt1.executeQuery();

            while (rs1.next()) {
                String tech = rs1.getString("Technician");
                map.putIfAbsent(tech, new ArrayList<>());

                map.get(tech).add(new Appointment(
                    rs1.getInt("CustomerID"),
                    rs1.getString("CustomerName"),
                    rs1.getString("ServiceDate"),
                    rs1.getString("ServiceName"),
                    rs1.getString("Address"),
                    rs1.getString("Phone"),
                    rs1.getString("ServiceTime")
                ));
            }

            // Recurring services
            String sqlRecurring = """
                SELECT 
                    r.ServiceID,
                    s.ServiceName,
                    r.NextServiceDate AS ServiceDate,
                    r.ServiceTime,
                    r.Technician,
                    c.CustomerID,
                    CONCAT(c.FirstName, ' ', c.LastName) AS CustomerName,
                    c.HomeAddr AS Address,
                    c.PhoneNum AS Phone
                FROM recurringservices r
                JOIN services s ON r.ServiceID = s.ServiceID
                JOIN customers c ON r.CustomerID = c.CustomerID
                WHERE r.NextServiceDate = ?
                ORDER BY r.Technician, r.ServiceTime
            """;

            PreparedStatement stmt2 = conn.prepareStatement(sqlRecurring);
            stmt2.setString(1, date.toString());
            ResultSet rs2 = stmt2.executeQuery();

            while (rs2.next()) {
                String tech = rs2.getString("Technician");
                map.putIfAbsent(tech, new ArrayList<>());

                map.get(tech).add(new Appointment(
                    rs2.getInt("CustomerID"),
                    rs2.getString("CustomerName"),
                    rs2.getString("ServiceDate"),
                    rs2.getString("ServiceName"),
                    rs2.getString("Address"),
                    rs2.getString("Phone"),
                    rs2.getString("ServiceTime")
                ));
            }

        } 
        catch (Exception ex) {
            ex.printStackTrace();
        }

        return map;
    }

    // Refresh tech columns
    private void refreshTechnicianColumns(Map<String, List<Appointment>> techMap) {
        techColumns.getChildren().clear();

        // Show message if no appointments
        if (techMap.isEmpty()) {
            Label emptyMessage = new Label("No appointments scheduled for this day.");
            emptyMessage.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: gray;");
            techColumns.setAlignment(Pos.CENTER); 
            techColumns.getChildren().add(emptyMessage);
            return;
        }

        // Reset alignment for normal schedule view
        techColumns.setAlignment(Pos.TOP_LEFT);

        for (String techName : techMap.keySet()) {
            List<Appointment> appts = techMap.get(techName);
            appts.sort(Comparator.comparing(Appointment::getParsedTime)); // Sort appointments by time
            techColumns.getChildren().add(new TechnicianScheduleCard(techName, appts, headercolor)
            );
        }
    }

    // Build UI
    private void buildUI() {

        // Top bar
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(15));
        topBar.setAlignment(Pos.CENTER);

        Button btnAddCustomer = new Button("Add New Customer");
        btnAddCustomer.getStyleClass().addAll("top-button", "blue");

        Button btnOneTime = new Button("One-Time Service");
        btnOneTime.getStyleClass().addAll("top-button", "green");

        Button btnRecurring = new Button("Recurring Service");
        btnRecurring.getStyleClass().addAll("top-button", "pink");

        Button newServicebtn = new Button("Manage Services");
        newServicebtn.getStyleClass().addAll("top-button", "orange");

        btnAddCustomer.setOnAction(e -> NavigationController.showAddCustomer());
        btnOneTime.setOnAction(e -> NavigationController.showOneTimeService());
        btnRecurring.setOnAction(e -> NavigationController.showRecurringService());
        newServicebtn.setOnAction(e -> NavigationController.showCreateService());

        // Date Picker
        datePicker = new DatePicker(LocalDate.now());
        datePicker.setStyle("-fx-font-size: 14px; -fx-border-color: #4a90e2; -fx-border-width: 2;");

        datePicker.valueProperty().addListener((obs, oldDate, newDate) -> {
            refreshTechnicianColumns(loadAppointmentsFor(newDate));
        });

        topBar.getChildren().addAll(btnAddCustomer, btnRecurring, btnOneTime, newServicebtn, datePicker);
        this.setTop(topBar);

        // Sidebar
        VBox sidebar = new VBox(20);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);

        Label logo = new Label("PCM");
        logo.getStyleClass().add("logo");

        Button btnSearch = new Button("Customer Search");

        sidebar.getChildren().addAll(logo, btnSearch);
        this.setLeft(sidebar);

        btnSearch.setOnAction(e -> NavigationController.showCustomerSearch());

        // Technician columns container
        techColumns = new HBox(20);
        techColumns.setPadding(new Insets(20));

        this.setCenter(techColumns);
    }
}