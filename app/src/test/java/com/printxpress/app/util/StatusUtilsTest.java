package com.printxpress.app.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StatusUtilsTest {

    @Test
    public void flowMovesForwardOneStepAtATime() {
        assertEquals(Constants.STATUS_PROCESSING, StatusUtils.next(Constants.STATUS_PLACED));
        assertEquals(Constants.STATUS_PRINTING, StatusUtils.next(Constants.STATUS_PROCESSING));
        assertEquals(Constants.STATUS_READY, StatusUtils.next(Constants.STATUS_PRINTING));
        assertEquals(Constants.STATUS_COMPLETED, StatusUtils.next(Constants.STATUS_READY));
    }

    @Test
    public void finishedOrCancelledOrdersHaveNoNextStatus() {
        assertNull(StatusUtils.next(Constants.STATUS_COMPLETED));
        assertNull(StatusUtils.next(Constants.STATUS_CANCELLED));
    }

    @Test
    public void onlyEarlyOrdersCanBeChanged() {
        assertTrue(StatusUtils.canModify(Constants.STATUS_PLACED));
        assertTrue(StatusUtils.canModify(Constants.STATUS_PROCESSING));
        assertFalse(StatusUtils.canModify(Constants.STATUS_PRINTING));
        assertFalse(StatusUtils.canModify(Constants.STATUS_READY));
        assertFalse(StatusUtils.canModify(Constants.STATUS_COMPLETED));
        assertFalse(StatusUtils.canModify(Constants.STATUS_CANCELLED));
    }

    @Test
    public void readyLabelDependsOnPickupOrDelivery() {
        assertEquals("Ready for pickup", StatusUtils.label(Constants.STATUS_READY, Constants.FULFILMENT_PICKUP));
        assertEquals("Out for delivery", StatusUtils.label(Constants.STATUS_READY, Constants.FULFILMENT_DELIVERY));
    }

    @Test
    public void activeMeansNotCompletedOrCancelled() {
        assertTrue(StatusUtils.isActive(Constants.STATUS_PRINTING));
        assertFalse(StatusUtils.isActive(Constants.STATUS_COMPLETED));
        assertFalse(StatusUtils.isActive(Constants.STATUS_CANCELLED));
    }
}
