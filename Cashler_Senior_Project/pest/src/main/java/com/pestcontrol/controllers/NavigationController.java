package com.pestcontrol.controllers;

import com.pestcontrol.ui.views.AddCustomerView;
import com.pestcontrol.ui.views.CustomerSearchView;
import com.pestcontrol.ui.views.CustomerView;
import com.pestcontrol.ui.views.OneTimeServiceView;
import com.pestcontrol.ui.views.RecurringServicesView;
import com.pestcontrol.ui.views.ScheduleView;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class NavigationController {

    private static Stage primaryStage;

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    // Helper method that loads stylesheet
    private static Scene makeScene(Parent root) {
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(
            NavigationController.class.getResource("/com/pestcontrol/styles.css").toExternalForm()
        );
        return scene;
    }
    //Methods for navigating to a page
    //For custoemr search
    public static void showCustomerSearch() {
        primaryStage.setScene(makeScene(new CustomerSearchView()));
    }
    //For customer view page
    public static void showCustomerView(int customerId) {
        primaryStage.setScene(makeScene(new CustomerView(customerId)));
    }
    //For schedule view page
    public static void showMainMenu() {
        primaryStage.setScene(makeScene(new ScheduleView()));
    }
    //For add customer page
    public static void showAddCustomer() {
        primaryStage.setScene(makeScene(new AddCustomerView()));
    }
    //For schedule view
    public static void showOneTimeService() {
        primaryStage.setScene(makeScene(new OneTimeServiceView()));
    }
    //For customer view
    public static void showOneTimeService(int customerId) {
        primaryStage.setScene(makeScene(new OneTimeServiceView(customerId)));
    }
    //For schedule view
    public static void showRecurringService() {
        primaryStage.setScene(makeScene(new RecurringServicesView()));
    }
    //For customer view
    public static void showRecurringService(int customerId) {
        primaryStage.setScene(makeScene(new RecurringServicesView(customerId)));
    }
    //For create service page
    public static void showCreateService() {
        primaryStage.setScene(makeScene(new com.pestcontrol.ui.views.CreateServiceView()));
    }
}