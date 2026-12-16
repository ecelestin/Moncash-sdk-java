package com.digicelgroup.moncash.payments;

import java.util.List;

public class CustomerStatus {
    private String type;
    private List<String> status;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getStatus() {
        return status;
    }

    public void setStatus(List<String> status) {
        this.status = status;
    }
}
