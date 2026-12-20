package com.printxpress.app.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Creates the SQLite database the first time the app runs and fills the
 * catalogue tables (categories, products, promotions, FAQs, gallery).
 * Customer data (users, orders...) starts empty.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "printxpress.db";
    private static final int DB_VERSION = 1;

    private static DatabaseHelper instance;

    /** One shared helper for the whole app - avoids opening several connections. */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users ("
                + "user_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "full_name TEXT NOT NULL,"
                + "email TEXT UNIQUE,"
                + "phone TEXT UNIQUE,"
                + "password_hash TEXT NOT NULL,"
                + "salt TEXT NOT NULL,"
                + "created_at TEXT NOT NULL)");

        db.execSQL("CREATE TABLE addresses ("
                + "address_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,"
                + "label TEXT NOT NULL,"
                + "street TEXT NOT NULL,"
                + "city TEXT NOT NULL,"
                + "postal_code TEXT NOT NULL,"
                + "is_default INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE categories ("
                + "category_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL UNIQUE,"
                + "emoji TEXT NOT NULL,"
                + "color TEXT NOT NULL,"
                + "description TEXT)");

        db.execSQL("CREATE TABLE products ("
                + "product_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "category_id INTEGER NOT NULL REFERENCES categories(category_id),"
                + "name TEXT NOT NULL,"
                + "description TEXT,"
                + "base_price REAL NOT NULL CHECK(base_price >= 0),"
                + "unit_label TEXT NOT NULL,"
                + "material TEXT NOT NULL,"
                + "size TEXT NOT NULL,"
                + "min_qty INTEGER NOT NULL DEFAULT 1,"
                + "max_qty INTEGER NOT NULL DEFAULT 1000,"
                + "specs TEXT)");

        db.execSQL("CREATE TABLE product_options ("
                + "option_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "product_id INTEGER NOT NULL REFERENCES products(product_id) ON DELETE CASCADE,"
                + "group_name TEXT NOT NULL,"
                + "label TEXT NOT NULL,"
                + "extra_price REAL NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE orders ("
                + "order_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,"
                + "product_id INTEGER NOT NULL REFERENCES products(product_id),"
                + "quantity INTEGER NOT NULL CHECK(quantity > 0),"
                + "custom_text TEXT,"
                + "artwork_uri TEXT,"
                + "fulfilment TEXT NOT NULL CHECK(fulfilment IN ('PICKUP','DELIVERY')),"
                + "address_id INTEGER REFERENCES addresses(address_id),"
                + "scheduled_date TEXT NOT NULL,"
                + "status TEXT NOT NULL,"
                + "unit_price REAL NOT NULL,"
                + "discount REAL NOT NULL DEFAULT 0,"
                + "delivery_fee REAL NOT NULL DEFAULT 0,"
                + "total_price REAL NOT NULL,"
                + "promo_code TEXT,"
                + "notes TEXT,"
                + "created_at TEXT NOT NULL,"
                + "updated_at TEXT NOT NULL)");

        db.execSQL("CREATE TABLE order_options ("
                + "order_id INTEGER NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,"
                + "option_id INTEGER NOT NULL REFERENCES product_options(option_id),"
                + "PRIMARY KEY (order_id, option_id))");

        db.execSQL("CREATE TABLE saved_designs ("
                + "design_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,"
                + "title TEXT NOT NULL,"
                + "text_content TEXT,"
                + "artwork_uri TEXT,"
                + "created_at TEXT NOT NULL)");

        db.execSQL("CREATE TABLE notifications ("
                + "notification_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "user_id INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,"
                + "title TEXT NOT NULL,"
                + "message TEXT NOT NULL,"
                + "type TEXT NOT NULL,"
                + "is_read INTEGER NOT NULL DEFAULT 0,"
                + "created_at TEXT NOT NULL)");

        db.execSQL("CREATE TABLE promotions ("
                + "promo_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "code TEXT NOT NULL UNIQUE,"
                + "title TEXT NOT NULL,"
                + "description TEXT,"
                + "discount_percent REAL NOT NULL CHECK(discount_percent > 0 AND discount_percent <= 100),"
                + "min_qty INTEGER NOT NULL DEFAULT 1,"
                + "valid_until TEXT NOT NULL,"
                + "is_seasonal INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE faqs ("
                + "faq_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "question TEXT NOT NULL,"
                + "answer TEXT NOT NULL)");

        db.execSQL("CREATE TABLE gallery_items ("
                + "item_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "category_id INTEGER NOT NULL REFERENCES categories(category_id),"
                + "title TEXT NOT NULL,"
                + "description TEXT)");

        db.execSQL("CREATE INDEX idx_orders_user ON orders(user_id)");
        db.execSQL("CREATE INDEX idx_products_category ON products(category_id)");
        db.execSQL("CREATE INDEX idx_notifications_user ON notifications(user_id)");

        SeedData.populate(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Only version 1 exists. When the schema changes, add migration steps here.
    }
}
