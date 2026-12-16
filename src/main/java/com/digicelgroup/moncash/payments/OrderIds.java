package com.digicelgroup.moncash.payments;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Body of POST /v1/Bulk/RetrieveOrderPayment : {"orders": ["orderId1", "orderId2", ...]}
 * The API accepts at most {@link #MAX_ORDERS} orders per call.
 */
public class OrderIds {

    public static final int MAX_ORDERS = 1000;

    private List<String> orders = new ArrayList<String>();

    public OrderIds() {
    }

    public OrderIds(List<String> orders) {
        this.orders = orders;
    }

    public OrderIds(String... orders) {
        this.orders = new ArrayList<String>(Arrays.asList(orders));
    }

    public List<String> getOrders() {
        return orders;
    }

    public void setOrders(List<String> orders) {
        this.orders = orders;
    }

    public OrderIds addOrder(String orderId) {
        this.orders.add(orderId);
        return this;
    }
}
