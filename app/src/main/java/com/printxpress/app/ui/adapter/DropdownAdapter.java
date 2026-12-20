package com.printxpress.app.ui.adapter;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * An ArrayAdapter for the exposed drop-down menus that never filters itself.
 * With the normal adapter the list shrinks to only the selected item after you pick something.
 */
public class DropdownAdapter<T> extends ArrayAdapter<T> {

    private final List<T> all;

    public DropdownAdapter(Context context, List<T> items) {
        super(context, android.R.layout.simple_dropdown_item_1line, new ArrayList<>(items));
        this.all = new ArrayList<>(items);
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                results.values = all;
                results.count = all.size();
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                notifyDataSetChanged();
            }
        };
    }
}
