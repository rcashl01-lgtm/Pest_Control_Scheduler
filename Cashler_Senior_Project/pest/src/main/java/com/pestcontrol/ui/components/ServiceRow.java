package com.pestcontrol.ui.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
//Constructor Class for creating rows in tables
public class ServiceRow {

    private final int serviceId;

    private final StringProperty service;
    private final StringProperty date;
    private final StringProperty tech;
    private final StringProperty price;

    public ServiceRow(int serviceId, String service, String date, String tech, String price) {
        this.serviceId = serviceId;
        this.service = new SimpleStringProperty(service);
        this.date = new SimpleStringProperty(date);
        this.tech = new SimpleStringProperty(tech);
        this.price = new SimpleStringProperty(price);
    }

    //Getters
    public int getServiceId() {
        return serviceId;
    }

    public StringProperty serviceProperty() { 
        return service; 
    }
    public StringProperty dateProperty() { 
        return date; 
    }
    public StringProperty techProperty() { 
        return tech; 
    }
    public StringProperty priceProperty() { 
        return price; 
    }
}