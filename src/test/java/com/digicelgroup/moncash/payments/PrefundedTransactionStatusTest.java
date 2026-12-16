package com.digicelgroup.moncash.payments;

import com.digicelgroup.moncash.APIContext;
import com.digicelgroup.moncash.http.Constants;
import org.apache.http.HttpStatus;
import org.junit.Test;

import java.util.logging.Logger;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Integration tests against the MonCash sandbox (network + valid credentials required).
 */
public class PrefundedTransactionStatusTest {

    private static final Logger logger = Logger.getLogger(PrefundedTransactionStatusTest.class.getName());

    private static final String RECEIVER = "50938662809";
    private static final int MAX_ATTEMPTS = 6;
    private static final long POLL_INTERVAL_MS = 5000;

    @Test
    public void transferThenCheckStatus() throws Exception {
        APIContext apiContext = new APIContext(CredentialTest.CLIENT_ID, CredentialTest.CLIENT_SECRET, Constants.SANDBOX);
        String reference = System.nanoTime() + "";

        // 1. Payout
        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setAmount(10);
        transferRequest.setReceiver(RECEIVER);
        transferRequest.setDesc("Test transfer + status check");
        transferRequest.setReference(reference);
        TransferSender transferSender = TransferSender.build().execute(apiContext, TransferSender.class, transferRequest);
        assertNotNull("Transfer response must have a status", transferSender.getStatus());
        logger.info("Transfer status=" + transferSender.getStatus() + " reference=" + reference);

        // 2. Status of the same reference, polled while pending/processing
        PrefundedTransactionStatus status = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            status = PrefundedTransactionStatus.build()
                    .execute(apiContext, PrefundedTransactionStatus.class, new PrefundedTransactionStatusRequest(reference));
            assertNotNull("Status response must have a status", status.getStatus());
            logger.info("Check #" + attempt + " status=" + status.getStatus() + " transStatus=" + status.getTransStatus()
                    + " error=" + status.getError() + " message=" + status.getMessage());
            if (!status.isInProgress()) {
                break;
            }
            Thread.sleep(POLL_INTERVAL_MS);
        }

        if (transferSender.getStatus() == HttpStatus.SC_OK) {
            assertTrue("A successful transfer must be successful or still in progress, got " + status.getTransStatus(),
                    status.isSuccessful() || status.isInProgress());
        }
    }

    /**
     * Check only (no transfer). Reference of an existing transfer, overridable with:
     * mvn test -Dtest=PrefundedTransactionStatusTest#checkOnly -Dmoncash.reference=REF
     */
    @Test
    public void checkOnly() throws Exception {
        String reference = System.getProperty("moncash.reference", "843713699260583");
        APIContext apiContext = new APIContext(CredentialTest.CLIENT_ID, CredentialTest.CLIENT_SECRET, Constants.SANDBOX);
        PrefundedTransactionStatus status = PrefundedTransactionStatus.build()
                .execute(apiContext, PrefundedTransactionStatus.class, new PrefundedTransactionStatusRequest(reference));
        logger.info("Check reference=" + reference + " status=" + status.getStatus() + " transStatus="
                + status.getTransStatus() + " error=" + status.getError() + " message=" + status.getMessage());
        assertNotNull("Status response must have a status", status.getStatus());
        assertTrue("Unexpected response " + status.toJSON(),
                status.getTransStatus() != null || status.getError() != null);
    }

    @Test
    public void checkUnknownReference() throws Exception {
        APIContext apiContext = new APIContext(CredentialTest.CLIENT_ID, CredentialTest.CLIENT_SECRET, Constants.SANDBOX);
        PrefundedTransactionStatus status = PrefundedTransactionStatus.build()
                .execute(apiContext, PrefundedTransactionStatus.class,
                        new PrefundedTransactionStatusRequest("unknown-" + System.nanoTime()));
        logger.info(status.toJSON());
        // Doc: 404 "Can't find this transaction". Sandbox currently answers 200 with transStatus "failed".
        assertTrue("Unknown reference must be 404 or failed, got " + status.toJSON(),
                Integer.valueOf(HttpStatus.SC_NOT_FOUND).equals(status.getStatus()) || status.isFailed());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsWrongRequestType() throws Exception {
        APIContext apiContext = new APIContext(CredentialTest.CLIENT_ID, CredentialTest.CLIENT_SECRET, Constants.SANDBOX);
        PrefundedTransactionStatus.build().execute(apiContext, PrefundedTransactionStatus.class, new TransferRequest());
    }
}
