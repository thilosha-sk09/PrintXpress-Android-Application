package com.printxpress.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.printxpress.app.model.Order;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    public static final String FILTER_ALL = "ALL";
    public static final String FILTER_ACTIVE = "ACTIVE";
    public static final String FILTER_COMPLETED = "COMPLETED";
    public static final String FILTER_CANCELLED = "CANCELLED";

    private static final String ORDER_SELECT =
            "SELECT o.order_id, o.user_id, o.product_id, o.quantity, o.custom_text, o.artwork_uri, o.fulfilment, "
                    + "o.address_id, o.scheduled_date, o.status, o.unit_price, o.discount, o.delivery_fee, "
                    + "o.total_price, o.promo_code, o.notes, o.created_at, o.updated_at, "
                    + "p.name, c.emoji, c.color, a.label, a.street, a.city, a.postal_code "
                    + "FROM orders o "
                    + "JOIN products p ON p.product_id = o.product_id "
                    + "JOIN categories c ON c.category_id = p.category_id "
                    + "LEFT JOIN addresses a ON a.address_id = o.address_id ";

    private final DatabaseHelper helper;

    public OrderRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /**
     * Saves the order and its chosen options together. If anything fails nothing is saved.
     * Returns the new order id or -1.
     */
    public long place(Order o, List<Integer> optionIds) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            String now = DateUtils.nowStamp();
            ContentValues v = new ContentValues();
            v.put("user_id", o.userId);
            v.put("product_id", o.productId);
            v.put("quantity", o.quantity);
            v.put("custom_text", o.customText);
            v.put("artwork_uri", o.artworkUri);
            v.put("fulfilment", o.fulfilment);
            if (o.addressId > 0) v.put("address_id", o.addressId);
            v.put("scheduled_date", o.scheduledDate);
            v.put("status", Constants.STATUS_PLACED);
            v.put("unit_price", o.unitPrice);
            v.put("discount", o.discount);
            v.put("delivery_fee", o.deliveryFee);
            v.put("total_price", o.total);
            v.put("promo_code", o.promoCode);
            v.put("notes", o.notes);
            v.put("created_at", now);
            v.put("updated_at", now);

            long orderId = db.insertOrThrow("orders", null, v);
            for (int optionId : optionIds) {
                ContentValues ov = new ContentValues();
                ov.put("order_id", orderId);
                ov.put("option_id", optionId);
                db.insertOrThrow("order_options", null, ov);
            }
            db.setTransactionSuccessful();
            return orderId;
        } catch (SQLException e) {
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    public List<Order> getForUser(int userId, String filter) {
        String where = "WHERE o.user_id = ? ";
        if (FILTER_ACTIVE.equals(filter)) {
            where += "AND o.status NOT IN ('COMPLETED','CANCELLED') ";
        } else if (FILTER_COMPLETED.equals(filter)) {
            where += "AND o.status = 'COMPLETED' ";
        } else if (FILTER_CANCELLED.equals(filter)) {
            where += "AND o.status = 'CANCELLED' ";
        }

        List<Order> list = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                ORDER_SELECT + where + "ORDER BY o.order_id DESC", new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                list.add(read(c));
            }
        }
        return list;
    }

    /** Loads one order. The userId check makes sure a customer can only open their own orders. */
    public Order getById(int orderId, int userId) {
        Order order = null;
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                ORDER_SELECT + "WHERE o.order_id = ? AND o.user_id = ?",
                new String[]{String.valueOf(orderId), String.valueOf(userId)})) {
            if (c.moveToFirst()) order = read(c);
        }
        if (order != null) order.optionsSummary = optionsSummary(orderId);
        return order;
    }

    private String optionsSummary(int orderId) {
        StringBuilder sb = new StringBuilder();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT po.group_name, po.label FROM order_options oo "
                        + "JOIN product_options po ON po.option_id = oo.option_id "
                        + "WHERE oo.order_id = ? ORDER BY po.option_id", new String[]{String.valueOf(orderId)})) {
            while (c.moveToNext()) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(c.getString(0)).append(": ").append(c.getString(1));
            }
        }
        return sb.toString();
    }

    public boolean updateStatus(int orderId, String status) {
        ContentValues v = new ContentValues();
        v.put("status", status);
        v.put("updated_at", DateUtils.nowStamp());
        return helper.getWritableDatabase().update("orders", v, "order_id = ?",
                new String[]{String.valueOf(orderId)}) == 1;
    }

    /** Only orders that have not started printing can be moved to a new date. */
    public boolean reschedule(int orderId, String newDate) {
        ContentValues v = new ContentValues();
        v.put("scheduled_date", newDate);
        v.put("updated_at", DateUtils.nowStamp());
        return helper.getWritableDatabase().update("orders", v,
                "order_id = ? AND status IN ('PLACED','PROCESSING')",
                new String[]{String.valueOf(orderId)}) == 1;
    }

    /** Same rule as rescheduling: cancelling is blocked once printing begins. */
    public boolean cancel(int orderId) {
        ContentValues v = new ContentValues();
        v.put("status", Constants.STATUS_CANCELLED);
        v.put("updated_at", DateUtils.nowStamp());
        return helper.getWritableDatabase().update("orders", v,
                "order_id = ? AND status IN ('PLACED','PROCESSING')",
                new String[]{String.valueOf(orderId)}) == 1;
    }

    private Order read(Cursor c) {
        Order o = new Order();
        o.id = c.getInt(0);
        o.userId = c.getInt(1);
        o.productId = c.getInt(2);
        o.quantity = c.getInt(3);
        o.customText = c.getString(4);
        o.artworkUri = c.getString(5);
        o.fulfilment = c.getString(6);
        o.addressId = c.isNull(7) ? 0 : c.getInt(7);
        o.scheduledDate = c.getString(8);
        o.status = c.getString(9);
        o.unitPrice = c.getDouble(10);
        o.discount = c.getDouble(11);
        o.deliveryFee = c.getDouble(12);
        o.total = c.getDouble(13);
        o.promoCode = c.getString(14);
        o.notes = c.getString(15);
        o.createdAt = c.getString(16);
        o.updatedAt = c.getString(17);
        o.productName = c.getString(18);
        o.categoryEmoji = c.getString(19);
        o.categoryColor = c.getString(20);
        if (!c.isNull(21)) {
            o.addressText = c.getString(21) + ": " + c.getString(22) + ", " + c.getString(23) + " " + c.getString(24);
        }
        return o;
    }
}
