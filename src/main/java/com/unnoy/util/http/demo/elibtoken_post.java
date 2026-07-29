package com.unnoy.util.http.demo;

import com.unnoy.util.http.HttpClientResult;
import com.unnoy.util.http.HttpClientUtil;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class elibtoken_post {
    public static void main(String[] args) {

        final String URL = "https://dev.a-lsp.com/open-api/openapi/oauth2/client_token";

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/x-www-form-urlencoded");

        Map<String, String> params = new HashMap<>();
        params.put("grant_type", "client_credentials");
        params.put("client_id", "rfid");
        params.put("client_secret", "c45f5353e1c24e2e8f6593c9293b8d20");

        HttpClientResult result;
        try {
             result= HttpClientUtil.post(URL, headers, params);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println(result);


    }
}
