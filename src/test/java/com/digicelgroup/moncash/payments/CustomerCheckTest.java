package com.digicelgroup.moncash.payments;

import com.digicelgroup.moncash.APIContext;
import com.digicelgroup.moncash.exception.MonCashRestException;
import com.digicelgroup.moncash.http.Constants;
import org.apache.http.HttpStatus;
import org.junit.Test;

import java.util.logging.Level;
import java.util.logging.Logger;


public class CustomerCheckTest {

    private static final Logger logger = Logger.getLogger(CustomerCheckTest.class.getName());

    @Test
    public void send() {
        APIContext apiContext = new APIContext(CredentialTest.CLIENT_ID, CredentialTest.CLIENT_SECRET, Constants.SANDBOX);
        try {
            CustomerCheckRequest customerCheckRequest = new CustomerCheckRequest();
            customerCheckRequest.setAccount("50938662809");
            CustomerCheck customerCheck = CustomerCheck.build().execute(apiContext, CustomerCheck.class, customerCheckRequest);
            if(customerCheck.getStatus() !=null && customerCheck.getStatus().compareTo(HttpStatus.SC_OK)==0){
                logger.info(customerCheck.getCustomerStatus().getType());
                logger.info(customerCheck.getCustomerStatus().getStatus().toString());
            } else {
                logger.info(customerCheck.toJSON());
                logger.info(customerCheck.getStatus()+"");
                logger.info(customerCheck.getError());
                logger.info(customerCheck.getError_description());
                logger.info(customerCheck.getMessage());
            }
        } catch (MonCashRestException e) {
            e.printStackTrace();
            logger.log(Level.WARNING, e.getMessage(), e.getThrowable());
            //throw new RuntimeException(e);
        }

    }
}
