package org.anubhav.validators;

import org.anubhav.logging.LoggingConfig;

import org.slf4j.Logger;

public class InputValidator {
    private static final Logger logger = LoggingConfig.getLogger(InputValidator.class);
    public static void validateSymbol(String symbol) {
        if (symbol == null || symbol.trim().isEmpty()) {
            logger.error("Invalid symbol: {}", symbol);
            throw new ValidationException("Symbol cannot be empty");
        }
        logger.info("Symbol validated: {}", symbol);
    }

    // Validate Side
    public static void validateSide(String side) {
        if (!side.equalsIgnoreCase("BUY") && !side.equalsIgnoreCase("SELL")) {
            logger.error("Invalid side: {}", side);
            throw new ValidationException("Invalid side. Must be BUY or SELL");
        }
        logger.info("Side validated: {}", side);
    }

    // Validate Order Type
    public static void validateOrderType(String type) {
        if (!type.equalsIgnoreCase("MARKET") && !type.equalsIgnoreCase("LIMIT")) {
            logger.error("Invalid order type: {}", type);
            throw new ValidationException("Invalid order type. Must be MARKET or LIMIT");
        }
        logger.info("Order type validated: {}", type);
    }

    // Validate Quantity
    public static void validateQuantity(String quantity) {
        try {
            double qty = Double.parseDouble(quantity);
            if (qty <= 0) {
                logger.error("Invalid quantity: {}", quantity);
                throw new ValidationException("Quantity must be greater than 0");
            }
            logger.info("Quantity validated: {}", quantity);
        } catch (NumberFormatException e) {
            logger.error("Quantity is not a number: {}", quantity);
            throw new ValidationException("Quantity must be a valid number");
        }
    }

    // Validate Price
    public static void validatePrice(String price, String type) {
        if (type.equalsIgnoreCase("LIMIT")) {
            if (price == null || price.trim().isEmpty()) {
                logger.error("Price is required for LIMIT order");
                throw new ValidationException("Price is required for LIMIT orders");
            }
            try {
                double p = Double.parseDouble(price);
                if (p <= 0) {
                    logger.error("Invalid price: {}", price);
                    throw new ValidationException("Price must be greater than 0");
                }
                logger.info("Price validated: {}", price);
            } catch (NumberFormatException e) {
                logger.error("Price is not a number: {}", price);
                throw new ValidationException("Price must be a valid number");
            }
        }
    }
}
