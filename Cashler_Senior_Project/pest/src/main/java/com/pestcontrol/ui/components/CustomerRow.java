package com.pestcontrol.ui.components;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

//Constructor to show customers in rows for customer search in cases where search yields no match
public class CustomerRow {

    private final StringProperty id;
    private final StringProperty name;
    private final StringProperty phone;

    public CustomerRow(String id, String name, String phone) {
        this.id = new SimpleStringProperty(id);
        this.name = new SimpleStringProperty(name);
        this.phone = new SimpleStringProperty(phone);
    }

    public StringProperty idProperty() { 
        return id; 
    }
    public StringProperty nameProperty() { 
        return name;
    }
    public StringProperty phoneProperty() {
        return phone; 
    }
}