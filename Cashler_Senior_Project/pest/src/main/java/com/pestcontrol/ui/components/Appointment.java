package com.pestcontrol.ui.components;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

//Constructor class used mostly for TechnicianScheduleCard
public class Appointment {

    private final String customerName;
    private final String date;
    private final String serviceName;
    private final String address;
    private final String phone;
    private final String time;
    private final int customerId;

    public Appointment(
                    int customerId,
                    String customerName,
                    String date,
                    String serviceName,
                    String address,
                    String phone,
                    String time) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.date = date;
        this.serviceName = serviceName;
        this.address = address;
        this.phone = phone;
        this.time = time;
    }
    // Method to parse time string into LocalTime object for sorting
    public LocalTime getParsedTime() {
        String t = this.time.trim().toUpperCase();

        // Insert a space before AM/PM if missing
        if (t.matches(".*[AP]M") && !t.matches(".* [AP]M")) {
            t = t.replaceAll("([0-9])([AP]M)", "$1 $2");
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("h:mm a");
        return LocalTime.parse(t, fmt);
    }

    //Getters
    public int getCustomerId(){
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getDate() {
        return date;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public String getTime() {
        return time;
    }
}