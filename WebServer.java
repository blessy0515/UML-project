import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Embedded Web Server using Java's built-in HttpServer.
 * Serves the glassmorphic web UI and exposes REST APIs.
 */
public class WebServer {
    private HttpServer server;
    private final int port;

    public WebServer(int port) {
        this.port = port;
    }

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
            
            // Serve static files from "web/" folder
            server.createContext("/", new StaticFileHandler());
            
            // API endpoints
            server.createContext("/api", new ApiHandler());
            
            server.setExecutor(null); // default executor
            server.start();
            System.out.println("\n[SYSTEM] Glassmorphic Web UI running at: http://localhost:" + port);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to start Web Server: " + e.getMessage());
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    /**
     * Helper to send JSON error responses.
     */
    static void sendErrorResponse(HttpExchange exchange, int statusCode, String message) throws IOException {
        String json = String.format("{\"success\":false,\"message\":\"%s\"}", message.replace("\"", "\\\""));
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    /**
     * Handler for serving static HTML/CSS/JS files from the web directory.
     */
    private static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            File file = new File("web" + path);
            if (!file.exists() || file.isDirectory()) {
                sendErrorResponse(exchange, 404, "File Not Found");
                return;
            }

            String contentType = getContentType(path);
            byte[] fileBytes = Files.readAllBytes(file.toPath());

            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, fileBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(fileBytes);
            os.close();
        }

        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".json")) return "application/json";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            return "text/plain";
        }
    }

    /**
     * Handler for REST API endpoints.
     */
    private static class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Enable CORS for testing
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            
            try {
                if (path.equals("/api/menu") && method.equals("GET")) {
                    handleGetMenu(exchange);
                } else if (path.equals("/api/auth/status") && method.equals("GET")) {
                    handleGetAuthStatus(exchange);
                } else if (path.equals("/api/auth/login") && method.equals("POST")) {
                    handleLogin(exchange);
                } else if (path.equals("/api/auth/register") && method.equals("POST")) {
                    handleRegister(exchange);
                } else if (path.equals("/api/auth/logout") && method.equals("POST")) {
                    handleLogout(exchange);
                } else if (path.equals("/api/cart") && method.equals("GET")) {
                    handleGetCart(exchange);
                } else if (path.equals("/api/cart/add") && method.equals("POST")) {
                    handleAddToCart(exchange);
                } else if (path.equals("/api/cart/update") && method.equals("POST")) {
                    handleUpdateCart(exchange);
                } else if (path.equals("/api/checkout") && method.equals("POST")) {
                    handleCheckout(exchange);
                } else if (path.equals("/api/orders") && method.equals("GET")) {
                    handleGetOrders(exchange);
                } else {
                    sendErrorResponse(exchange, 404, "Endpoint Not Found");
                }
            } catch (Exception e) {
                sendErrorResponse(exchange, 500, "Internal Server Error: " + e.getMessage());
                e.printStackTrace();
            }
        }

        private void handleGetMenu(HttpExchange exchange) throws IOException {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"menu\":[");
            synchronized (Main.menu) {
                for (int i = 0; i < Main.menu.size(); i++) {
                    sb.append(Main.menu.get(i).toJson());
                    if (i < Main.menu.size() - 1) sb.append(",");
                }
            }
            sb.append("]}");
            sendJsonResponse(exchange, 200, sb.toString());
        }

        private void handleGetAuthStatus(HttpExchange exchange) throws IOException {
            Customer current = Main.loggedInCustomer;
            if (current == null) {
                sendJsonResponse(exchange, 200, "{\"authenticated\":false}");
            } else {
                sendJsonResponse(exchange, 200, String.format(
                        "{\"authenticated\":true,\"username\":\"%s\",\"name\":\"%s\",\"phone\":\"%s\"}",
                        current.getUsername(), current.getName(), current.getPhoneNumber()
                ));
            }
        }

        private void handleLogin(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            String username = getJsonField(body, "username").toLowerCase().trim();
            String password = getJsonField(body, "password").trim();

            if (username.isEmpty() || password.isEmpty()) {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Missing fields\"}");
                return;
            }

            synchronized (Main.customerDatabase) {
                for (Customer customer : Main.customerDatabase) {
                    if (customer.getUsername().equals(username)) {
                        if (customer.checkPassword(password)) {
                            Main.loggedInCustomer = customer;
                            Main.currentCart = new Cart(); // New session cart
                            sendJsonResponse(exchange, 200, String.format(
                                    "{\"success\":true,\"message\":\"Welcome back!\",\"name\":\"%s\"}", customer.getName()
                            ));
                            return;
                        } else {
                            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Incorrect password.\"}");
                            return;
                        }
                    }
                }
            }
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Username not found.\"}");
        }

        private void handleRegister(HttpExchange exchange) throws IOException {
            String body = readBody(exchange);
            String name = getJsonField(body, "name").trim();
            String phone = getJsonField(body, "phone").trim();
            String username = getJsonField(body, "username").toLowerCase().trim();
            String password = getJsonField(body, "password").trim();

            if (name.isEmpty() || phone.isEmpty() || username.isEmpty() || password.length() < 4) {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid registration fields.\"}");
                return;
            }

            synchronized (Main.customerDatabase) {
                for (Customer c : Main.customerDatabase) {
                    if (c.getUsername().equals(username)) {
                        sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Username already taken.\"}");
                        return;
                    }
                }
                Customer newCust = new Customer(username, password, name, phone);
                Main.customerDatabase.add(newCust);
            }
            sendJsonResponse(exchange, 200, "{\"success\":true,\"message\":\"Account registered! Please log in.\"}");
        }

        private void handleLogout(HttpExchange exchange) throws IOException {
            Main.loggedInCustomer = null;
            Main.currentCart.clear();
            sendJsonResponse(exchange, 200, "{\"success\":true}");
        }

        private void handleGetCart(HttpExchange exchange) throws IOException {
            if (Main.loggedInCustomer == null) {
                sendJsonResponse(exchange, 401, "{\"message\":\"Unauthorized\"}");
                return;
            }
            sendJsonResponse(exchange, 200, Main.currentCart.toJson());
        }

        private void handleAddToCart(HttpExchange exchange) throws IOException {
            if (Main.loggedInCustomer == null) {
                sendJsonResponse(exchange, 401, "{\"message\":\"Unauthorized\"}");
                return;
            }
            String body = readBody(exchange);
            int itemId = Integer.parseInt(getJsonField(body, "itemId"));
            int quantity = Integer.parseInt(getJsonField(body, "quantity"));

            FoodItem match = null;
            synchronized (Main.menu) {
                for (FoodItem item : Main.menu) {
                    if (item.getId() == itemId) {
                        match = item;
                        break;
                    }
                }
            }

            if (match == null || quantity <= 0) {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid item or quantity.\"}");
                return;
            }

            synchronized (Main.currentCart) {
                Main.currentCart.addItem(match, quantity);
            }
            sendJsonResponse(exchange, 200, "{\"success\":true,\"message\":\"Added to cart\"}");
        }

        private void handleUpdateCart(HttpExchange exchange) throws IOException {
            if (Main.loggedInCustomer == null) {
                sendJsonResponse(exchange, 401, "{\"message\":\"Unauthorized\"}");
                return;
            }
            String body = readBody(exchange);
            int itemId = Integer.parseInt(getJsonField(body, "itemId"));
            int quantity = Integer.parseInt(getJsonField(body, "quantity"));

            boolean success;
            synchronized (Main.currentCart) {
                success = Main.currentCart.updateQuantity(itemId, quantity);
            }

            if (success) {
                sendJsonResponse(exchange, 200, "{\"success\":true}");
            } else {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Item not found in cart.\"}");
            }
        }

        private void handleCheckout(HttpExchange exchange) throws IOException {
            if (Main.loggedInCustomer == null) {
                sendJsonResponse(exchange, 401, "{\"message\":\"Unauthorized\"}");
                return;
            }

            if (Main.currentCart.isEmpty()) {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Cart is empty\"}");
                return;
            }

            String body = readBody(exchange);
            String payMethod = getJsonField(body, "paymentMethod");
            double amount = Main.currentCart.getTotalPrice();
            String transactionId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            Payment payment;
            if (payMethod.equalsIgnoreCase("UPI")) {
                String upiId = getJsonField(body, "upiId");
                payment = new UPIPayment(amount, transactionId, upiId);
            } else if (payMethod.equalsIgnoreCase("Card")) {
                String cardNum = getJsonField(body, "cardNumber");
                String expiry = getJsonField(body, "expiryDate");
                payment = new CardPayment(amount, transactionId, cardNum, expiry);
            } else {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Invalid payment method\"}");
                return;
            }

            boolean paySuccess = payment.processPayment();
            if (paySuccess) {
                Order order;
                synchronized (Main.orderDatabase) {
                    order = new Order(Main.orderIdCounter++, Main.loggedInCustomer, Main.currentCart.getItems(), amount, payment);
                    Main.orderDatabase.add(order);
                }
                Main.currentCart.clear();
                sendJsonResponse(exchange, 200, String.format("{\"success\":true,\"order\":%s}", order.toJson()));
            } else {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Payment failed.\"}");
            }
        }

        private void handleGetOrders(HttpExchange exchange) throws IOException {
            if (Main.loggedInCustomer == null) {
                sendJsonResponse(exchange, 401, "{\"message\":\"Unauthorized\"}");
                return;
            }

            ArrayList<Order> userOrders = new ArrayList<>();
            synchronized (Main.orderDatabase) {
                for (Order o : Main.orderDatabase) {
                    if (o.getCustomer().getUsername().equals(Main.loggedInCustomer.getUsername())) {
                        userOrders.add(o);
                    }
                }
            }

            // Simulate step-wise status updates
            for (Order o : userOrders) {
                if (o.getStatus().equals("PLACED")) {
                    o.setStatus("PREPARING");
                } else if (o.getStatus().equals("PREPARING")) {
                    o.setStatus("OUT_FOR_DELIVERY");
                } else if (o.getStatus().equals("OUT_FOR_DELIVERY")) {
                    o.setStatus("DELIVERED");
                }
            }

            StringBuilder sb = new StringBuilder();
            sb.append("{\"orders\":[");
            for (int i = 0; i < userOrders.size(); i++) {
                sb.append(userOrders.get(i).toJson());
                if (i < userOrders.size() - 1) sb.append(",");
            }
            sb.append("]}");
            sendJsonResponse(exchange, 200, sb.toString());
        }

        // --- HTTP HELPER METHODS ---

        private String readBody(HttpExchange exchange) throws IOException {
            InputStream is = exchange.getRequestBody();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = is.read(buffer)) != -1) {
                bos.write(buffer, 0, len);
            }
            return bos.toString(StandardCharsets.UTF_8);
        }

        private void sendJsonResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }

        /**
         * Quick JSON parsing utility to search for a key in a flat JSON string.
         */
        private String getJsonField(String json, String field) {
            String pattern = "\"" + field + "\":\"";
            int start = json.indexOf(pattern);
            if (start == -1) {
                pattern = "\"" + field + "\":";
                start = json.indexOf(pattern);
                if (start == -1) return "";
                int end = json.indexOf(",", start + pattern.length());
                if (end == -1) end = json.indexOf("}", start + pattern.length());
                if (end == -1) return "";
                return json.substring(start + pattern.length(), end).trim();
            }
            int end = json.indexOf("\"", start + pattern.length());
            if (end == -1) return "";
            return json.substring(start + pattern.length(), end);
        }
    }
}
