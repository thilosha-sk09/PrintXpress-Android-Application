package com.printxpress.app.ui.adapter;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.printxpress.app.databinding.ItemNotificationBinding;
import com.printxpress.app.model.AppNotification;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.DateUtils;
import com.printxpress.app.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.Holder> {

    private final List<AppNotification> items = new ArrayList<>();

    public void setItems(List<AppNotification> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemNotificationBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        AppNotification n = items.get(position);
        boolean offer = Constants.NOTE_OFFER.equals(n.type);
        UiUtils.styleTile(holder.binding.tvIcon, offer ? "\uD83C\uDF81" : "\uD83D\uDCE6", offer ? "#DB2777" : "#0E7490", 20);
        holder.binding.tvTitle.setText(n.title);
        holder.binding.tvTitle.setTypeface(null, n.read ? Typeface.NORMAL : Typeface.BOLD);
        holder.binding.tvMessage.setText(n.message);
        holder.binding.tvTime.setText(DateUtils.showStamp(n.createdAt));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemNotificationBinding binding;

        Holder(ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
