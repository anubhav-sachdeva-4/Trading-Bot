# Binance Trading Bot (Java)

A Java-based trading bot that places Market and Limit orders
on Binance Spot Testnet via REST API.

---

## Tech Stack
- Java 21
- Maven
- OkHttp (HTTP requests)
- Jackson (JSON parsing)
- SLF4J + Logback (Logging)
- Commons Codec (HMAC SHA256 signature)

---

## Project Structure (src/main/java/org/anubhav/)
├── cli/
│   └── Main.java              → Entry point, interactive console
├── client/
│   └── BinanceClient.java     → Handles API communication
├── orders/
│   ├── OrderService.java      → Order placement logic
│   └── OrderResponse.java     → Holds order response data
├── validators/
│   ├── InputValidator.java    → Validates all user inputs
│   └── ValidationException.java → Custom exception class
└── logging/
└── LoggingConfig.java     → Logger configuration

---

## Setup Steps

### 1. Clone the Repository
git clone https://github.com/yourusername/trading-bot.git
cd trading-bot

### 2. Configure API Keys
Open `src/main/resources/config.properties` and add your keys:
api.key=YOUR_API_KEY
secret.key=YOUR_SECRET_KEY
base.url=https://testnet.binance.vision
endpoint=/api/v3/order

To get API keys:
- Go to https://testnet.binance.vision
- Login with GitHub
- Generate HMAC-SHA-256 Key
- Copy API Key and Secret Key

### 3. Build the Project
mvn clean install

### 4. Run the Project
Run `Main.java` from IntelliJ or use:
mvn exec:java -Dexec.mainClass="org.anubhav.cli.Main"

---

## How to Use

When you run the bot it will ask you questions one by one:
====================================
Welcome to Binance Trading Bot
Enter trading symbol (e.g. BTCUSDT): ETHUSDT
Enter side (BUY / SELL): SELL
Enter order type (MARKET / LIMIT): MARKET
Enter quantity (e.g. 0.01): 0.01
====================================
ORDER REQUEST SUMMARY
Symbol   : ETHUSDT
Side     : SELL
Type     : MARKET
Quantity : 0.01
Confirm order? (yes/no): yes

---

## Example Orders

### MARKET Order
Symbol   → ETHUSDT
Side     → SELL
Type     → MARKET
Quantity → 0.01
Expected Status: `FILLED`

### LIMIT Order
Symbol   → BTCUSDT
Side     → BUY
Type     → LIMIT
Quantity → 0.01
Price    → 60000
Expected Status: `NEW` (waits for price to reach 60000)

---

## Validation Rules

| Field    | Rule                              |
|----------|-----------------------------------|
| Symbol   | Cannot be empty                   |
| Side     | Must be BUY or SELL               |
| Type     | Must be MARKET or LIMIT           |
| Quantity | Must be a positive number         |
| Price    | Required and positive for LIMIT   |

---

## Logging

All logs are saved to:
logs/trading-bot.log

Log format:
2026-04-08 13:16:15 [main] INFO  BinanceClient - Sending POST request
2026-04-08 13:16:16 [main] INFO  OrderService  - Order placed! OrderId=2970106

---

## Assumptions

1. Used **Binance Spot Testnet** instead of Futures Testnet
   because Futures Testnet redirects to real Binance in India
2. Base URL used: `https://testnet.binance.vision`
3. Endpoint used: `/api/v3/order`
4. Interactive console used instead of CLI arguments
   for better user experience

---

## Log Files

Log files from test orders are available in the `logs/` folder:
- `trading-bot.log` contains both MARKET and LIMIT order logs