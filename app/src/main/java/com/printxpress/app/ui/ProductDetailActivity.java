package com.printxpress.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.appcompat.app.AlertDialog;

import com.printxpress.app.R;
import com.printxpress.app.data.ProductRepository;
import com.printxpress.app.databinding.ActivityProductDetailBinding;
import com.printxpress.app.databinding.ItemDetailRowBinding;
import com.printxpress.app.model.Product;
import com.printxpress.app.model.ProductOption;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.FormatUtils;
import com.printxpress.app.util.UiUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProductDetailActivity extends BaseActivity {

    private ActivityProductDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        int productId = getIntent().getIntExtra(Constants.EXTRA_PRODUCT_ID, 0);
        ProductRepository repository = new ProductRepository(this);
        Product product = repository.getById(productId);
        if (product == null) {
            toast("This product is no longer available");
            finish();
            return;
        }

        setupToolbar(binding.toolbar, product.categoryName);
        UiUtils.styleTile(binding.tvTile, product.emoji, product.color, 24);
        binding.tvName.setText(product.name);
        binding.tvPrice.setText("From " + FormatUtils.moneyShort(product.basePrice) + " per " + product.unitLabel);
        binding.tvDescription.setText(product.description);

        addRow(binding.llSpecs, "Material", product.material);
        addRow(binding.llSpecs, "Size", product.size);
        addRow(binding.llSpecs, "Details", product.specs);
        addRow(binding.llSpecs, "Minimum order", product.minQty + " " + product.unitLabel + (product.minQty > 1 ? "s" : ""));
        addRow(binding.llSpecs, "Maximum order", product.maxQty + " " + product.unitLabel + (product.maxQty > 1 ? "s" : ""));

        // group the options by name, keeping the order they are stored in
        Map<String, StringBuilder> groups = new LinkedHashMap<>();
        List<ProductOption> options = repository.getOptions(product.id);
        for (ProductOption o : options) {
            StringBuilder sb = groups.get(o.group);
            if (sb == null) {
                sb = new StringBuilder();
                groups.put(o.group, sb);
            } else {
                sb.append("\n");
            }
            sb.append(o.extraPrice > 0 ? o.label + "  (+" + FormatUtils.moneyShort(o.extraPrice) + ")" : o.label);
        }
        for (Map.Entry<String, StringBuilder> e : groups.entrySet()) {
            addRow(binding.llOptions, e.getKey(), e.getValue().toString());
        }

        binding.btnGuidelines.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Print file guidelines")
                .setMessage(getString(R.string.print_guidelines))
                .setPositiveButton("Got it", null)
                .show());

        binding.btnOrder.setOnClickListener(v -> {
            Intent intent = new Intent(this, OrderFormActivity.class);
            intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.id);
            startActivity(intent);
        });
    }

    private void addRow(ViewGroup parent, String label, String value) {
        ItemDetailRowBinding row = ItemDetailRowBinding.inflate(LayoutInflater.from(this), parent, false);
        row.tvLabel.setText(label);
        row.tvValue.setText(value);
        parent.addView(row.getRoot());
    }
}
