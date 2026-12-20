package com.printxpress.app.util;

/** Works out what an order costs. Pure Java so the maths can be unit tested. */
public final class PriceCalculator {

    private PriceCalculator() { }

    public static final class Breakdown {
        public final double unitPrice;
        public final double subtotal;
        public final double discount;
        public final double deliveryFee;
        public final double total;

        Breakdown(double unitPrice, double subtotal, double discount, double deliveryFee, double total) {
            this.unitPrice = unitPrice;
            this.subtotal = subtotal;
            this.discount = discount;
            this.deliveryFee = deliveryFee;
            this.total = total;
        }
    }

    /**
     * @param basePrice       product price per unit
     * @param extrasPerUnit   sum of the extra cost of the chosen options, per unit
     * @param quantity        number of units
     * @param discountPercent promo discount (0 when no promo)
     * @param delivery        true for home delivery
     */
    public static Breakdown calculate(double basePrice, double extrasPerUnit, int quantity,
                                      double discountPercent, boolean delivery) {
        double unit = round(basePrice + extrasPerUnit);
        double subtotal = round(unit * Math.max(quantity, 0));
        double discount = round(subtotal * (discountPercent / 100.0));
        double afterDiscount = subtotal - discount;

        double fee = 0;
        if (delivery && afterDiscount > 0 && afterDiscount < Constants.FREE_DELIVERY_ABOVE) {
            fee = Constants.DELIVERY_FEE;
        }
        return new Breakdown(unit, subtotal, discount, fee, round(afterDiscount + fee));
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
