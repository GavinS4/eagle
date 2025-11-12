package com.eaglebank.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class IdGen {
    private static final String ALPHANUM = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private final SecureRandom rnd = new SecureRandom();

    public String userId(){
        return "usr-" + random(8);
    }

    public String accountNumber(){
        // ^01\d{6}$ : 8 digits starting with 01
        int num = rnd.nextInt(1000000); // 0-999999
        return String.format("01%06d", num);
    }

    public String txnId(){
        return "tan-" + random(8);
    }

    private String random(int len){
        StringBuilder sb = new StringBuilder(len);
        for(int i=0;i<len;i++){ sb.append(ALPHANUM.charAt(rnd.nextInt(ALPHANUM.length()))); }
        return sb.toString();
    }
}
