package com.digicelgroup.moncash.payments;

import com.digicelgroup.moncash.APIContext;
import com.digicelgroup.moncash.consomer.Resource;
import com.digicelgroup.moncash.exception.MonCashRestException;
import com.digicelgroup.moncash.http.Constants;
import com.digicelgroup.moncash.http.HttpMethod;

import java.util.List;

/**
 * POST /v1/Bulk/RetrieveOrderPayment : payment details for up to 1000 orderIds in one call.
 * <p>
 * Each item of {@link #getPayments()} is either a found payment (status 1, reference, transaction_id,
 * payer, cost, message) or a not found entry (error "NOT_FOUND", message "Transaction Not Found").
 * More than 1000 orders: status 403 "Please you can't check more than 1000".
 */
public class BulkPaymentCapture extends Resource {

    private List<Transaction> payments;

    public List<Transaction> getPayments() {
        return payments;
    }

    public void setPayments(List<Transaction> payments) {
        this.payments = payments;
    }

    public static BulkPaymentCapture build(){
        return new BulkPaymentCapture();
    }

    @Override
    public Resource addConfiguration(String key, String value) {
        return super.addConfiguration(key, value);
    }

    @Override
    public <T> T execute(APIContext apiContext, Class<T> tClass, Object object) throws MonCashRestException {
        if(!(object instanceof OrderIds)){
            throw new IllegalArgumentException("Object must be an OrderIds instance");
        }
        List<String> orders = ((OrderIds) object).getOrders();
        if(orders == null || orders.isEmpty()){
            throw new IllegalArgumentException("orders must not be empty");
        }
        if(orders.size() > OrderIds.MAX_ORDERS){
            throw new IllegalArgumentException("orders must not contain more than " + OrderIds.MAX_ORDERS + " elements");
        }
        String uri = Constants.BULK_PAYMENT_ORDER_URI;
        String url = "";
        if(apiContext.getMode().compareTo(Constants.SANDBOX)==0){
            url = Constants.REST_SANDBOX_ENDPOINT+uri;
        }else if(apiContext.getMode().compareTo(Constants.LIVE)==0){
            url = Constants.REST_LIVE_ENDPOINT+uri;
        }else{
            throw new IllegalArgumentException("Mode must be "+ Constants.SANDBOX+" or "+ Constants.LIVE);
        }
        this.addConfiguration(Constants.URL_KEY, url);
        this.addConfiguration(Constants.METHOD_KEY, HttpMethod.POST.name());
        return super.execute(apiContext, tClass, object);
    }
}
