package com.printxpress.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.printxpress.app.databinding.ItemCategoryBinding;
import com.printxpress.app.model.Category;
import com.printxpress.app.util.AnimUtils;
import com.printxpress.app.util.UiUtils;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.Holder> {

    private int lastAnimatedPosition = -1;

    public interface Listener {
        void onCategoryClick(Category category);
    }

    private final List<Category> items;
    private final Listener listener;

    public CategoryAdapter(List<Category> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemCategoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Category c = items.get(position);
        UiUtils.styleTile(holder.binding.tvTile, c.emoji, c.color, 16);
        holder.binding.tvName.setText(c.name);
        holder.binding.getRoot().setOnClickListener(v -> listener.onCategoryClick(c));

        // slide the item in the first time it appears; recycled views just return to normal
        if (position > lastAnimatedPosition) {
            AnimUtils.popIn(holder.itemView, position);
            lastAnimatedPosition = position;
        } else {
            AnimUtils.reset(holder.itemView);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemCategoryBinding binding;

        Holder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
