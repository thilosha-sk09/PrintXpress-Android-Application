package com.printxpress.app.ui;

import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.printxpress.app.data.AddressRepository;
import com.printxpress.app.databinding.ActivityAddressesBinding;
import com.printxpress.app.model.Address;
import com.printxpress.app.ui.adapter.AddressAdapter;
import com.printxpress.app.util.UiUtils;

import java.util.List;

public class AddressesActivity extends BaseActivity {

    private ActivityAddressesBinding binding;
    private AddressRepository repository;
    private AddressAdapter adapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddressesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupToolbar(binding.toolbar, "Delivery addresses");

        userId = currentUserId();
        repository = new AddressRepository(this);

        adapter = new AddressAdapter(new AddressAdapter.Listener() {
            @Override
            public void onEdit(Address address) {
                AddressDialog.show(AddressesActivity.this, userId, address, AddressesActivity.this::load);
            }

            @Override
            public void onDelete(Address address) {
                confirmDelete(address);
            }
        });
        binding.rvList.setLayoutManager(new LinearLayoutManager(this));
        binding.rvList.setAdapter(adapter);
        binding.fabAdd.setOnClickListener(v -> AddressDialog.show(this, userId, null, this::load));
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        List<Address> list = repository.getForUser(userId);
        adapter.setItems(list);
        UiUtils.show(binding.tvEmpty, list.isEmpty());
    }

    private void confirmDelete(Address address) {
        new AlertDialog.Builder(this)
                .setTitle("Delete " + address.label + "?")
                .setMessage(address.fullText())
                .setPositiveButton("Delete", (d, w) -> {
                    if (repository.delete(address.id)) {
                        load();
                    } else {
                        toast("This address is used by an order, so it can't be deleted");
                    }
                })
                .setNegativeButton("Keep", null)
                .show();
    }
}
