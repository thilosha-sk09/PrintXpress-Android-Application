package com.printxpress.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.printxpress.app.databinding.ItemFaqBinding;
import com.printxpress.app.model.Faq;

import java.util.List;

/** Tap a question to open or close its answer. */
public class FaqAdapter extends RecyclerView.Adapter<FaqAdapter.Holder> {

    private final List<Faq> items;

    public FaqAdapter(List<Faq> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemFaqBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Faq faq = items.get(position);
        holder.binding.tvQuestion.setText((faq.expanded ? "\u25BE  " : "\u25B8  ") + faq.question);
        holder.binding.tvAnswer.setText(faq.answer);
        holder.binding.tvAnswer.setVisibility(faq.expanded ? View.VISIBLE : View.GONE);
        holder.binding.getRoot().setOnClickListener(v -> {
            faq.expanded = !faq.expanded;
            notifyItemChanged(holder.getBindingAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemFaqBinding binding;

        Holder(ItemFaqBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
