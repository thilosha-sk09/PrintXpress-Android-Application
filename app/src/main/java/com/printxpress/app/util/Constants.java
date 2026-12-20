package com.printxpress.app.util;

/** App-wide constants. Keeping them in one place avoids "magic strings" in the screens. */
public final class Constants {

    private Constants() { }

    /** When true, the order screen shows a button that pushes an order to its next status (for demos/testing). */
    public static final boolean DEMO_MODE = true;

    // intent extras
    public static final String EXTRA_PRODUCT_ID = "extra_product_id";
    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_CATEGORY_NAME = "extra_category_name";
    public static final String EXTRA_SEARCH_QUERY = "extra_search_query";
    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_PREFILL_IDENTIFIER = "extra_prefill_identifier";

    // order status values stored in the database
    public static final String STATUS_PLACED = "PLACED";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_PRINTING = "PRINTING";
    public static final String STATUS_READY = "READY";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public static final String FULFILMENT_PICKUP = "PICKUP";
    public static final String FULFILMENT_DELIVERY = "DELIVERY";

    // notification types
    public static final String NOTE_ORDER = "ORDER";
    public static final String NOTE_OFFER = "OFFER";

    // pricing rules (LKR)
    public static final double DELIVERY_FEE = 350.0;
    public static final double FREE_DELIVERY_ABOVE = 15000.0;

    // ordering rules
    public static final int LEAD_TIME_DAYS = 2;
    public static final int MAX_SCHEDULE_DAYS = 60;
    public static final int MAX_CUSTOM_TEXT = 200;
    public static final long MAX_ARTWORK_BYTES = 10L * 1024 * 1024; // 10 MB

    public static final String PICKUP_POINT = "PrintXpress Store, 45 Galle Road, Colombo 03 (Mon-Sat, 9am-6pm)";

    // support contacts
    public static final String SUPPORT_PHONE = "0112345678";
    public static final String SUPPORT_EMAIL = "support@printxpress.lk";
    public static final String SUPPORT_WHATSAPP = "94771234567";
}
