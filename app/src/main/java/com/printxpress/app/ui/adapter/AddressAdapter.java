package com.printxpress.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.printxpress.app.databinding.ItemAddressBinding;
import com.printxpress.app.model.Address;
import com.printxpress.app.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.Holder> {

    public interface Listener {
        void onEdit(Address address);
        void onDelete(Address address);
    }

    private final List<Address> items = new ArrayList<>();
    private final Listener listener;

    public AddressAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Address> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemAddressBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Address a = items.get(position);
        holder.binding.tvLabel.setText(a.label);
        holder.binding.tvText.setText(a.fullText());
        UiUtils.show(holder.binding.tvDefault, a.isDefault);
        holder.binding.getRoot().setOnClickListener(v -> listener.onEdit(a));
        holder.binding.btnDelete.setOnClickListener(v -> listener.onDelete(a));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemAddressBinding binding;

        Holder(ItemAddressBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
