package org.anubhav.client;

import okhttp3.*;
import org.anubhav.logging.LoggingConfig;
import org.apache.commons.codec.binary.Hex;
import org.slf4j.Logger;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Map;

public class BinanceClient {
    private final String apiKey;
    private final String secretKey;
    private final String baseUrl;
    private final OkHttpClient httpClient;

    private static final Logger logger = LoggingConfig.getLogger(BinanceClient.class);

    public BinanceClient(String apiKey,String secretKey,String baseUrl){
        this.apiKey = apiKey;
        this.secretKey = secretKey;
        this.baseUrl = baseUrl;
        this.httpClient = new OkHttpClient();

    }
    private String generateSignature(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(
                secretKey.getBytes(), "HmacSHA256"
        );
        mac.init(secretKeySpec);
        return Hex.encodeHexString(mac.doFinal(data.getBytes()));
    }

    public String sendPostRequest(String endpoint, Map<String, String> params) throws Exception {

        // Step 1 - add timestamp
        params.put("timestamp", String.valueOf(System.currentTimeMillis()));

        // Step 2 - build query string from params
        StringBuilder queryString = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            queryString.append(entry.getKey())
                    .append("=")
                    .append(entry.getValue())
                    .append("&");
        }

        // Step 3 - remove last &
        String query = queryString.toString();
        query = query.substring(0, query.length() - 1);

        // Step 4 - generate signature and append
        String signature = generateSignature(query);
        query = query + "&signature=" + signature;

        // Step 5 - log request
        logger.info("Sending POST request to: {}", endpoint);
        logger.info("Request params: {}", query);

        // Step 6 - build request
        RequestBody body = RequestBody.create(
                query, MediaType.parse("application/x-www-form-urlencoded")
        );

        Request request = new Request.Builder()
                .url(baseUrl + endpoint)
                .addHeader("X-MBX-APIKEY", apiKey)
                .post(body)
                .build();

        // Step 7 - send and return response
        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body().string();
            logger.info("Response received: {}", responseBody);
            return responseBody;
        }

    }


}
