package com.pestcontrol.ui.components;

import java.util.List;

import com.pestcontrol.controllers.NavigationController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

//Creates the technician schedule on the main schedule page
public class TechnicianScheduleCard extends VBox {

    public TechnicianScheduleCard(String techName, List<Appointment> appointments, String color) {

        this.setSpacing(12);
        this.setPadding(new Insets(15));
        this.setPrefWidth(320);
        this.setStyle("""
            -fx-background-color: #ffffff;
            -fx-border-color: #d0d0d0;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
        """);

        // Header
        VBox header = new VBox(4);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 6;");

        Label nameLabel = new Label("Service Technician " + techName);
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label countLabel = new Label("You have " + appointments.size() + " appointment(s) today");
        countLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        header.getChildren().addAll(nameLabel, countLabel);
        this.getChildren().add(header);

        // Appointments stacked vertically
        for (Appointment appt : appointments) {
            this.getChildren().add(makeAppointmentBlock(appt));
        }
    }

    private VBox makeAppointmentBlock(Appointment appt) {

        VBox block = new VBox(4);
        block.setPadding(new Insets(10, 8, 10, 8));
        block.setStyle("""
            -fx-background-color: #f7f7f7;
            -fx-background-radius: 4;
        """);
        //Can click on the card to pull up customers account
        block.setOnMouseClicked(e -> {
            NavigationController.showCustomerView(appt.getCustomerId());
        });

        block.setStyle(block.getStyle() + "; -fx-cursor: hand;");

        // Time - is bold
        Label time = new Label(appt.getTime());
        time.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        // Customer name
        Label customer = new Label(appt.getCustomerName());
        customer.setStyle("-fx-font-size: 12px;");

        // Address
        HBox addressRow = new HBox(5);
        addressRow.getChildren().addAll(new Label("📍"), new Label(appt.getAddress()));

        // Service type
        Label service = new Label(appt.getServiceName());
        service.setStyle("-fx-font-size: 12px;");

        // Phone number
        HBox phoneRow = new HBox(5);
        phoneRow.getChildren().addAll(new Label("📞"), new Label(appt.getPhone()));

        block.getChildren().addAll(time, customer, addressRow, service, phoneRow);

        return block;
    }
}