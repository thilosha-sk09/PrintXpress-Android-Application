package com.printxpress.app.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AutoCompleteTextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import com.printxpress.app.data.AddressRepository;
import com.printxpress.app.data.DesignRepository;
import com.printxpress.app.data.ProductRepository;
import com.printxpress.app.databinding.ActivityOrderFormBinding;
import com.printxpress.app.databinding.ItemOptionDropdownBinding;
import com.printxpress.app.model.Address;
import com.printxpress.app.model.Product;
import com.printxpress.app.model.ProductOption;
import com.printxpress.app.model.Promotion;
import com.printxpress.app.model.SavedDesign;
import com.printxpress.app.service.OrderService;
import com.printxpress.app.ui.adapter.DropdownAdapter;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.DateUtils;
import com.printxpress.app.util.FormatUtils;
import com.printxpress.app.util.PriceCalculator;
import com.printxpress.app.util.UiUtils;
import com.printxpress.app.util.Validator;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The order form: print settings, design, pickup/delivery, promo code and a live price. */
public class OrderFormActivity extends BaseActivity {

    private ActivityOrderFormBinding binding;
    private AddressRepository addresses;
    private DesignRepository designs;
    private OrderService orderService;

    private int userId;
    private Product product;

    // the option the customer has picked in each group (Paper type, Finish...)
    private final Map<String, ProductOption> chosenOptions = new LinkedHashMap<>();
    private List<Address> addressList = new ArrayList<>();
    private Address selectedAddress;
    private Uri artworkUri;
    private LocalDate scheduledDate;
    private Promotion appliedPromo;

