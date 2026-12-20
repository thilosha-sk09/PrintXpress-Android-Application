package com.printxpress.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.printxpress.app.data.DesignRepository;
import com.printxpress.app.databinding.ActivitySavedDesignsBinding;
import com.printxpress.app.databinding.DialogDesignBinding;
import com.printxpress.app.model.SavedDesign;
import com.printxpress.app.ui.adapter.DesignAdapter;
import com.printxpress.app.util.UiUtils;
import com.printxpress.app.util.Validator;

import java.util.List;

/** Text designs the customer wants to reuse. Artwork files get saved here from the order form. */
public class SavedDesignsActivity extends BaseActivity {

    private ActivitySavedDesignsBinding binding;
    private DesignRepository repository;
    private DesignAdapter adapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySavedDesignsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupToolbar(binding.toolbar, "Saved designs");

        userId = currentUserId();
        repository = new DesignRepository(this);

        adapter = new DesignAdapter(this::confirmDelete);
        binding.rvList.setLayoutManager(new LinearLayoutManager(this));
        binding.rvList.setAdapter(adapter);
        binding.fabAdd.setOnClickListener(v -> showAddDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        List<SavedDesign> list = repository.getForUser(userId);
        adapter.setItems(list);
        UiUtils.show(binding.tvEmpty, list.isEmpty());
    }

    private void showAddDialog() {
        DialogDesignBinding b = DialogDesignBinding.inflate(LayoutInflater.from(this));
        UiUtils.clearErrorOnType(b.tilTitle, b.tilText);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Save a design")
                .setView(b.getRoot())
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String title = UiUtils.text(b.tilTitle);
            String text = UiUtils.text(b.tilText);

            String titleError = Validator.checkRequired(title, "a name for the design");
            String textError = Validator.checkRequired(text, "the text to print");
            if (textError == null) textError = Validator.checkCustomText(text, 200);
            b.tilTitle.setError(titleError);
            b.tilText.setError(textError);
            if (titleError != null || textError != null) return;

            if (repository.add(userId, title, text, null) > 0) {
                dialog.dismiss();
                load();
            } else {
                toast("Could not save the design");
            }
        }));
        dialog.show();
    }

    private void confirmDelete(SavedDesign design) {
        new AlertDialog.Builder(this)
                .setTitle("Delete \"" + design.title + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    repository.delete(design.id);
                    load();
                })
                .setNegativeButton("Keep", null)
                .show();
    }
}
