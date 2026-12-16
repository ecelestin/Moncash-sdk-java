package com.digicelgroup.moncash.payments;

import com.digicelgroup.moncash.APIContext;
import com.digicelgroup.moncash.consomer.Resource;
import com.digicelgroup.moncash.exception.MonCashRestException;
import com.digicelgroup.moncash.http.Constants;
import com.digicelgroup.moncash.http.HttpMethod;

/**
 * POST /v1/PrefundedTransactionStatus
 * <p>
 * status 200 -> transStatus "successful"<br>
 * status 202 -> transStatus "pending"<br>
 * status 200 -> transStatus "processing" (observed on sandbox right after a transfer)<br>
 * status 200 -> transStatus "failed" (observed on sandbox for an unknown reference)<br>
 * status 404 -> error "Not Found", message "Can't find this transaction"<br>
 * status 403 -> error "Forbidden", message e.g. "Maximum Account Balance"
 */
public class PrefundedTransactionStatus extends Resource {

    public static final String SUCCESSFUL = "successful";
    public static final String PENDING = "pending";
    public static final String PROCESSING = "processing";
    public static final String FAILED = "failed";

    private String transStatus;

    public String getTransStatus() {
        return transStatus;
    }

    public void setTransStatus(String transStatus) {
        this.transStatus = transStatus;
    }

    public boolean isSuccessful() {
        return SUCCESSFUL.equalsIgnoreCase(transStatus);
    }

    public boolean isPending() {
        return PENDING.equalsIgnoreCase(transStatus);
    }

    public boolean isProcessing() {
        return PROCESSING.equalsIgnoreCase(transStatus);
    }

    /** pending or processing: the transaction is not final yet, check again later. */
    public boolean isInProgress() {
        return isPending() || isProcessing();
    }

    public boolean isFailed() {
        return FAILED.equalsIgnoreCase(transStatus);
    }

    public static PrefundedTransactionStatus build(){
        return new PrefundedTransactionStatus();
    }

    @Override
    public Resource addConfiguration(String key, String value) {
        return super.addConfiguration(key, value);
    }

    @Override
    public <T> T execute(APIContext apiContext, Class<T> tClass, Object object) throws MonCashRestException {
        if(!(object instanceof PrefundedTransactionStatusRequest)){
            throw new IllegalArgumentException("Object must be a PrefundedTransactionStatusRequest instance");
        }
        String uri = Constants.PREFUNDED_TRANSACTION_STATUS_URI;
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
