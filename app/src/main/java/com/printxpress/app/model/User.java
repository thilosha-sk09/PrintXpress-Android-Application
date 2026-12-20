package com.printxpress.app.model;

public class User {
    public int id;
    public String fullName;
    public String email;   // may be null - customers can register with just a phone number
    public String phone;   // may be null
    public String createdAt;

    public String contactLine() {
        if (email != null && phone != null) return phone + "  |  " + email;
        return email != null ? email : (phone != null ? phone : "");
    }
}
