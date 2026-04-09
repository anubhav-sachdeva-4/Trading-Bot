package org.anubhav.orders;

public  record OrderResponse(
        String orderId,
        String symbol,
        String status,
        String executedQty,
        String avgPrice
) {}




