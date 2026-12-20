package com.printxpress.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.printxpress.app.databinding.ItemGalleryBinding;
import com.printxpress.app.model.GalleryItem;
import com.printxpress.app.util.AnimUtils;
import com.printxpress.app.util.UiUtils;

import java.util.List;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.Holder> {

    private int lastAnimatedPosition = -1;

    public interface Listener {
        void onGalleryClick(GalleryItem item);
    }

    private final List<GalleryItem> items;
    private final Listener listener;

    public GalleryAdapter(List<GalleryItem> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemGalleryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        GalleryItem g = items.get(position);
        UiUtils.styleTile(holder.binding.tvTile, g.emoji, g.color, 14);
        holder.binding.tvTitle.setText(g.title);
        holder.binding.tvCategory.setText(g.categoryName);
        holder.binding.getRoot().setOnClickListener(v -> listener.onGalleryClick(g));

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
        final ItemGalleryBinding binding;

        Holder(ItemGalleryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
