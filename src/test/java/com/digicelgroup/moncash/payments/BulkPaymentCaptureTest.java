package com.digicelgroup.moncash.payments;

import com.digicelgroup.moncash.APIContext;
import com.digicelgroup.moncash.http.Constants;
import org.apache.http.HttpStatus;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.Assert.*;

public class BulkPaymentCaptureTest {

    private static final Logger logger = Logger.getLogger(BulkPaymentCaptureTest.class.getName());

    /** Sandbox integration test: one existing orderId + one unknown. */
    @Test
    public void captureByOrderIds() throws Exception {
        APIContext apiContext = new APIContext(CredentialTest.CLIENT_ID, CredentialTest.CLIENT_SECRET, Constants.SANDBOX);
        String existing = System.getProperty("moncash.orderId", "1774308015741p");
        String unknown = "unknown-" + System.nanoTime();

        BulkPaymentCapture bulk = BulkPaymentCapture.build()
                .execute(apiContext, BulkPaymentCapture.class, new OrderIds(existing, unknown));
        logger.info(bulk.toJSON());

        assertEquals(Integer.valueOf(HttpStatus.SC_OK), bulk.getStatus());
        assertNotNull(bulk.getPayments());
        assertEquals("One result per requested order", 2, bulk.getPayments().size());

        Map<String, Transaction> byReference = new HashMap<String, Transaction>();
        for (Transaction t : bulk.getPayments()) {
            byReference.put(t.getReference(), t);
        }
        Transaction found = byReference.get(existing);
        assertNotNull("Existing order must be in the result", found);
        assertTrue("Existing order must be found: " + found.getError(), found.isFound());
        assertNotNull(found.getTransaction_id());

        Transaction notFound = byReference.get(unknown);
        assertNotNull("Unknown order must be in the result", notFound);
        assertFalse(notFound.isFound());
        assertEquals("NOT_FOUND", notFound.getError());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMoreThan1000Orders() throws Exception {
        List<String> orders = new ArrayList<String>();
        for (int i = 0; i <= OrderIds.MAX_ORDERS; i++) {
            orders.add("order-" + i);
        }
        // Rejected before any network call
        BulkPaymentCapture.build().execute(new APIContext("id", "secret", Constants.SANDBOX),
                BulkPaymentCapture.class, new OrderIds(orders));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEmptyOrders() throws Exception {
        BulkPaymentCapture.build().execute(new APIContext("id", "secret", Constants.SANDBOX),
                BulkPaymentCapture.class, new OrderIds());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsWrongRequestType() throws Exception {
        BulkPaymentCapture.build().execute(new APIContext("id", "secret", Constants.SANDBOX),
                BulkPaymentCapture.class, new OrderId());
    }
}
