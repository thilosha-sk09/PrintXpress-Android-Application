package com.printxpress.app.ui;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.appcompat.app.AlertDialog;

import com.printxpress.app.data.OrderRepository;
import com.printxpress.app.databinding.ActivityOrderDetailBinding;
import com.printxpress.app.databinding.ItemDetailRowBinding;
import com.printxpress.app.databinding.ItemTimelineStepBinding;
import com.printxpress.app.model.Order;
import com.printxpress.app.service.OrderService;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.DateUtils;
import com.printxpress.app.util.FormatUtils;
import com.printxpress.app.util.StatusUtils;
import com.printxpress.app.util.UiUtils;

import java.time.LocalDate;
import java.time.ZoneId;

/** Shows one order, its progress, and lets the customer change the date or cancel (before printing starts). */
public class OrderDetailActivity extends BaseActivity {

    private ActivityOrderDetailBinding binding;
    private OrderRepository orders;
    private OrderService service;
    private Order order;
    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupToolbar(binding.toolbar, "Order details");

        orders = new OrderRepository(this);
        service = new OrderService(this);
        orderId = getIntent().getIntExtra(Constants.EXTRA_ORDER_ID, 0);

        binding.btnReschedule.setOnClickListener(v -> pickNewDate());
        binding.btnCancel.setOnClickListener(v -> confirmCancel());
        binding.btnDemo.setOnClickListener(v -> {
            if (order != null && service.advanceStatus(order)) load();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        order = orders.getById(orderId, currentUserId());
        if (order == null) {
            toast("Order not found");
            finish();
            return;
        }

        binding.tvNumber.setText(order.orderNumber());
        UiUtils.styleChip(binding.tvStatus, StatusUtils.label(order.status, order.fulfilment), StatusUtils.color(order.status));

        buildTimeline();
        buildDetails();
        buildPrice();

        boolean canModify = StatusUtils.canModify(order.status);
        boolean active = StatusUtils.isActive(order.status);
        UiUtils.show(binding.btnReschedule, canModify);
        UiUtils.show(binding.btnCancel, canModify);
        UiUtils.show(binding.tvLocked, active && !canModify);
        UiUtils.show(binding.btnDemo, Constants.DEMO_MODE && StatusUtils.next(order.status) != null);
    }

    private void buildTimeline() {
        binding.llTimeline.removeAllViews();
        boolean cancelled = Constants.STATUS_CANCELLED.equals(order.status);
        UiUtils.show(binding.tvCancelled, cancelled);
        UiUtils.show(binding.llTimeline, !cancelled);
        if (cancelled) return;

        int current = StatusUtils.indexOf(order.status);
        String[] flow = StatusUtils.flow();
        for (int i = 0; i < flow.length; i++) {
            ItemTimelineStepBinding step = ItemTimelineStepBinding.inflate(
                    LayoutInflater.from(this), binding.llTimeline, false);
            step.tvStep.setText(StatusUtils.label(flow[i], order.fulfilment));

            boolean finished = i < current || Constants.STATUS_COMPLETED.equals(order.status);
            int dot = finished ? com.printxpress.app.R.drawable.dot_done
                    : i == current ? com.printxpress.app.R.drawable.dot_current
                    : com.printxpress.app.R.drawable.dot_pending;
            step.viewDot.setBackgroundResource(dot);
            binding.llTimeline.addView(step.getRoot());
        }
    }

    private void buildDetails() {
        binding.llDetails.removeAllViews();
        addRow(binding.llDetails, "Product", order.productName);
        if (order.optionsSummary != null && !order.optionsSummary.isEmpty()) {
            addRow(binding.llDetails, "Settings", order.optionsSummary);
        }
        addRow(binding.llDetails, "Quantity", String.valueOf(order.quantity));
        if (order.customText != null) addRow(binding.llDetails, "Print text", order.customText);
        if (order.artworkUri != null) addRow(binding.llDetails, "Artwork", artworkName(order.artworkUri));

        boolean delivery = Constants.FULFILMENT_DELIVERY.equals(order.fulfilment);
        addRow(binding.llDetails, "Method", delivery ? "Home delivery" : "Pickup");
        addRow(binding.llDetails, delivery ? "Deliver to" : "Collect from",
                delivery && order.addressText != null ? order.addressText : Constants.PICKUP_POINT);
        addRow(binding.llDetails, delivery ? "Delivery date" : "Pickup date", DateUtils.showDate(order.scheduledDate));
        if (order.promoCode != null) addRow(binding.llDetails, "Promo code", order.promoCode);
        if (order.notes != null) addRow(binding.llDetails, "Notes", order.notes);
        addRow(binding.llDetails, "Placed on", DateUtils.showStamp(order.createdAt));
    }

    private void buildPrice() {
        binding.llPrice.removeAllViews();
        addRow(binding.llPrice, "Unit price", FormatUtils.money(order.unitPrice));
        addRow(binding.llPrice, "Subtotal", FormatUtils.money(order.subtotal()));
        if (order.discount > 0) addRow(binding.llPrice, "Discount", "-" + FormatUtils.money(order.discount));
        addRow(binding.llPrice, "Delivery", order.deliveryFee > 0 ? FormatUtils.money(order.deliveryFee) : "Free");
        addRow(binding.llPrice, "Total", FormatUtils.money(order.total));
    }

    private void addRow(ViewGroup parent, String label, String value) {
        ItemDetailRowBinding row = ItemDetailRowBinding.inflate(LayoutInflater.from(this), parent, false);
        row.tvLabel.setText(label);
        row.tvValue.setText(value);
        parent.addView(row.getRoot());
    }

    /** The file may have moved or lost permission since the order was placed, so fall back gracefully. */
    private String artworkName(String uriText) {
        try (Cursor c = getContentResolver().query(Uri.parse(uriText), null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int col = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (col >= 0) return c.getString(col);
            }
        } catch (RuntimeException e) {
            // fall through to the default text
        }
        return "Artwork file attached";
    }

    private void pickNewDate() {
        LocalDate earliest = DateUtils.today().plusDays(Constants.LEAD_TIME_DAYS);
        LocalDate latest = DateUtils.today().plusDays(Constants.MAX_SCHEDULE_DAYS);
        LocalDate current = DateUtils.fromDb(order.scheduledDate);
        LocalDate start = current != null && !current.isBefore(earliest) ? current : earliest;

        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            String newDate = DateUtils.toDb(LocalDate.of(year, month + 1, day));
            if (service.reschedule(order, newDate)) {
                toast("Date updated");
            } else {
                toast("This order can no longer be changed");
            }
            load();
        }, start.getYear(), start.getMonthValue() - 1, start.getDayOfMonth());
        dialog.getDatePicker().setMinDate(earliest.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());
        dialog.getDatePicker().setMaxDate(latest.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());
        dialog.show();
    }

    private void confirmCancel() {
        new AlertDialog.Builder(this)
                .setTitle("Cancel " + order.orderNumber() + "?")
                .setMessage("This cannot be undone.")
                .setPositiveButton("Cancel order", (d, w) -> {
                    if (service.cancel(order)) {
                        toast("Order cancelled");
                    } else {
                        toast("This order can no longer be cancelled");
                    }
                    load();
                })
                .setNegativeButton("Keep order", null)
                .show();
    }
}
