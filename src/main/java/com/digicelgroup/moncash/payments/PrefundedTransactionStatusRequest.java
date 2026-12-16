package com.digicelgroup.moncash.payments;

/**
 * Body of POST /v1/PrefundedTransactionStatus : {"reference": "..."}
 * The reference is the one sent with the TransferRequest (/v1/Transfert).
 */
public class PrefundedTransactionStatusRequest {

    private String reference;

    public PrefundedTransactionStatusRequest() {
    }

    public PrefundedTransactionStatusRequest(String reference) {
        this.reference = reference;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }
}
