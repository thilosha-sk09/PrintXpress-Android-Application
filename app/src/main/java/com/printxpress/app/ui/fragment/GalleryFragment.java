package com.printxpress.app.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.printxpress.app.data.ContentRepository;
import com.printxpress.app.databinding.FragmentGalleryBinding;
import com.printxpress.app.model.GalleryItem;
import com.printxpress.app.ui.ProductListActivity;
import com.printxpress.app.ui.adapter.GalleryAdapter;
import com.printxpress.app.util.Constants;

public class GalleryFragment extends Fragment {

    private FragmentGalleryBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGalleryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.rvGallery.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvGallery.setAdapter(new GalleryAdapter(
                new ContentRepository(requireContext()).getGallery(), this::showDetails));
    }

    private void showDetails(GalleryItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle(item.emoji + "  " + item.title)
                .setMessage(item.description + "\n\nCategory: " + item.categoryName)
                .setPositiveButton("Order something similar", (d, w) -> {
                    Intent intent = new Intent(requireContext(), ProductListActivity.class);
                    intent.putExtra(Constants.EXTRA_CATEGORY_ID, item.categoryId);
                    intent.putExtra(Constants.EXTRA_CATEGORY_NAME, item.categoryName);
                    startActivity(intent);
                })
                .setNegativeButton("Close", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
