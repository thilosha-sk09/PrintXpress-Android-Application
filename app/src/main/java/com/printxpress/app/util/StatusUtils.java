package com.printxpress.app.util;

import android.graphics.Color;

/** Everything about order statuses: the flow, the labels shown to the customer and the colours. */
public final class StatusUtils {

    private static final String[] FLOW = {
            Constants.STATUS_PLACED,
            Constants.STATUS_PROCESSING,
            Constants.STATUS_PRINTING,
            Constants.STATUS_READY,
            Constants.STATUS_COMPLETED
    };

    private StatusUtils() { }

    public static String[] flow() {
        return FLOW;
    }

    public static int indexOf(String status) {
        for (int i = 0; i < FLOW.length; i++) {
            if (FLOW[i].equals(status)) return i;
        }
        return -1;
    }

    /** Next status in the normal flow, or null when the order is finished or cancelled. */
    public static String next(String status) {
        int i = indexOf(status);
        if (i < 0 || i >= FLOW.length - 1) return null;
        return FLOW[i + 1];
    }

    /** The READY step reads differently for pickup and delivery orders. */
    public static String label(String status, String fulfilment) {
        boolean delivery = Constants.FULFILMENT_DELIVERY.equals(fulfilment);
        switch (status) {
            case Constants.STATUS_PLACED: return "Order placed";
            case Constants.STATUS_PROCESSING: return "Processing";
            case Constants.STATUS_PRINTING: return "Printing";
            case Constants.STATUS_READY: return delivery ? "Out for delivery" : "Ready for pickup";
            case Constants.STATUS_COMPLETED: return "Completed";
            case Constants.STATUS_CANCELLED: return "Cancelled";
            default: return status;
        }
    }

    /** Customers may change or cancel an order only before printing starts. */
    public static boolean canModify(String status) {
        return Constants.STATUS_PLACED.equals(status) || Constants.STATUS_PROCESSING.equals(status);
    }

    public static boolean isActive(String status) {
        return !Constants.STATUS_COMPLETED.equals(status) && !Constants.STATUS_CANCELLED.equals(status);
    }

    public static int color(String status) {
        switch (status) {
            case Constants.STATUS_PLACED: return Color.parseColor("#2563EB");
            case Constants.STATUS_PROCESSING: return Color.parseColor("#7C3AED");
            case Constants.STATUS_PRINTING: return Color.parseColor("#EA580C");
            case Constants.STATUS_READY: return Color.parseColor("#0E7490");
            case Constants.STATUS_COMPLETED: return Color.parseColor("#16A34A");
            default: return Color.parseColor("#DC2626");
        }
    }
}
