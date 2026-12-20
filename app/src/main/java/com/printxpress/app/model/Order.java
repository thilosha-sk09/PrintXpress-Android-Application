package com.printxpress.app.model;

import java.util.Locale;

public class Order {
    public int id;
    public int userId;
    public int productId;
    public int quantity;
    public String customText;
    public String artworkUri;
    public String fulfilment;
    public int addressId;          // 0 when it is a pickup order
    public String scheduledDate;
    public String status;
    public double unitPrice;
    public double discount;
    public double deliveryFee;
    public double total;
    public String promoCode;
    public String notes;
    public String createdAt;
    public String updatedAt;

    // joined data used when displaying
    public String productName;
    public String categoryEmoji;
    public String categoryColor;
    public String optionsSummary;
    public String addressText;

    public String orderNumber() {
        return String.format(Locale.US, "PX-%05d", id);
    }

    public double subtotal() {
        return unitPrice * quantity;
    }
}
