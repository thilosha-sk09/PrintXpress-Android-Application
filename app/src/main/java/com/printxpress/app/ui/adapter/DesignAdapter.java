package com.printxpress.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.printxpress.app.databinding.ItemDesignBinding;
import com.printxpress.app.model.SavedDesign;
import com.printxpress.app.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class DesignAdapter extends RecyclerView.Adapter<DesignAdapter.Holder> {

    public interface Listener {
        void onDelete(SavedDesign design);
    }

    private final List<SavedDesign> items = new ArrayList<>();
    private final Listener listener;

    public DesignAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<SavedDesign> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemDesignBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        SavedDesign d = items.get(position);
        holder.binding.tvTitle.setText(d.title);
        String text = d.textContent == null || d.textContent.isEmpty() ? "No text - artwork file only" : d.textContent;
        holder.binding.tvText.setText(text);
        String file = d.artworkUri == null ? "" : "  |  artwork attached";
        holder.binding.tvMeta.setText("Saved " + DateUtils.showStamp(d.createdAt) + file);
        holder.binding.btnDelete.setOnClickListener(v -> listener.onDelete(d));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemDesignBinding binding;

        Holder(ItemDesignBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
