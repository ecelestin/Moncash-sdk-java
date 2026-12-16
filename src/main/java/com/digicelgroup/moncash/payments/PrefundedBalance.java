package com.digicelgroup.moncash.payments;

import com.digicelgroup.moncash.APIContext;
import com.digicelgroup.moncash.consomer.Resource;
import com.digicelgroup.moncash.exception.MonCashRestException;
import com.digicelgroup.moncash.http.Constants;
import com.digicelgroup.moncash.http.HttpMethod;

public class PrefundedBalance extends Resource {

    private BalanseResponse balance;

    public BalanseResponse getBalance() {
        return balance;
    }

    public void setBalance(BalanseResponse balance) {
        this.balance = balance;
    }

    public static PrefundedBalance build(){
        return new PrefundedBalance();
    }

    @Override
    public Resource addConfiguration(String key, String value) {
        return super.addConfiguration(key, value);
    }

    @Override
    public <T> T execute(APIContext apiContext, Class<T> tClass, Object object) throws MonCashRestException {
        String uri = Constants.PrefundedBalance_URI;
        String url = "";
        if(apiContext.getMode().compareTo(Constants.SANDBOX)==0){
            url = Constants.REST_SANDBOX_ENDPOINT+uri;
        }else if(apiContext.getMode().compareTo(Constants.LIVE)==0){
            url = Constants.REST_LIVE_ENDPOINT+uri;
        }else{
            throw new IllegalArgumentException("Mode must be "+ Constants.SANDBOX+" or "+ Constants.LIVE);
        }
        this.addConfiguration(Constants.URL_KEY, url);
        this.addConfiguration(Constants.METHOD_KEY, HttpMethod.GET.name());
        return super.execute(apiContext, tClass, object);
    }

}