    private final ActivityResultLauncher<String[]> artworkPicker =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) handleArtwork(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupToolbar(binding.toolbar, "Place order");

        userId = currentUserId();
        addresses = new AddressRepository(this);
        designs = new DesignRepository(this);
        orderService = new OrderService(this);

        ProductRepository products = new ProductRepository(this);
        product = products.getById(getIntent().getIntExtra(Constants.EXTRA_PRODUCT_ID, 0));
        if (product == null) {
            toast("This product is no longer available");
            finish();
            return;
        }

        UiUtils.styleTile(binding.tvTile, product.emoji, product.color, 14);
        binding.tvProductName.setText(product.name);
        binding.tvProductMeta.setText(product.material + "  |  " + product.size + "  |  "
                + FormatUtils.moneyShort(product.basePrice) + " / " + product.unitLabel);

        buildOptionDropdowns(products.getOptions(product.id));

        binding.etQuantity.setText(String.valueOf(product.minQty));
        binding.tvQtyHint.setText("Minimum " + product.minQty + ", maximum " + product.maxQty);
        binding.tvPickupInfo.setText("Collect from: " + Constants.PICKUP_POINT);

        UiUtils.clearErrorOnType(binding.tilQuantity, binding.tilText, binding.tilPromo);
        UiUtils.onTextChanged(binding.etQuantity, this::refreshPrice);

        binding.btnUpload.setOnClickListener(v -> artworkPicker.launch(new String[]{"image/*", "application/pdf"}));
        binding.btnSavedDesign.setOnClickListener(v -> chooseSavedDesign());
        binding.rgFulfilment.setOnCheckedChangeListener((group, checkedId) -> onFulfilmentChanged());
        binding.btnAddAddress.setOnClickListener(v ->
                AddressDialog.show(this, userId, null, () -> loadAddresses(true)));
        binding.btnDate.setOnClickListener(v -> pickDate());
        binding.btnApplyPromo.setOnClickListener(v -> applyPromo());
        binding.btnPlaceOrder.setOnClickListener(v -> onPlaceOrderClicked());

        loadAddresses(false);
        onFulfilmentChanged();
    }

    // ------------------------------------------------------------------ options

    private void buildOptionDropdowns(List<ProductOption> options) {
        Map<String, List<ProductOption>> groups = new LinkedHashMap<>();
        for (ProductOption o : options) {
            List<ProductOption> list = groups.get(o.group);
            if (list == null) {
                list = new ArrayList<>();
                groups.put(o.group, list);
            }
            list.add(o);
        }

        for (Map.Entry<String, List<ProductOption>> entry : groups.entrySet()) {
            final String groupName = entry.getKey();
            final List<ProductOption> choices = entry.getValue();

            ItemOptionDropdownBinding row = ItemOptionDropdownBinding.inflate(
                    LayoutInflater.from(this), binding.llOptions, false);
            row.tilOption.setHint(groupName);
            AutoCompleteTextView dropdown = row.actvOption;
            dropdown.setAdapter(new DropdownAdapter<>(this, choices));

            // the first choice is the default
            chosenOptions.put(groupName, choices.get(0));
            dropdown.setText(choices.get(0).toString(), false);
            dropdown.setOnItemClickListener((parent, v, position, id) -> {
                chosenOptions.put(groupName, choices.get(position));
                refreshPrice();
            });
            binding.llOptions.addView(row.getRoot());
        }
    }

    // ------------------------------------------------------------------ artwork and designs

    private void handleArtwork(Uri uri) {
        String name = "Artwork file";
        long size = -1;
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int nameCol = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int sizeCol = c.getColumnIndex(OpenableColumns.SIZE);
                if (nameCol >= 0) name = c.getString(nameCol);
                if (sizeCol >= 0 && !c.isNull(sizeCol)) size = c.getLong(sizeCol);
            }
        } catch (SecurityException e) {
            toast("Could not open that file");
            return;
        }

        String type = getContentResolver().getType(uri);
        boolean allowed = type != null && (type.startsWith("image/") || type.equals("application/pdf"));
        if (!allowed) {
            toast("Please choose a PDF, JPG or PNG file");
            return;
        }
        if (size > Constants.MAX_ARTWORK_BYTES) {
            toast("That file is larger than 10 MB");
            return;
        }

        try {
            // keep access to the file after this screen closes (needed to show it in the order later)
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) {
            // some providers don't offer persistable access; the order still works with the file name
        }

        artworkUri = uri;
        String sizeText = size > 0 ? String.format(java.util.Locale.US, "  (%.1f MB)", size / 1024.0 / 1024.0) : "";
        binding.tvFileName.setText("Selected: " + name + sizeText);
        binding.tilText.setError(null);

        if (type.startsWith("image/")) {
            binding.ivPreview.setImageURI(uri);
            binding.ivPreview.setVisibility(View.VISIBLE);
        } else {
            binding.ivPreview.setVisibility(View.GONE);
        }
    }

    private void chooseSavedDesign() {
        final List<SavedDesign> saved = designs.getForUser(userId);
        if (saved.isEmpty()) {
            toast("You have no saved designs yet. Tick \"Save this design\" when you order.");
            return;
        }
        String[] titles = new String[saved.size()];
        for (int i = 0; i < titles.length; i++) titles[i] = saved.get(i).title;

        new AlertDialog.Builder(this)
                .setTitle("Choose a saved design")
                .setItems(titles, (dialog, which) -> {
                    SavedDesign d = saved.get(which);
                    binding.etText.setText(d.textContent == null ? "" : d.textContent);
                    if (d.artworkUri != null) handleArtwork(Uri.parse(d.artworkUri));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ------------------------------------------------------------------ pickup / delivery

    private boolean isDelivery() {
        return binding.rbDelivery.isChecked();
    }

    private void onFulfilmentChanged() {
        boolean delivery = isDelivery();
        UiUtils.show(binding.llDelivery, delivery);
        UiUtils.show(binding.tvPickupInfo, !delivery);
        binding.tilAddress.setError(null);
        updateDateButton();
        refreshPrice();
    }

    private void loadAddresses(boolean selectNewest) {
        addressList = addresses.getForUser(userId);
        binding.actvAddress.setAdapter(new DropdownAdapter<>(this, addressList));

        if (addressList.isEmpty()) {
            selectedAddress = null;
            binding.actvAddress.setText("", false);
            binding.tilAddress.setHint("No saved address - add one below");
            return;
        }
        binding.tilAddress.setHint("Delivery address");

        if (selectNewest) {
            selectedAddress = addressList.get(0);
            for (Address a : addressList) {
                if (a.id > selectedAddress.id) selectedAddress = a;
            }
        } else {
            selectedAddress = addressList.get(0);   // the list puts the default address first
        }
        binding.actvAddress.setText(selectedAddress.toString(), false);
        binding.actvAddress.setOnItemClickListener((parent, v, position, id) -> {
            selectedAddress = addressList.get(position);
            binding.tilAddress.setError(null);
        });
    }

    // ------------------------------------------------------------------ date

    private LocalDate earliestDate() {
        return DateUtils.today().plusDays(Constants.LEAD_TIME_DAYS);
    }

    private LocalDate latestDate() {
        return DateUtils.today().plusDays(Constants.MAX_SCHEDULE_DAYS);
    }

    private void pickDate() {
        LocalDate start = scheduledDate != null ? scheduledDate : earliestDate();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            scheduledDate = LocalDate.of(year, month + 1, day);
            binding.tvDateError.setVisibility(View.GONE);
            updateDateButton();
        }, start.getYear(), start.getMonthValue() - 1, start.getDayOfMonth());
        dialog.getDatePicker().setMinDate(toMillis(earliestDate()));
        dialog.getDatePicker().setMaxDate(toMillis(latestDate()));
        dialog.show();
    }

    private long toMillis(LocalDate date) {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private void updateDateButton() {
        String kind = isDelivery() ? "delivery" : "pickup";
        if (scheduledDate == null) {
            binding.btnDate.setText("Choose " + kind + " date");
        } else {
            binding.btnDate.setText("Scheduled " + kind + ": " + DateUtils.showDate(scheduledDate));
        }
    }

    // ------------------------------------------------------------------ price and promo

    /** Quantity typed in the box, or 0 when it is empty / not a valid whole number. */
    private int currentQuantity() {
        try {
            return Integer.parseInt(UiUtils.text(binding.tilQuantity));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void applyPromo() {
        int qty = currentQuantity();
        String qtyError = Validator.checkQuantity(UiUtils.text(binding.tilQuantity), product.minQty, product.maxQty);
        if (qtyError != null) {
            binding.tilQuantity.setError(qtyError);
            binding.tilPromo.setError("Enter a valid quantity first");
            return;
        }
        OrderService.PromoCheck check = orderService.checkPromo(UiUtils.text(binding.tilPromo), qty);
        if (check.isValid()) {
            appliedPromo = check.promo;
            binding.tilPromo.setError(null);
            binding.tvPromoResult.setVisibility(View.VISIBLE);
            binding.tvPromoResult.setText(String.format(java.util.Locale.US, "%s applied: %.0f%% off",
                    check.promo.code, check.promo.discountPercent));
        } else {
            appliedPromo = null;
            binding.tvPromoResult.setVisibility(View.GONE);
            binding.tilPromo.setError(check.error);
        }
        refreshPrice();
    }

    private List<ProductOption> selectedOptions() {
        return new ArrayList<>(chosenOptions.values());
    }

    private void refreshPrice() {
        int qty = currentQuantity();

        // a promo can stop being valid if the customer lowers the quantity
        if (appliedPromo != null && !orderService.checkPromo(appliedPromo.code, qty).isValid()) {
            appliedPromo = null;
            binding.tvPromoResult.setVisibility(View.VISIBLE);
            binding.tvPromoResult.setText("Promo removed - the quantity no longer qualifies");
        }

        PriceCalculator.Breakdown price = orderService.price(product, selectedOptions(), qty, appliedPromo, isDelivery());
        binding.tvUnitPrice.setText("Price per " + product.unitLabel + ": " + FormatUtils.money(price.unitPrice));
        binding.tvSubtotal.setText("Subtotal (" + qty + "): " + FormatUtils.money(price.subtotal));
        binding.tvDiscount.setText(price.discount > 0 ? "Discount: -" + FormatUtils.money(price.discount) : "Discount: none");
        if (isDelivery()) {
            binding.tvDeliveryFee.setText(price.deliveryFee > 0
                    ? "Delivery: " + FormatUtils.money(price.deliveryFee)
                    : "Delivery: free");
        } else {
            binding.tvDeliveryFee.setText("Pickup: free");
        }
        binding.tvTotal.setText("Total: " + FormatUtils.money(price.total));
    }

    // ------------------------------------------------------------------ placing the order

    private void onPlaceOrderClicked() {
        boolean ok = true;

        String qtyError = Validator.checkQuantity(UiUtils.text(binding.tilQuantity), product.minQty, product.maxQty);
        binding.tilQuantity.setError(qtyError);
        if (qtyError != null) ok = false;

        String text = UiUtils.text(binding.tilText);
        String textError = Validator.checkCustomText(text, Constants.MAX_CUSTOM_TEXT);
        if (textError == null && text.isEmpty() && artworkUri == null) {
            textError = "Type your text or upload artwork";
        }
        binding.tilText.setError(textError);
        if (textError != null) ok = false;

        if (isDelivery() && selectedAddress == null) {
            binding.tilAddress.setError("Choose or add a delivery address");
            ok = false;
        }

        String dateError = Validator.checkScheduleDate(scheduledDate, earliestDate(), latestDate());
        if (dateError != null) {
            binding.tvDateError.setText(dateError);
            binding.tvDateError.setVisibility(View.VISIBLE);
            ok = false;
        }

        if (!ok) {
            toast("Please fix the highlighted fields");
            return;
        }

        // make sure the promo is still good for the final quantity
        if (appliedPromo != null && !orderService.checkPromo(appliedPromo.code, currentQuantity()).isValid()) {
            appliedPromo = null;
            refreshPrice();
        }

        PriceCalculator.Breakdown price = orderService.price(product, selectedOptions(), currentQuantity(),
                appliedPromo, isDelivery());
        new AlertDialog.Builder(this)
                .setTitle("Place this order?")
                .setMessage(currentQuantity() + " x " + product.name + "\n"
                        + (isDelivery() ? "Delivery" : "Pickup") + " on " + DateUtils.showDate(scheduledDate)
                        + "\n\nTotal: " + FormatUtils.money(price.total))
                .setPositiveButton("Confirm", (d, w) -> submitOrder())
                .setNegativeButton("Review", null)
                .show();
    }

    private void submitOrder() {
        OrderService.Request request = new OrderService.Request();
        request.userId = userId;
        request.product = product;
        request.selectedOptions = selectedOptions();
        request.quantity = currentQuantity();
        request.customText = UiUtils.text(binding.tilText);
        request.artworkUri = artworkUri == null ? null : artworkUri.toString();
        request.fulfilment = isDelivery() ? Constants.FULFILMENT_DELIVERY : Constants.FULFILMENT_PICKUP;
        request.addressId = isDelivery() && selectedAddress != null ? selectedAddress.id : 0;
        request.scheduledDate = DateUtils.toDb(scheduledDate);
        request.promo = appliedPromo;
        request.notes = UiUtils.text(binding.tilNotes);

        long orderId = orderService.placeOrder(request);
        if (orderId <= 0) {
            toast("Sorry, the order could not be saved. Please try again.");
            return;
        }

        if (binding.cbSaveDesign.isChecked()) {
            designs.add(userId, product.name + " design", request.customText, request.artworkUri);
        }

        toast("Order placed!");
        Intent intent = new Intent(this, OrderDetailActivity.class);
        intent.putExtra(Constants.EXTRA_ORDER_ID, (int) orderId);
        startActivity(intent);
        finish();
    }
}
