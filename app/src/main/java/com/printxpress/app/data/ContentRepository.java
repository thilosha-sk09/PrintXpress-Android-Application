package com.printxpress.app.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.printxpress.app.model.Faq;
import com.printxpress.app.model.GalleryItem;
import com.printxpress.app.model.Promotion;
import com.printxpress.app.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

/** Read-only content: promotions, FAQs and the sample design gallery. */
public class ContentRepository {

    private final DatabaseHelper helper;

    public ContentRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Promotions that have not expired yet. */
    public List<Promotion> getActivePromotions() {
        List<Promotion> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT promo_id, code, title, description, discount_percent, min_qty, "
                + "valid_until, is_seasonal FROM promotions WHERE valid_until >= ? "
                + "ORDER BY is_seasonal DESC, discount_percent DESC",
                new String[]{DateUtils.toDb(DateUtils.today())})) {
            while (c.moveToNext()) {
                list.add(readPromo(c));
            }
        }
        return list;
    }

    /** Finds a promotion by code regardless of expiry, so the caller can explain why it failed. */
    public Promotion findPromo(String code) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT promo_id, code, title, description, discount_percent, min_qty, "
                + "valid_until, is_seasonal FROM promotions WHERE code = ?",
                new String[]{code.trim().toUpperCase()})) {
            return c.moveToFirst() ? readPromo(c) : null;
        }
    }

    private Promotion readPromo(Cursor c) {
        Promotion p = new Promotion();
        p.id = c.getInt(0);
        p.code = c.getString(1);
        p.title = c.getString(2);
        p.description = c.getString(3);
        p.discountPercent = c.getDouble(4);
        p.minQty = c.getInt(5);
        p.validUntil = c.getString(6);
        p.seasonal = c.getInt(7) == 1;
        return p;
    }

    public List<Faq> getFaqs() {
        List<Faq> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT faq_id, question, answer FROM faqs ORDER BY faq_id", null)) {
            while (c.moveToNext()) {
                Faq f = new Faq();
                f.id = c.getInt(0);
                f.question = c.getString(1);
                f.answer = c.getString(2);
                list.add(f);
            }
        }
        return list;
    }

    public List<GalleryItem> getGallery() {
        List<GalleryItem> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT g.item_id, g.title, g.description, g.category_id, c.name, c.emoji, c.color "
                + "FROM gallery_items g JOIN categories c ON c.category_id = g.category_id ORDER BY g.item_id", null)) {
            while (c.moveToNext()) {
                GalleryItem g = new GalleryItem();
                g.id = c.getInt(0);
                g.title = c.getString(1);
                g.description = c.getString(2);
                g.categoryId = c.getInt(3);
                g.categoryName = c.getString(4);
                g.emoji = c.getString(5);
                g.color = c.getString(6);
                list.add(g);
            }
        }
        return list;
    }
}
