package com.printxpress.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.printxpress.app.databinding.ItemProductBinding;
import com.printxpress.app.model.Product;
import com.printxpress.app.util.FormatUtils;
import com.printxpress.app.util.AnimUtils;
import com.printxpress.app.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.Holder> {

    private int lastAnimatedPosition = -1;

    public interface Listener {
        void onProductClick(Product product);
    }

    private final List<Product> items = new ArrayList<>();
    private final Listener listener;

    public ProductAdapter(List<Product> initial, Listener listener) {
        items.addAll(initial);
        this.listener = listener;
    }

    public void setItems(List<Product> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemProductBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Product p = items.get(position);
        UiUtils.styleTile(holder.binding.tvTile, p.emoji, p.color, 16);
        holder.binding.tvName.setText(p.name);
        holder.binding.tvSpecs.setText(p.material + "  |  " + p.size);
        holder.binding.tvPrice.setText("From " + FormatUtils.moneyShort(p.basePrice) + " / " + p.unitLabel);
        holder.binding.getRoot().setOnClickListener(v -> listener.onProductClick(p));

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
        final ItemProductBinding binding;

        Holder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
