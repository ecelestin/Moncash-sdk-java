package com.digicelgroup.moncash.payments;

import com.digicelgroup.moncash.APIContext;
import com.digicelgroup.moncash.exception.MonCashRestException;
import com.digicelgroup.moncash.http.Constants;
import org.apache.http.HttpStatus;
import org.junit.Test;

import java.util.logging.Level;
import java.util.logging.Logger;


public class PrefundedBalanceTest {

    private static final Logger logger = Logger.getLogger(PrefundedBalanceTest.class.getName());

    @Test
    public void send() {
        APIContext apiContext = new APIContext(CredentialTest.CLIENT_ID, CredentialTest.CLIENT_SECRET, Constants.SANDBOX);
        try {
            PrefundedBalance prefundedBalance = PrefundedBalance.build().execute(apiContext, PrefundedBalance.class, null);
            if(prefundedBalance.getStatus() !=null && prefundedBalance.getStatus().compareTo(HttpStatus.SC_OK)==0){
                logger.info("Transaction");
                logger.info(prefundedBalance.getBalance().getMessage());
                logger.info("balance="+prefundedBalance.getBalance().getBalance()+"");
            } else {
                logger.info(prefundedBalance.toJSON());
                logger.info(prefundedBalance.getStatus()+"");
                logger.info(prefundedBalance.getError());
                logger.info(prefundedBalance.getError_description());
                logger.info(prefundedBalance.getMessage());
            }
        } catch (MonCashRestException e) {
            e.printStackTrace();
            logger.log(Level.WARNING, e.getMessage(), e.getThrowable());
            //throw new RuntimeException(e);
        }

    }
}
