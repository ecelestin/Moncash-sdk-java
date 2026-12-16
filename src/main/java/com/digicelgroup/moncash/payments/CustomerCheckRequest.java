package com.digicelgroup.moncash.payments;

/**
 * Body of POST /v1/CustomerStatus : {"account": "<customer account>"}
 */
public class CustomerCheckRequest {

    private String account;

    public CustomerCheckRequest() {
    }

    public CustomerCheckRequest(String account) {
        this.account = account;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }
}
