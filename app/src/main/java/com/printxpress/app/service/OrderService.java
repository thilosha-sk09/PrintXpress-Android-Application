package com.printxpress.app.service;

import android.content.Context;

import com.printxpress.app.data.ContentRepository;
import com.printxpress.app.data.NotificationRepository;
import com.printxpress.app.data.OrderRepository;
import com.printxpress.app.model.Order;
import com.printxpress.app.model.Product;
import com.printxpress.app.model.ProductOption;
import com.printxpress.app.model.Promotion;
import com.printxpress.app.util.Constants;
import com.printxpress.app.util.DateUtils;
import com.printxpress.app.util.FormatUtils;
import com.printxpress.app.util.NotificationHelper;
import com.printxpress.app.util.PriceCalculator;
import com.printxpress.app.util.StatusUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * The business rules around orders: promo checks, pricing, placing, cancelling and
 * moving an order through its statuses. Screens call this instead of touching the
 * database directly, which keeps the Activities small.
 */
public class OrderService {

    /** What the customer filled in on the order form (already validated by the screen). */
    public static class Request {
        public int userId;
        public Product product;
        public List<ProductOption> selectedOptions = new ArrayList<>();
        public int quantity;
        public String customText;
        public String artworkUri;
        public String fulfilment;
        public int addressId;
        public String scheduledDate;
        public Promotion promo;       // null when no promo applied
        public String notes;
    }

    public static class PromoCheck {
        public final Promotion promo;
        public final String error;

        PromoCheck(Promotion promo, String error) {
            this.promo = promo;
            this.error = error;
        }

        public boolean isValid() {
            return promo != null;
        }
    }

    private final Context context;
    private final OrderRepository orders;
    private final ContentRepository content;
    private final NotificationRepository notifications;

    public OrderService(Context context) {
        this.context = context.getApplicationContext();
        this.orders = new OrderRepository(context);
        this.content = new ContentRepository(context);
        this.notifications = new NotificationRepository(context);
    }

    public PromoCheck checkPromo(String code, int quantity) {
        if (code == null || code.trim().isEmpty()) {
            return new PromoCheck(null, "Enter a promo code");
        }
        Promotion promo = content.findPromo(code);
        if (promo == null) {
            return new PromoCheck(null, "That promo code is not recognised");
        }
        if (promo.validUntil.compareTo(DateUtils.toDb(DateUtils.today())) < 0) {
            return new PromoCheck(null, "This promotion has expired");
        }
        if (quantity < promo.minQty) {
            return new PromoCheck(null, "Needs a quantity of at least " + promo.minQty);
        }
        return new PromoCheck(promo, null);
    }

    public PriceCalculator.Breakdown price(Product product, List<ProductOption> options, int quantity,
                                           Promotion promo, boolean delivery) {
        double extras = 0;
        for (ProductOption o : options) extras += o.extraPrice;
        double percent = promo == null ? 0 : promo.discountPercent;
        return PriceCalculator.calculate(product.basePrice, extras, quantity, percent, delivery);
    }

    /** Saves the order, then creates the confirmation alert. Returns the new order id or -1. */
    public long placeOrder(Request r) {
        boolean delivery = Constants.FULFILMENT_DELIVERY.equals(r.fulfilment);
        PriceCalculator.Breakdown price = price(r.product, r.selectedOptions, r.quantity, r.promo, delivery);

        Order o = new Order();
        o.userId = r.userId;
        o.productId = r.product.id;
        o.quantity = r.quantity;
        o.customText = isBlank(r.customText) ? null : r.customText.trim();
        o.artworkUri = r.artworkUri;
        o.fulfilment = r.fulfilment;
        o.addressId = delivery ? r.addressId : 0;
        o.scheduledDate = r.scheduledDate;
        o.unitPrice = price.unitPrice;
        o.discount = price.discount;
        o.deliveryFee = price.deliveryFee;
        o.total = price.total;
        o.promoCode = r.promo == null ? null : r.promo.code;
        o.notes = isBlank(r.notes) ? null : r.notes.trim();

        List<Integer> optionIds = new ArrayList<>();
        for (ProductOption opt : r.selectedOptions) optionIds.add(opt.id);

        long id = orders.place(o, optionIds);
        if (id > 0) {
            o.id = (int) id;
            notify(r.userId, Constants.NOTE_ORDER, "Order confirmed",
                    o.orderNumber() + " for " + r.quantity + " x " + r.product.name
                            + " has been received. Total " + FormatUtils.money(price.total) + ".", true);
        }
        return id;
    }

    /** Cancels an order that has not started printing. */
    public boolean cancel(Order order) {
        if (!StatusUtils.canModify(order.status)) return false;
        boolean done = orders.cancel(order.id);
        if (done) {
            notify(order.userId, Constants.NOTE_ORDER, "Order cancelled",
                    order.orderNumber() + " has been cancelled.", false);
        }
        return done;
    }

    public boolean reschedule(Order order, String newDate) {
        if (!StatusUtils.canModify(order.status)) return false;
        boolean done = orders.reschedule(order.id, newDate);
        if (done) {
            notify(order.userId, Constants.NOTE_ORDER, "Order rescheduled",
                    order.orderNumber() + " is now scheduled for " + DateUtils.showDate(newDate) + ".", false);
        }
        return done;
    }

    /**
     * Moves the order to its next status. In a real deployment the print shop's staff
     * system would do this; the app exposes it in demo mode so the full flow can be tested.
     */
    public boolean advanceStatus(Order order) {
        String next = StatusUtils.next(order.status);
        if (next == null) return false;
        if (!orders.updateStatus(order.id, next)) return false;

        String label = StatusUtils.label(next, order.fulfilment);
        boolean important = Constants.STATUS_READY.equals(next) || Constants.STATUS_COMPLETED.equals(next);
        String title = Constants.STATUS_COMPLETED.equals(next) ? "Order completed"
                : Constants.STATUS_READY.equals(next) ? "Order update: " + label : "Order update";
        notify(order.userId, Constants.NOTE_ORDER, title,
                order.orderNumber() + " is now: " + label + ".", important);
        return true;
    }

    /** Always saves to the in-app list; optionally also shows a system notification. */
    private void notify(int userId, String type, String title, String message, boolean system) {
        notifications.add(userId, title, message, type);
        if (system) NotificationHelper.show(context, type, title, message);
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
