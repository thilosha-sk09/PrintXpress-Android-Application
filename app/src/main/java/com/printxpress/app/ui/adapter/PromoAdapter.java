package com.printxpress.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.printxpress.app.databinding.ItemPromoBinding;
import com.printxpress.app.model.Promotion;
import com.printxpress.app.util.DateUtils;

import java.util.List;
import java.util.Locale;

public class PromoAdapter extends RecyclerView.Adapter<PromoAdapter.Holder> {

    private final List<Promotion> items;

    public PromoAdapter(List<Promotion> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemPromoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Promotion p = items.get(position);
        String kind = p.seasonal ? "SEASONAL OFFER" : "ALWAYS ON";
        holder.binding.tvBadge.setText(String.format(Locale.US, "%s  |  %.0f%% OFF", kind, p.discountPercent));
        holder.binding.tvTitle.setText(p.title);
        holder.binding.tvDesc.setText(p.description + "\nValid until " + DateUtils.showDate(p.validUntil));
        holder.binding.tvCode.setText("Code: " + p.code);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemPromoBinding binding;

        Holder(ItemPromoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
