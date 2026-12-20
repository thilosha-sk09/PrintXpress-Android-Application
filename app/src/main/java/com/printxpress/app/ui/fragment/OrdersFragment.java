package com.printxpress.app.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.tabs.TabLayout;
import com.printxpress.app.data.OrderRepository;
import com.printxpress.app.databinding.FragmentOrdersBinding;
import com.printxpress.app.model.Order;
import com.printxpress.app.ui.OrderDetailActivity;
import com.printxpress.app.ui.adapter.OrderAdapter;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.SessionManager;
import com.printxpress.app.util.UiUtils;

import java.util.List;

public class OrdersFragment extends Fragment {

    private static final String[] TAB_TITLES = {"All", "Active", "Completed", "Cancelled"};
    private static final String[] TAB_FILTERS = {
            OrderRepository.FILTER_ALL, OrderRepository.FILTER_ACTIVE,
            OrderRepository.FILTER_COMPLETED, OrderRepository.FILTER_CANCELLED};

    private FragmentOrdersBinding binding;
    private OrderRepository orders;
    private OrderAdapter adapter;
    private int selectedTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        orders = new OrderRepository(requireContext());

        adapter = new OrderAdapter(order -> {
            Intent intent = new Intent(requireContext(), OrderDetailActivity.class);
            intent.putExtra(Constants.EXTRA_ORDER_ID, order.id);
            startActivity(intent);
        });
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);

        for (String title : TAB_TITLES) {
            binding.tabs.addTab(binding.tabs.newTab().setText(title));
        }
        binding.tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                selectedTab = tab.getPosition();
                load();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        load();   // status or schedule may have changed on the detail screen
    }

    private void load() {
        if (binding == null) return;
        int userId = new SessionManager(requireContext()).getUserId();
        List<Order> list = orders.getForUser(userId, TAB_FILTERS[selectedTab]);
        adapter.setItems(list);

        boolean empty = list.isEmpty();
        UiUtils.show(binding.tvEmpty, empty);
        UiUtils.show(binding.rvOrders, !empty);
        if (empty) {
            binding.tvEmpty.setText(selectedTab == 0
                    ? "No orders yet.\nPick a product on the Home tab to place your first order."
                    : "No " + TAB_TITLES[selectedTab].toLowerCase() + " orders.");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
