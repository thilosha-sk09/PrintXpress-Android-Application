package com.printxpress.app.util;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputLayout;
import com.printxpress.app.R;

/** Small view helpers shared by many screens. */
public final class UiUtils {

    private UiUtils() { }

    public static String text(TextInputLayout layout) {
        if (layout.getEditText() == null || layout.getEditText().getText() == null) return "";
        return layout.getEditText().getText().toString().trim();
    }

    /** Clears the red error as soon as the user starts typing again. */
    public static void clearErrorOnType(final TextInputLayout... layouts) {
        for (final TextInputLayout layout : layouts) {
            if (layout.getEditText() == null) continue;
            layout.getEditText().addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) { layout.setError(null); }
                @Override public void afterTextChanged(Editable s) { }
            });
        }
    }

    /** Runs a callback whenever the text changes (used for the live price). */
    public static void onTextChanged(TextView view, final Runnable action) {
        view.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { action.run(); }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    /**
     * Gradient tile in the category colour. Known category emojis are swapped for the matching
     * drawn icon (ic_cat_*); anything else falls back to showing the emoji itself.
     */
    public static void styleTile(TextView tile, String emoji, String hexColor, float cornerDp) {
        float density = tile.getResources().getDisplayMetrics().density;
        int iconRes = iconFor(emoji);
        Drawable icon = iconRes != 0 ? tile.getContext().getDrawable(iconRes) : null;

        tile.setBackground(new TileDrawable(Color.parseColor(hexColor), cornerDp * density, icon));
        tile.setText(icon != null ? "" : emoji);
        tile.setElevation(3 * density);
    }

    private static int iconFor(String emoji) {
        if (emoji == null) return 0;
        if (emoji.startsWith("\uD83D\uDCBC")) return R.drawable.ic_cat_cards;      // business cards
        if (emoji.startsWith("\uD83D\uDCC4")) return R.drawable.ic_cat_flyers;     // flyers
        if (emoji.startsWith("\uD83D\uDDBC")) return R.drawable.ic_cat_posters;    // posters
        if (emoji.startsWith("\uD83D\uDEA9")) return R.drawable.ic_cat_banners;    // banners
        if (emoji.startsWith("\uD83C\uDFF7")) return R.drawable.ic_cat_stickers;   // stickers
        if (emoji.startsWith("\u2615")) return R.drawable.ic_cat_mugs;              // mugs
        if (emoji.startsWith("\uD83D\uDC55")) return R.drawable.ic_cat_tshirts;    // t-shirts
        if (emoji.startsWith("\uD83C\uDF81")) return R.drawable.ic_cat_gift;       // offers
        if (emoji.startsWith("\uD83D\uDCE6")) return R.drawable.ic_cat_box;        // order updates
        return 0;
    }

    public static void styleChip(TextView chip, String label, int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(40f * chip.getResources().getDisplayMetrics().density);
        chip.setBackground(bg);
        chip.setText(label);
    }

    public static void show(View view, boolean visible) {
        view.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
}
