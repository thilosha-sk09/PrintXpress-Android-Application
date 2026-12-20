package com.printxpress.app.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.printxpress.app.model.Category;
import com.printxpress.app.model.Product;
import com.printxpress.app.model.ProductOption;

import java.util.ArrayList;
import java.util.List;

public class ProductRepository {

    public static final int SORT_NAME = 0;
    public static final int SORT_PRICE_LOW = 1;
    public static final int SORT_PRICE_HIGH = 2;

    private static final String PRODUCT_SELECT =
            "SELECT p.product_id, p.category_id, p.name, p.description, p.base_price, p.unit_label, "
                    + "p.material, p.size, p.min_qty, p.max_qty, p.specs, c.name, c.emoji, c.color "
                    + "FROM products p JOIN categories c ON c.category_id = p.category_id ";

    private final DatabaseHelper helper;

    public ProductRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public List<Category> getCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT category_id, name, emoji, color, description FROM categories "
                + "ORDER BY category_id", null)) {
            while (c.moveToNext()) {
                Category cat = new Category();
                cat.id = c.getInt(0);
                cat.name = c.getString(1);
                cat.emoji = c.getString(2);
                cat.color = c.getString(3);
                cat.description = c.getString(4);
                list.add(cat);
            }
        }
        return list;
    }

    /**
     * Searches products. Pass 0 for categoryId to search everything, and null for
     * query/material/size to skip those filters.
     */
    public List<Product> search(int categoryId, String query, String material, String size, int sort) {
        StringBuilder sql = new StringBuilder(PRODUCT_SELECT).append("WHERE 1=1 ");
        List<String> args = new ArrayList<>();

        if (categoryId > 0) {
            sql.append("AND p.category_id = ? ");
            args.add(String.valueOf(categoryId));
        }
        if (query != null && !query.trim().isEmpty()) {
            sql.append("AND (p.name LIKE ? OR p.description LIKE ? OR c.name LIKE ?) ");
            String like = "%" + query.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (material != null) {
            sql.append("AND p.material = ? ");
            args.add(material);
        }
        if (size != null) {
            sql.append("AND p.size = ? ");
            args.add(size);
        }

        switch (sort) {
            case SORT_PRICE_LOW:
                sql.append("ORDER BY p.base_price ASC");
                break;
            case SORT_PRICE_HIGH:
                sql.append("ORDER BY p.base_price DESC");
                break;
            default:
                sql.append("ORDER BY p.name COLLATE NOCASE ASC");
        }
        return queryProducts(sql.toString(), args.toArray(new String[0]));
    }

    /** The products customers order most, falling back to catalogue order for new installs. */
    public List<Product> getPopular(int limit) {
        String sql = PRODUCT_SELECT
                + "ORDER BY (SELECT COUNT(*) FROM orders o WHERE o.product_id = p.product_id) DESC, p.product_id "
                + "LIMIT " + limit;
        return queryProducts(sql, null);
    }

    public Product getById(int productId) {
        List<Product> list = queryProducts(PRODUCT_SELECT + "WHERE p.product_id = ?",
                new String[]{String.valueOf(productId)});
        return list.isEmpty() ? null : list.get(0);
    }

    /** Distinct materials or sizes in a category, used to fill the filter drop-downs. */
    public List<String> getDistinct(String column, int categoryId) {
        if (!column.equals("material") && !column.equals("size")) {
            throw new IllegalArgumentException("Unsupported column: " + column);
        }
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT " + column + " FROM products "
                + (categoryId > 0 ? "WHERE category_id = ? " : "") + "ORDER BY " + column;
        String[] args = categoryId > 0 ? new String[]{String.valueOf(categoryId)} : null;
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) list.add(c.getString(0));
        }
        return list;
    }

    public List<ProductOption> getOptions(int productId) {
        List<ProductOption> list = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT option_id, product_id, group_name, label, extra_price FROM product_options "
                        + "WHERE product_id = ? ORDER BY option_id", new String[]{String.valueOf(productId)})) {
            while (c.moveToNext()) {
                ProductOption o = new ProductOption();
                o.id = c.getInt(0);
                o.productId = c.getInt(1);
                o.group = c.getString(2);
                o.label = c.getString(3);
                o.extraPrice = c.getDouble(4);
                list.add(o);
            }
        }
        return list;
    }

    private List<Product> queryProducts(String sql, String[] args) {
        List<Product> list = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                Product p = new Product();
                p.id = c.getInt(0);
                p.categoryId = c.getInt(1);
                p.name = c.getString(2);
                p.description = c.getString(3);
                p.basePrice = c.getDouble(4);
                p.unitLabel = c.getString(5);
                p.material = c.getString(6);
                p.size = c.getString(7);
                p.minQty = c.getInt(8);
                p.maxQty = c.getInt(9);
                p.specs = c.getString(10);
                p.categoryName = c.getString(11);
                p.emoji = c.getString(12);
                p.color = c.getString(13);
                list.add(p);
            }
        }
        return list;
    }
}
