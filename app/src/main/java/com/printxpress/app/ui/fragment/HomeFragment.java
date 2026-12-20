package com.printxpress.app.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.printxpress.app.R;
import com.printxpress.app.data.ContentRepository;
import com.printxpress.app.data.OrderRepository;
import com.printxpress.app.data.ProductRepository;
import com.printxpress.app.data.UserRepository;
import com.printxpress.app.databinding.FragmentHomeBinding;
import com.printxpress.app.model.User;
import com.printxpress.app.ui.MainActivity;
import com.printxpress.app.ui.ProductDetailActivity;
import com.printxpress.app.ui.ProductListActivity;
import com.printxpress.app.ui.adapter.CategoryAdapter;
import com.printxpress.app.ui.adapter.ProductAdapter;
import com.printxpress.app.ui.adapter.PromoAdapter;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.FormatUtils;
import com.printxpress.app.util.SessionManager;
import com.printxpress.app.util.UiUtils;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int userId = new SessionManager(requireContext()).getUserId();
        User user = new UserRepository(requireContext()).getById(userId);
        String name = user == null ? "" : FormatUtils.firstName(user.fullName);
        binding.tvGreeting.setText(name.isEmpty() ? "Hello!" : "Hello, " + name + "!");

        ProductRepository products = new ProductRepository(requireContext());
        ContentRepository content = new ContentRepository(requireContext());

        binding.rvPromos.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvPromos.setAdapter(new PromoAdapter(content.getActivePromotions()));

        binding.rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        binding.rvCategories.setAdapter(new CategoryAdapter(products.getCategories(), category -> {
            Intent intent = new Intent(requireContext(), ProductListActivity.class);
            intent.putExtra(Constants.EXTRA_CATEGORY_ID, category.id);
            intent.putExtra(Constants.EXTRA_CATEGORY_NAME, category.name);
            startActivity(intent);
        }));

        binding.rvPopular.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPopular.setAdapter(new ProductAdapter(products.getPopular(4), product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.id);
            startActivity(intent);
        }));

        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = UiUtils.text(binding.tilSearch);
                Intent intent = new Intent(requireContext(), ProductListActivity.class);
                intent.putExtra(Constants.EXTRA_SEARCH_QUERY, query);
                startActivity(intent);
                return true;
            }
            return false;
        });

        binding.cardActive.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchTab(R.id.nav_orders);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // refresh the "active orders" shortcut whenever the user comes back to this tab
        int userId = new SessionManager(requireContext()).getUserId();
        int active = new OrderRepository(requireContext()).getForUser(userId, OrderRepository.FILTER_ACTIVE).size();
        UiUtils.show(binding.cardActive, active > 0);
        if (active > 0) {
            binding.tvActive.setText("You have " + active + (active == 1 ? " active order" : " active orders") + " - tap to track");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
