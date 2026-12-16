package com.digicelgroup.moncash.payments;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Offline tests: the sample payloads of the "Rest API MonCash" documentation
 * must map onto the SDK models (no network needed).
 */
public class ResponseMappingTest {

    private final Gson gson = new Gson();

    @Test
    public void createPayment() {
        String json = "{\"path\":\"/v1/CreatePayment\",\"payment_token\":{\"expired\":\"2019-05-24 12:46:55:107\","
                + "\"created\":\"2019-05-24 12:36:55:107\",\"token\":\"abc\"},\"timestamp\":1558715815122,"
                + "\"status\":202,\"mode\":\"sandbox\"}";
        PaymentCreator c = gson.fromJson(json, PaymentCreator.class);
        assertEquals(Integer.valueOf(202), c.getStatus());
        assertEquals("abc", c.getPayment_token().getToken());
        assertEquals("https://sandbox.moncashbutton.digicelgroup.com/Moncash-middleware/Payment/Redirect?token=abc",
                c.redirectUri());
    }

    @Test
    public void retrievePayment() {
        String json = "{\"path\":\"/v1/RetrieveTransactionPayment\",\"payment\":{\"reference\":\"1559796839\","
                + "\"transaction_id\":\"12874820\",\"cost\":10,\"message\":\"successful\",\"payer\":\"50937007294\"},"
                + "\"timestamp\":1560029360970,\"status\":200}";
        PaymentCapture p = gson.fromJson(json, PaymentCapture.class);
        assertEquals(Integer.valueOf(200), p.getStatus());
        assertEquals("12874820", p.getPayment().getTransaction_id());
        assertEquals(10.0, p.getPayment().getCost(), 0.0);
        assertEquals("50937007294", p.getPayment().getPayer());
    }

    @Test
    public void customerStatus() {
        String json = "{\"path\":\"/v1/CustomerStatus\",\"customerStatus\":{\"type\":\"fullkyc\","
                + "\"status\":[\"registered\",\"active\"]},\"timestamp\":1558715815122,\"status\":200,\"mode\":\"sandbox\"}";
        CustomerCheck c = gson.fromJson(json, CustomerCheck.class);
        assertEquals(Integer.valueOf(200), c.getStatus());
        assertEquals("fullkyc", c.getCustomerStatus().getType());
        assertTrue(c.getCustomerStatus().getStatus().contains("active"));
        assertEquals("sandbox", c.getMode());
    }

    @Test
    public void customerStatusRequestUsesAccountField() {
        JsonObject body = new JsonParser().parse(gson.toJson(new CustomerCheckRequest("50938662809"))).getAsJsonObject();
        assertEquals("50938662809", body.get("account").getAsString());
        assertEquals(1, body.size());
    }

    @Test
    public void transfer() {
        String json = "{\"path\":\"/Api/v1/Transfert\",\"transfer\":{\"transaction_id\":\"123\",\"amount\":100.0,"
                + "\"receiver\":\"50938662809\",\"message\":\"successful\",\"desc\":\"Test Api Transfer\"},"
                + "\"timestamp\":1589927614388,\"status\":200}";
        TransferSender t = gson.fromJson(json, TransferSender.class);
        assertEquals(Integer.valueOf(200), t.getStatus());
        assertEquals("123", t.getTransfer().getTransaction_id());
        assertEquals(100.0, t.getTransfer().getAmount(), 0.0);
    }

    @Test
    public void prefundedTransactionStatusSuccessful() {
        String json = "{\"path\":\"/Api/v1/PrefundedTransactionStatus\",\"transStatus\":\"successful\","
                + "\"timestamp\":1732154100298,\"status\":200}";
        PrefundedTransactionStatus s = gson.fromJson(json, PrefundedTransactionStatus.class);
        assertEquals(Integer.valueOf(200), s.getStatus());
        assertTrue(s.isSuccessful());
        assertFalse(s.isPending());
    }

    @Test
    public void prefundedTransactionStatusPending() {
        String json = "{\"path\":\"/Api/v1/PrefundedTransactionStatus\",\"transStatus\":\"pending\","
                + "\"timestamp\":1732154100298,\"status\":202}";
        PrefundedTransactionStatus s = gson.fromJson(json, PrefundedTransactionStatus.class);
        assertEquals(Integer.valueOf(202), s.getStatus());
        assertTrue(s.isPending());
    }

