package com.printxpress.app.data;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.printxpress.app.util.DateUtils;

/** Catalogue data that ships with the app. */
final class SeedData {

    private SeedData() { }

    // category: name, emoji, colour, description
    private static final String[][] CATEGORIES = {
            {"Business Cards", "\uD83D\uDCBC", "#0E7490", "Make a strong first impression"},
            {"Flyers", "\uD83D\uDCC4", "#DB2777", "Promote events, menus and offers"},
            {"Posters", "\uD83D\uDDBC\uFE0F", "#7C3AED", "Large prints for walls and shop windows"},
            {"Banners", "\uD83D\uDEA9", "#EA580C", "Indoor and outdoor advertising"},
            {"Stickers", "\uD83C\uDFF7\uFE0F", "#16A34A", "Labels, logos and giveaways"},
            {"Mugs", "\u2615", "#B45309", "Custom mugs and drinkware"},
            {"T-Shirts", "\uD83D\uDC55", "#2563EB", "Team, event and brand apparel"}
    };

    // product: categoryIndex(1-based), name, description, price, unit, material, size, min, max, specs
    private static final Object[][] PRODUCTS = {
            {1, "Classic Business Card", "Standard double-sided card for everyday networking.", 15.0, "card", "Matte Paper", "90 x 55 mm", 100, 5000, "Double sided, full colour"},
            {1, "Premium Soft-Touch Card", "Velvety laminated finish that people remember.", 28.0, "card", "Soft-Touch Laminated", "90 x 55 mm", 100, 3000, "Double sided, full colour"},
            {1, "Square Mini Card", "Compact square card for creative brands.", 18.0, "card", "Art Card", "55 x 55 mm", 100, 3000, "Double sided, full colour"},
            {2, "A5 Promo Flyer", "Handy flyer for promotions and events.", 14.0, "flyer", "Gloss Paper", "A5", 100, 10000, "Full colour"},
            {2, "A4 Leaflet", "Room for detailed information and photos.", 28.0, "leaflet", "Matte Paper", "A4", 100, 5000, "Full colour"},
            {2, "DL Menu Flyer", "Slim flyer that suits menus and price lists.", 20.0, "flyer", "Art Paper", "DL (99 x 210 mm)", 100, 5000, "Full colour"},
            {3, "A3 Poster", "Great for notice boards and shop displays.", 450.0, "poster", "Gloss Paper", "A3", 1, 500, "Full colour, 170gsm base"},
            {3, "A2 Poster", "Eye-catching size for events and promotions.", 900.0, "poster", "Matte Paper", "A2", 1, 300, "Full colour"},
            {3, "A1 Display Poster", "Large format print for exhibitions.", 1600.0, "poster", "Photo Paper", "A1", 1, 100, "Full colour, photo quality"},
            {4, "Outdoor Flex Banner", "Weather-resistant banner for shopfronts.", 2400.0, "banner", "Flex", "3 x 6 ft", 1, 50, "Eyelets on all corners"},
            {4, "Roll-up Stand Banner", "Portable banner with carry bag.", 8500.0, "banner", "Vinyl", "2.5 x 6 ft", 1, 30, "Includes aluminium stand"},
            {4, "Mesh Fence Banner", "Wind-friendly mesh for fences and sites.", 3200.0, "banner", "Mesh PVC", "3 x 8 ft", 1, 50, "Eyelets every 50 cm"},
            {5, "Round Logo Stickers", "Round stickers for packaging and giveaways.", 18.0, "sticker", "Vinyl", "50 mm", 50, 5000, "Glossy finish"},
            {5, "A4 Sticker Sheet", "Full sheet you can cut or kiss-cut.", 350.0, "sheet", "Paper", "A4", 5, 500, "Matt or gloss"},
            {5, "Die-cut Vinyl Sticker", "Waterproof sticker cut to your shape.", 45.0, "sticker", "Waterproof Vinyl", "75 mm", 25, 2000, "Outdoor safe"},
            {6, "White Ceramic Mug", "Classic 11oz mug with a bright print.", 1100.0, "mug", "Ceramic", "11 oz", 1, 500, "Dishwasher safe print"},
            {6, "Magic Colour Mug", "Black mug that reveals your design when hot.", 1650.0, "mug", "Ceramic", "11 oz", 1, 300, "Heat-reveal print"},
            {6, "Travel Tumbler", "Insulated tumbler for coffee on the go.", 2400.0, "tumbler", "Stainless Steel", "16 oz", 1, 200, "Laser or colour print"},
            {7, "Round Neck Tee", "Soft everyday cotton T-shirt.", 2200.0, "shirt", "Cotton", "Unisex S-XXL", 1, 300, "Screen or heat-transfer print"},
            {7, "Polo Shirt", "Smart polo for staff uniforms.", 3200.0, "shirt", "Cotton Blend", "Unisex S-XXL", 1, 300, "Embroidery or print"},
            {7, "Dri-fit Sports Tee", "Breathable tee for teams and events.", 2800.0, "shirt", "Polyester", "Unisex S-XXL", 1, 300, "Sublimation print"}
    };

