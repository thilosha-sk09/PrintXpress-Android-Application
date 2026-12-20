package com.printxpress.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.printxpress.app.databinding.ItemOrderBinding;
import com.printxpress.app.model.Order;
import com.printxpress.app.util.DateUtils;
import com.printxpress.app.util.FormatUtils;
import com.printxpress.app.util.StatusUtils;
import com.printxpress.app.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.Holder> {

    public interface Listener {
        void onOrderClick(Order order);
    }

    private final List<Order> items = new ArrayList<>();
    private final Listener listener;

    public OrderAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Order> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemOrderBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Order o = items.get(position);
        UiUtils.styleTile(holder.binding.tvTile, o.categoryEmoji, o.categoryColor, 14);
        holder.binding.tvNumber.setText(o.orderNumber());
        holder.binding.tvProduct.setText(o.productName);
        holder.binding.tvMeta.setText("Qty " + o.quantity + "  |  " + DateUtils.showDate(o.scheduledDate));
        holder.binding.tvTotal.setText(FormatUtils.money(o.total));
        UiUtils.styleChip(holder.binding.tvStatus, StatusUtils.label(o.status, o.fulfilment), StatusUtils.color(o.status));
        holder.binding.getRoot().setOnClickListener(v -> listener.onOrderClick(o));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemOrderBinding binding;

        Holder(ItemOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
