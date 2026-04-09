package org.anubhav.cli;

import org.anubhav.client.BinanceClient;
import org.anubhav.logging.LoggingConfig;
import org.anubhav.orders.OrderResponse;
import org.anubhav.orders.OrderService;
import org.anubhav.validators.InputValidator;
import org.anubhav.validators.ValidationException;
import org.slf4j.Logger;

import java.io.InputStream;
import java.util.Properties;
import java.util.Scanner;

public class Main {

    private static final Logger logger = LoggingConfig.getLogger(Main.class);
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("   Welcome to Binance Trading Bot  ");
        System.out.println("====================================\n");

        try {
            // Step 1 - Load config.properties
            Properties props = new Properties();
            InputStream input = Main.class
                    .getClassLoader()
                    .getResourceAsStream("config.properties");
            props.load(input);

            String apiKey    = props.getProperty("api.key");
            String secretKey = props.getProperty("secret.key");
            String baseUrl   = props.getProperty("base.url");

            logger.info("Config loaded successfully");

            // Step 2 - Ask user for inputs
            String symbol   = askSymbol();
            String side     = askSide();
            String type     = askOrderType();
            String quantity = askQuantity();
            String price    = askPrice(type);

            // Step 3 - Validate all inputs
            InputValidator.validateSymbol(symbol);
            InputValidator.validateSide(side);
            InputValidator.validateOrderType(type);
            InputValidator.validateQuantity(quantity);
            InputValidator.validatePrice(price, type);

            logger.info("All inputs validated successfully");

            // Step 4 - Print order summary
            System.out.println("\n====================================");
            System.out.println("       ORDER REQUEST SUMMARY        ");
            System.out.println("====================================");
            System.out.println("Symbol   : " + symbol.toUpperCase());
            System.out.println("Side     : " + side.toUpperCase());
            System.out.println("Type     : " + type.toUpperCase());
            System.out.println("Quantity : " + quantity);
            if (type.equalsIgnoreCase("LIMIT")) {
                System.out.println("Price    : " + price);
            }
            System.out.println("====================================");

            // Step 5 - Confirm order
            System.out.print("\nConfirm order? (yes/no): ");
            String confirm = scanner.nextLine().trim();
            if (!confirm.equalsIgnoreCase("yes")) {
                System.out.println("❌ Order cancelled by user.");
                logger.info("Order cancelled by user");
                return;
            }

            // Step 6 - Place order
            BinanceClient binanceClient = new BinanceClient(apiKey, secretKey, baseUrl);
            OrderService orderService   = new OrderService(binanceClient);

            logger.info("Placing order...");
            OrderResponse response = orderService.placeOrder(
                    symbol, side, type, quantity, price
            );

            // Step 7 - Print response
            System.out.println("\n====================================");
            System.out.println("          ORDER RESPONSE            ");
            System.out.println("====================================");
            System.out.println("Order ID     : " + response.orderId());
            System.out.println("Symbol       : " + response.symbol());
            System.out.println("Status       : " + response.status());
            System.out.println("Executed Qty : " + response.executedQty());
            System.out.println("Avg Price    : " + response.avgPrice());
            System.out.println("====================================");
            System.out.println("✅ Order placed successfully!");

            logger.info("Order completed! OrderId={}", response.orderId());

        } catch (ValidationException e) {
            System.out.println("\n❌ Validation Error: " + e.getMessage());
            logger.error("Validation failed: {}", e.getMessage());

        } catch (Exception e) {
            System.out.println("\n❌ Error: " + e.getMessage());
            logger.error("Unexpected error: {}", e.getMessage());
        }
    }

    // Ask Symbol
    private static String askSymbol() {
        while (true) {
            try {
                System.out.print("Enter trading symbol (e.g. BTCUSDT): ");
                String symbol = scanner.nextLine().trim();
                InputValidator.validateSymbol(symbol);
                return symbol;
            } catch (ValidationException e) {
                System.out.println("⚠️  " + e.getMessage() + " Please try again.");
            }
        }
    }

    // Ask Side
    private static String askSide() {
        while (true) {
            try {
                System.out.print("Enter side (BUY / SELL): ");
                String side = scanner.nextLine().trim();
                InputValidator.validateSide(side);
                return side;
            } catch (ValidationException e) {
                System.out.println("⚠️  " + e.getMessage() + " Please try again.");
            }
        }
    }

    // Ask Order Type
    private static String askOrderType() {
        while (true) {
            try {
                System.out.print("Enter order type (MARKET / LIMIT): ");
                String type = scanner.nextLine().trim();
                InputValidator.validateOrderType(type);
                return type;
            } catch (ValidationException e) {
                System.out.println("⚠️  " + e.getMessage() + " Please try again.");
            }
        }
    }

    // Ask Quantity
    private static String askQuantity() {
        while (true) {
            try {
                System.out.print("Enter quantity (e.g. 0.01): ");
                String quantity = scanner.nextLine().trim();
                InputValidator.validateQuantity(quantity);
                return quantity;
            } catch (ValidationException e) {
                System.out.println("⚠️  " + e.getMessage() + " Please try again.");
            }
        }
    }

    // Ask Price
    private static String askPrice(String type) {
        if (type.equalsIgnoreCase("MARKET")) {
            return null;
        }
        while (true) {
            try {
                System.out.print("Enter price (required for LIMIT order): ");
                String price = scanner.nextLine().trim();
                InputValidator.validatePrice(price, type);
                return price;
            } catch (ValidationException e) {
                System.out.println("⚠️  " + e.getMessage() + " Please try again.");
            }
        }
    }
}