    static void populate(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            seedCategories(db);
            seedProducts(db);
            seedOptions(db);
            seedPromotions(db);
            seedFaqs(db);
            seedGallery(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private static void seedCategories(SQLiteDatabase db) {
        for (String[] c : CATEGORIES) {
            ContentValues v = new ContentValues();
            v.put("name", c[0]);
            v.put("emoji", c[1]);
            v.put("color", c[2]);
            v.put("description", c[3]);
            db.insert("categories", null, v);
        }
    }

    private static void seedProducts(SQLiteDatabase db) {
        for (Object[] p : PRODUCTS) {
            ContentValues v = new ContentValues();
            v.put("category_id", (Integer) p[0]);
            v.put("name", (String) p[1]);
            v.put("description", (String) p[2]);
            v.put("base_price", (Double) p[3]);
            v.put("unit_label", (String) p[4]);
            v.put("material", (String) p[5]);
            v.put("size", (String) p[6]);
            v.put("min_qty", (Integer) p[7]);
            v.put("max_qty", (Integer) p[8]);
            v.put("specs", (String) p[9]);
            db.insert("products", null, v);
        }
    }

    /** Every product in a category offers the same option groups. */
    private static void seedOptions(SQLiteDatabase db) {
        // category index -> groups. Each group: name, then label/extra pairs
        Object[][][] optionSets = {
                {}, // index 0 unused
                {{"Paper type", "300gsm Matte", 0.0, "350gsm Gloss", 3.0, "400gsm Cotton", 8.0},
                        {"Finish", "No lamination", 0.0, "Matt lamination", 2.0, "Spot UV", 5.0}},
                {{"Paper type", "130gsm Gloss", 0.0, "170gsm Matte", 2.0, "250gsm Art Card", 5.0},
                        {"Printing", "Single side", 0.0, "Double side", 4.0}},
                {{"Paper type", "170gsm Gloss", 0.0, "250gsm Satin", 60.0, "260gsm Photo Paper", 150.0},
                        {"Finish", "None", 0.0, "Lamination", 120.0}},
                {{"Material", "Flex 440gsm", 0.0, "Flex 510gsm", 300.0},
                        {"Finish", "Eyelets", 0.0, "Hemmed + eyelets", 250.0}},
                {{"Material", "Paper", 0.0, "Vinyl", 3.0, "Clear vinyl", 4.0},
                        {"Cut", "Kiss cut", 0.0, "Die cut", 3.0}},
                {{"Print style", "Single side", 0.0, "Wrap-around", 250.0},
                        {"Packaging", "Standard", 0.0, "Gift box", 180.0}},
                {{"Size", "S", 0.0, "M", 0.0, "L", 0.0, "XL", 60.0, "XXL", 120.0},
                        {"Print area", "Front only", 0.0, "Front and back", 650.0}}
        };

        for (int productId = 1; productId <= PRODUCTS.length; productId++) {
            int category = (Integer) PRODUCTS[productId - 1][0];
            for (Object[] group : optionSets[category]) {
                String groupName = (String) group[0];
                for (int i = 1; i < group.length; i += 2) {
                    ContentValues v = new ContentValues();
                    v.put("product_id", productId);
                    v.put("group_name", groupName);
                    v.put("label", (String) group[i]);
                    v.put("extra_price", (Double) group[i + 1]);
                    db.insert("product_options", null, v);
                }
            }
        }
    }

    private static void seedPromotions(SQLiteDatabase db) {
        addPromo(db, "WELCOME5", "Welcome offer", "5% off your first order", 5, 1, DateUtils.daysFromNow(365), false);
        addPromo(db, "BULK10", "Bulk order saver", "10% off when you order 500 or more items", 10, 500, DateUtils.daysFromNow(365), false);
        addPromo(db, "DEEPAVALI15", "Deepavali festive offer", "15% off festive designs and prints", 15, 1, DateUtils.daysFromNow(45), true);
        addPromo(db, "XMAS20", "Christmas season sale", "20% off orders of 100 or more items", 20, 100, DateUtils.daysFromNow(90), true);
    }

    private static void addPromo(SQLiteDatabase db, String code, String title, String desc,
                                 double percent, int minQty, String validUntil, boolean seasonal) {
        ContentValues v = new ContentValues();
        v.put("code", code);
        v.put("title", title);
        v.put("description", desc);
        v.put("discount_percent", percent);
        v.put("min_qty", minQty);
        v.put("valid_until", validUntil);
        v.put("is_seasonal", seasonal ? 1 : 0);
        db.insert("promotions", null, v);
    }

    private static void seedFaqs(SQLiteDatabase db) {
        String[][] faqs = {
                {"Which file formats can I upload?", "You can upload PDF, JPG and PNG files up to 10 MB. PDF is best because it keeps fonts and colours exactly as designed."},
                {"What resolution should my artwork be?", "Use at least 300 DPI at the final print size. Images saved from social media are usually too small and will look blurry."},
                {"What is bleed and why do I need it?", "Bleed is 3 mm of extra background around your design that gets trimmed off. It stops thin white edges appearing after cutting."},
                {"RGB or CMYK - which one?", "Printers use CMYK. If you design in RGB, bright colours (neon greens, vivid blues) can look slightly duller on paper."},
                {"Can I change or cancel my order?", "Yes - until printing starts. Open the order from the Orders tab and choose Reschedule or Cancel. Once it is printing, please contact support."},
                {"How long does printing take?", "Most orders are ready within 2 working days. Large banners and apparel can take up to 4 working days."},
                {"How much is delivery?", "Home delivery is LKR 350 and free for orders above LKR 15,000. Pickup from our Colombo store is always free."},
                {"I do not have a design. Can you help?", "Enter your text in the order form and add notes for our designers, or browse the Gallery for ideas and message us on WhatsApp."}
        };
        for (String[] f : faqs) {
            ContentValues v = new ContentValues();
            v.put("question", f[0]);
            v.put("answer", f[1]);
            db.insert("faqs", null, v);
        }
    }

    private static void seedGallery(SQLiteDatabase db) {
        Object[][] items = {
                {1, "Minimal Law Firm Card", "Clean serif type on soft-touch stock."},
                {2, "Cafe Opening Flyer", "Bright A5 flyer with a free-coffee coupon."},
                {3, "Concert Night Poster", "Bold A2 poster with neon colours."},
                {4, "Avurudu Sale Banner", "Festive banner for the New Year season."},
                {5, "Brand Sticker Pack", "Round logo stickers for product packaging."},
                {6, "Team Coffee Mug", "Wrap-around print with team names."},
                {7, "Event Crew Tee", "Front and back print for volunteers."},
                {2, "Wedding Invite Flyer", "Elegant A5 invitation on art paper."},
                {4, "Real Estate Banner", "Large outdoor banner with contact details."},
                {1, "Salon Business Card", "Rose gold accents on a matte card."},
                {5, "Product Label Stickers", "Waterproof labels for bottles."},
                {6, "Festive Gift Mug", "Gift-boxed mug with a seasonal design."}
        };
        for (Object[] g : items) {
            ContentValues v = new ContentValues();
            v.put("category_id", (Integer) g[0]);
            v.put("title", (String) g[1]);
            v.put("description", (String) g[2]);
            db.insert("gallery_items", null, v);
        }
    }
}
