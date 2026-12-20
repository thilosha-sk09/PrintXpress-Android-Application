package com.printxpress.app.model;

public class ProductOption {
    public int id;
    public int productId;
    public String group;       // e.g. "Paper type", "Finish"
    public String label;
    public double extraPrice;  // added to the unit price

    @Override
    public String toString() {
        return extraPrice > 0 ? label + "  (+" + (int) extraPrice + ")" : label;
    }
}