    @Test
    public void prefundedTransactionStatusProcessingAndFailed() {
        PrefundedTransactionStatus processing = gson.fromJson(
                "{\"transStatus\":\"processing\",\"status\":200}", PrefundedTransactionStatus.class);
        assertTrue(processing.isProcessing());
        assertTrue(processing.isInProgress());
        assertFalse(processing.isSuccessful());

        PrefundedTransactionStatus failed = gson.fromJson(
                "{\"transStatus\":\"failed\",\"status\":200}", PrefundedTransactionStatus.class);
        assertTrue(failed.isFailed());
        assertFalse(failed.isInProgress());
    }

    @Test
    public void prefundedTransactionStatusErrors() {
        PrefundedTransactionStatus notFound = gson.fromJson("{\"path\":\"/Api/v1/PrefundedTransactionStatus\","
                + "\"error\":\"Not Found\",\"message\":\"Can't find this transaction\",\"timestamp\":1732131728381,"
                + "\"status\":404}", PrefundedTransactionStatus.class);
        assertEquals(Integer.valueOf(404), notFound.getStatus());
        assertEquals("Not Found", notFound.getError());
        assertEquals("Can't find this transaction", notFound.getMessage());
        assertNull(notFound.getTransStatus());

        PrefundedTransactionStatus forbidden = gson.fromJson("{\"error\":\"Forbidden\","
                + "\"message\":\"Maximum Account Balance\",\"status\":403}", PrefundedTransactionStatus.class);
        assertEquals(Integer.valueOf(403), forbidden.getStatus());
        assertEquals("Maximum Account Balance", forbidden.getMessage());
    }

    @Test
    public void prefundedTransactionStatusRequestBody() {
        JsonObject body = new JsonParser().parse(gson.toJson(new PrefundedTransactionStatusRequest("ref-1"))).getAsJsonObject();
        assertEquals("ref-1", body.get("reference").getAsString());
    }

    @Test
    public void prefundedBalance() {
        String json = "{\"path\":\"/Api/v1/PrefundedBalance\",\"balance\":{\"balance\":29814021.179999999701976776123046875,"
                + "\"message\":\"successful\"},\"timestamp\":1732205962423,\"status\":200}";
        PrefundedBalance b = gson.fromJson(json, PrefundedBalance.class);
        assertEquals(Integer.valueOf(200), b.getStatus());
        assertEquals(29814021.18, b.getBalance().getBalance(), 0.001);
        assertEquals("successful", b.getBalance().getMessage());
    }

    @Test
    public void bulkRetrieveOrderPayment() {
        // Shape produced by moncash-api ApiController#ordersPayment
        String json = "{\"path\":\"/Api/v1/Bulk/RetrieveOrderPayment\",\"status\":200,\"timestamp\":1732205962423,"
                + "\"payments\":[{\"status\":1,\"reference\":\"order-1\",\"message\":\"successful\","
                + "\"transaction_id\":\"12874820\",\"payer\":\"50937007294\",\"cost\":10},"
                + "{\"reference\":\"order-2\",\"error\":\"NOT_FOUND\",\"message\":\"Transaction Not Found\"}]}";
        BulkPaymentCapture b = gson.fromJson(json, BulkPaymentCapture.class);
        assertEquals(Integer.valueOf(200), b.getStatus());
        assertEquals(2, b.getPayments().size());

        Transaction found = b.getPayments().get(0);
        assertTrue(found.isFound());
        assertEquals(Integer.valueOf(1), found.getStatus());
        assertEquals("12874820", found.getTransaction_id());
        assertEquals(10.0, found.getCost(), 0.0);

        Transaction missing = b.getPayments().get(1);
        assertFalse(missing.isFound());
        assertEquals("order-2", missing.getReference());
        assertEquals("NOT_FOUND", missing.getError());
    }

    @Test
    public void bulkRequestBody() {
        JsonObject body = new JsonParser().parse(gson.toJson(new OrderIds("a", "b"))).getAsJsonObject();
        assertEquals(2, body.getAsJsonArray("orders").size());
        assertEquals("a", body.getAsJsonArray("orders").get(0).getAsString());
    }
}
