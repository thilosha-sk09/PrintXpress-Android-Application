package com.printxpress.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.printxpress.app.model.Address;

import java.util.ArrayList;
import java.util.List;

public class AddressRepository {

    private final DatabaseHelper helper;

    public AddressRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public List<Address> getForUser(int userId) {
        List<Address> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT address_id, user_id, label, street, city, postal_code, is_default "
                + "FROM addresses WHERE user_id = ? ORDER BY is_default DESC, address_id",
                new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                Address a = new Address();
                a.id = c.getInt(0);
                a.userId = c.getInt(1);
                a.label = c.getString(2);
                a.street = c.getString(3);
                a.city = c.getString(4);
                a.postalCode = c.getString(5);
                a.isDefault = c.getInt(6) == 1;
                list.add(a);
            }
        }
        return list;
    }

    /** Adds a new address, or updates it when {@code a.id} is set. The first address becomes the default. */
    public boolean save(Address a) {
        SQLiteDatabase db = helper.getWritableDatabase();
        boolean makeDefault = a.isDefault || (a.id == 0 && getForUser(a.userId).isEmpty());

        db.beginTransaction();
        try {
            if (makeDefault) {
                db.execSQL("UPDATE addresses SET is_default = 0 WHERE user_id = ?", new Object[]{a.userId});
            }
            ContentValues v = new ContentValues();
            v.put("user_id", a.userId);
            v.put("label", a.label.trim());
            v.put("street", a.street.trim());
            v.put("city", a.city.trim());
            v.put("postal_code", a.postalCode.trim());
            v.put("is_default", makeDefault ? 1 : 0);

            long result;
            if (a.id == 0) {
                result = db.insert("addresses", null, v);
            } else {
                result = db.update("addresses", v, "address_id = ?", new String[]{String.valueOf(a.id)});
            }
            if (result <= 0) return false;
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    /** Returns false when the address is attached to an order and so cannot be removed. */
    public boolean delete(int addressId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try (Cursor c = db.rawQuery("SELECT 1 FROM orders WHERE address_id = ? LIMIT 1",
                new String[]{String.valueOf(addressId)})) {
            if (c.moveToFirst()) return false;
        }
        return db.delete("addresses", "address_id = ?", new String[]{String.valueOf(addressId)}) == 1;
    }
}
