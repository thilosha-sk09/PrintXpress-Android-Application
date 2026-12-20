package com.printxpress.app.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PriceCalculatorTest {

    private static final double DELTA = 0.001;

    @Test
    public void pickupOrder_noPromo() {
        // 15 base + 3 + 2 extras = 20 per card, 100 cards
        PriceCalculator.Breakdown b = PriceCalculator.calculate(15, 5, 100, 0, false);
        assertEquals(20.0, b.unitPrice, DELTA);
        assertEquals(2000.0, b.subtotal, DELTA);
        assertEquals(0.0, b.discount, DELTA);
        assertEquals(0.0, b.deliveryFee, DELTA);
        assertEquals(2000.0, b.total, DELTA);
    }

    @Test
    public void bulkPromo_takesTenPercentOffSubtotal() {
        PriceCalculator.Breakdown b = PriceCalculator.calculate(15, 0, 500, 10, false);
        assertEquals(7500.0, b.subtotal, DELTA);
        assertEquals(750.0, b.discount, DELTA);
        assertEquals(6750.0, b.total, DELTA);
    }

    @Test
    public void smallDeliveryOrder_paysDeliveryFee() {
        PriceCalculator.Breakdown b = PriceCalculator.calculate(450, 0, 2, 0, true);
        assertEquals(900.0, b.subtotal, DELTA);
        assertEquals(Constants.DELIVERY_FEE, b.deliveryFee, DELTA);
        assertEquals(1250.0, b.total, DELTA);
    }

    @Test
    public void largeDeliveryOrder_getsFreeDelivery() {
        PriceCalculator.Breakdown b = PriceCalculator.calculate(2400, 0, 7, 0, true);   // 16,800
        assertEquals(0.0, b.deliveryFee, DELTA);
        assertEquals(16800.0, b.total, DELTA);
    }

    @Test
    public void freeDeliveryIsDecidedAfterDiscount() {
        // 16,800 less 20% = 13,440 which is under the 15,000 threshold, so delivery is charged
        PriceCalculator.Breakdown b = PriceCalculator.calculate(2400, 0, 7, 20, true);
        assertEquals(13440.0, b.subtotal - b.discount, DELTA);
        assertEquals(Constants.DELIVERY_FEE, b.deliveryFee, DELTA);
        assertEquals(13790.0, b.total, DELTA);
    }

    @Test
    public void zeroQuantity_costsNothing() {
        PriceCalculator.Breakdown b = PriceCalculator.calculate(450, 60, 0, 10, true);
        assertEquals(0.0, b.total, DELTA);
        assertEquals(0.0, b.deliveryFee, DELTA);
    }

    @Test
    public void unitPriceIsRoundedFirst_soUnitTimesQuantityEqualsSubtotal() {
        // 14.333 shows as 14.33 per item, so three items must show as 42.99
        PriceCalculator.Breakdown b = PriceCalculator.calculate(14.333, 0, 3, 0, false);
        assertEquals(14.33, b.unitPrice, DELTA);
        assertEquals(42.99, b.subtotal, DELTA);
    }
}
