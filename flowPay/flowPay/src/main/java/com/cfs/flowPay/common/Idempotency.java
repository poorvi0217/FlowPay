package com.cfs.flowPay.common;

public class Idempotency {
    private Idempotency(){

    }

    public static void validation(String key){
        if(key == null || !key.matches("A-Za-z0-9_{8,100}")){
            throw ApiException.bad("Idempotency-key must conatin 8-100 letters ,digits,underscores or hyphens");
        }
    }
}
