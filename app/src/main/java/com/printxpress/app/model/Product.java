package com.printxpress.app.model;

public class Product {
    public int id;
    public int categoryId;
    public String name;
    public String description;
    public double basePrice;
    public String unitLabel;   // card, flyer, banner...
    public String material;
    public String size;
    public int minQty;
    public int maxQty;
    public String specs;

    // filled in from the category table when listing
    public String categoryName;
    public String emoji;
    public String color;
}
