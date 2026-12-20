package com.printxpress.app.model;

public class Address {
    public int id;
    public int userId;
    public String label;       // Home, Office...
    public String street;
    public String city;
    public String postalCode;
    public boolean isDefault;

    public String fullText() {
        return street + ", " + city + " " + postalCode;
    }

    @Override
    public String toString() {
        return label + " - " + fullText();
    }
}
