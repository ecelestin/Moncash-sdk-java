package com.digicelgroup.moncash.exception;

public class MonCashRestException extends Exception{

    private int responsecode;
    private Throwable throwable;
    private String message;

    public MonCashRestException(String message){
        this.message = message;
    }

    public MonCashRestException(String message, Throwable throwable){
        this.message = message;
        this.throwable = throwable;
    }

    public MonCashRestException(Throwable throwable){

    }

    public int getResponsecode() {
        return responsecode;
    }

    public void setResponsecode(int responsecode) {
        this.responsecode = responsecode;
    }

    public Throwable getThrowable() {
        return throwable;
    }

    public void setThrowable(Throwable throwable) {
        this.throwable = throwable;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
