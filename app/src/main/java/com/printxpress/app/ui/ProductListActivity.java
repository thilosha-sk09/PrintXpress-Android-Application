package com.printxpress.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import com.printxpress.app.ui.adapter.DropdownAdapter;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.printxpress.app.R;
import com.printxpress.app.data.ProductRepository;
import com.printxpress.app.databinding.ActivityProductListBinding;
import com.printxpress.app.model.Product;
import com.printxpress.app.ui.adapter.ProductAdapter;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

/** Lists products for one category (or everything) with search, material/size filters and sorting. */
public class ProductListActivity extends BaseActivity {

    private static final String ALL_MATERIALS = "All materials";
    private static final String ALL_SIZES = "All sizes";

    private ActivityProductListBinding binding;
    private ProductRepository repository;
    private ProductAdapter adapter;

    private int categoryId;
    private String query = "";
    private String material = null;   // null means "no filter"
    private String size = null;
    private int sort = ProductRepository.SORT_NAME;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Intent intent = getIntent();
        categoryId = intent.getIntExtra(Constants.EXTRA_CATEGORY_ID, 0);
        String categoryName = intent.getStringExtra(Constants.EXTRA_CATEGORY_NAME);
        String incomingQuery = intent.getStringExtra(Constants.EXTRA_SEARCH_QUERY);
        if (incomingQuery != null) query = incomingQuery;

        setupToolbar(binding.toolbar, categoryName != null ? categoryName : "All products");
        repository = new ProductRepository(this);

        adapter = new ProductAdapter(new ArrayList<>(), product -> {
            Intent detail = new Intent(this, ProductDetailActivity.class);
            detail.putExtra(Constants.EXTRA_PRODUCT_ID, product.id);
            startActivity(detail);
        });
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(this));
        binding.rvProducts.setAdapter(adapter);

        binding.etSearch.setText(query);
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString();
                loadProducts();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        setupFilter(binding.actvMaterial, ALL_MATERIALS, repository.getDistinct("material", categoryId),
                value -> material = value);
        setupFilter(binding.actvSize, ALL_SIZES, repository.getDistinct("size", categoryId),
                value -> size = value);

        loadProducts();
    }

    private interface FilterListener {
        void onChosen(String valueOrNull);
    }

    private void setupFilter(android.widget.AutoCompleteTextView view, String allLabel,
                             List<String> values, FilterListener listener) {
        List<String> options = new ArrayList<>();
        options.add(allLabel);
        options.addAll(values);
        view.setAdapter(new DropdownAdapter<>(this, options));
        view.setText(allLabel, false);
        view.setOnItemClickListener((parent, v, position, id) -> {
            listener.onChosen(position == 0 ? null : options.get(position));
            loadProducts();
        });
    }

    private void loadProducts() {
        List<Product> list = repository.search(categoryId, query, material, size, sort);
        adapter.setItems(list);
        UiUtils.show(binding.tvEmpty, list.isEmpty());
        UiUtils.show(binding.rvProducts, !list.isEmpty());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.product_list_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.sort_price_low) {
            sort = ProductRepository.SORT_PRICE_LOW;
        } else if (id == R.id.sort_price_high) {
            sort = ProductRepository.SORT_PRICE_HIGH;
        } else if (id == R.id.sort_name) {
            sort = ProductRepository.SORT_NAME;
        } else {
            return super.onOptionsItemSelected(item);
        }
        loadProducts();
        return true;
    }
}
