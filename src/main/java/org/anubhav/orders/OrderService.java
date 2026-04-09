package org.anubhav.orders;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.anubhav.client.BinanceClient;
import org.anubhav.logging.LoggingConfig;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class OrderService {

    private final BinanceClient binanceClient;
    private static final Logger logger= LoggingConfig.getLogger(OrderService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OrderService(BinanceClient binanceClient) {
        this.binanceClient = binanceClient;
    }

    public OrderResponse placeOrder(String symbol
                                    , String side,String type
                                    , String quantity , String price)throws Exception {
        logger.info("Preparing order: symbol={}, side={}, type{}, quantity{}, price{}",
                symbol, side, type, quantity,price );
        // Step 1 - Build params map
        Map<String, String> params = new HashMap<>();
        params.put("symbol", symbol.toUpperCase());
        params.put("side", side.toUpperCase());
        params.put("type", type.toUpperCase());
        params.put("quantity", quantity);

        // Step 2 - Add extra params for LIMIT order
        if (type.equalsIgnoreCase("LIMIT")) {
            params.put("price", price);
            params.put("timeInForce", "GTC");
            logger.info("LIMIT order - adding price={}", price);
        }

        // Step 3 - Send request via BinanceClient
        String jsonResponse = binanceClient.sendPostRequest("/api/v3/order", params);

        // Step 4 - Parse JSON response
        logger.info("Parsing order response...");
        JsonNode node = objectMapper.readTree(jsonResponse);

        // Step 5 - Build and return OrderResponse
        OrderResponse response = new OrderResponse(
                node.path("orderId").asText(),
                node.path("symbol").asText(),
                node.path("status").asText(),
                node.path("executedQty").asText(),
                node.path("avgPrice").asText()
        );

        logger.info("Order placed successfully! OrderId={}, Status={}",
                response.orderId(), response.status());

        return response;

    }




}
