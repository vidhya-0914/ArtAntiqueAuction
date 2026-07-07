package com.auction;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;

import com.auction.model.User;
import com.auction.service.AuthService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class Main {

    static AuthService authService = new AuthService();

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Serve static HTML files
        server.createContext("/", exchange -> serveFile(exchange));

        // Register API
        server.createContext("/api/auth/register", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body           = new String(exchange.getRequestBody().readAllBytes());
                String fullName       = extractJson(body, "fullName");
                String email          = extractJson(body, "email");
                String password       = extractJson(body, "password");
                String confirmPassword= extractJson(body, "confirmPassword");

                String result = authService.register(fullName, email, password, confirmPassword);
                String response;
                if (result.startsWith("SUCCESS")) {
                    String[] parts = result.split(":");
                    response = "{\"success\":true,\"userId\":" + parts[1] + ",\"fullName\":\"" + parts[2] + "\",\"email\":\"" + email + "\"}";
                } else {
                    response = "{\"success\":false,\"message\":\"" + result.replace("ERROR: ", "") + "\"}";
                }
                sendResponse(exchange, 200, response);
            }
        });

        // Login API
        server.createContext("/api/auth/login", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body     = new String(exchange.getRequestBody().readAllBytes());
                String email    = extractJson(body, "email");
                String password = extractJson(body, "password");

                User loggedInUser = authService.login(email, password);
                String response;
                if (loggedInUser != null) {
                    response = "{\"success\":true,\"userId\":" + loggedInUser.getUserId() + ",\"fullName\":\"" + loggedInUser.getFullName() + "\",\"email\":\"" + loggedInUser.getEmail() + "\"}";
                } else {
                    response = "{\"success\":false,\"message\":\"Invalid email or password\"}";
                }
                sendResponse(exchange, 200, response);
            }
        });

        // Auction Create API
        server.createContext("/api/auction/create", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body         = new String(exchange.getRequestBody().readAllBytes());
                String title        = extractJson(body, "title");
                String description  = extractJson(body, "description");
                String categoryId   = extractJson(body, "categoryId");
                String startPrice   = extractJson(body, "startPrice");
                String minIncrement = extractJson(body, "minIncrement");
                String startTime    = extractJson(body, "startTime");
                String endTime      = extractJson(body, "endTime");
                String sellerId     = extractJson(body, "sellerId");

                try {
                    java.sql.Connection conn = com.auction.util.DBConnection.getConnection();
                    String sql = "INSERT INTO auction_items (seller_id, category_id, title, description, " +
                            "start_price, current_price, min_increment, start_time, end_time) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                    java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, Integer.parseInt(sellerId.isEmpty() ? "1" : sellerId));
                    stmt.setInt(2, Integer.parseInt(categoryId));
                    stmt.setString(3, title);
                    stmt.setString(4, description);
                    stmt.setDouble(5, Double.parseDouble(startPrice));
                    stmt.setDouble(6, Double.parseDouble(startPrice));
                    stmt.setDouble(7, Double.parseDouble(minIncrement));
                    stmt.setTimestamp(8, java.sql.Timestamp.valueOf(startTime.replace("T", " ") + ":00"));
                    stmt.setTimestamp(9, java.sql.Timestamp.valueOf(endTime.replace("T", " ") + ":00"));
                    stmt.executeUpdate();
                    sendResponse(exchange, 200, "{\"success\":true,\"message\":\"Auction created!\"}");
                } catch (Exception e) {
                    sendResponse(exchange, 200, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
                }
            }
        });

        // Your Auctions API
        server.createContext("/api/auction/myauctions", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                String query    = exchange.getRequestURI().getQuery();
                String sellerId = query != null ? query.replace("sellerId=", "") : "1";

                try {
                    java.sql.Connection conn = com.auction.util.DBConnection.getConnection();
                    String sql = "SELECT ai.item_id, ai.title, ai.description, ai.current_price, " +
                            "ai.start_price, ai.min_increment, ai.status, ai.start_time, ai.end_time, " +
                            "c.name as category_name, COUNT(b.bid_id) as total_bids " +
                            "FROM auction_items ai " +
                            "JOIN categories c ON c.category_id = ai.category_id " +
                            "LEFT JOIN bids b ON b.item_id = ai.item_id " +
                            "WHERE ai.seller_id = ? " +
                            "GROUP BY ai.item_id " +
                            "ORDER BY ai.created_at DESC";
                    java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, Integer.parseInt(sellerId));
                    java.sql.ResultSet rs = stmt.executeQuery();

                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) json.append(",");
                        json.append("{")
                                .append("\"itemId\":").append(rs.getInt("item_id")).append(",")
                                .append("\"title\":\"").append(rs.getString("title").replace("\"", "'")).append("\",")
                                .append("\"category\":\"").append(rs.getString("category_name")).append("\",")
                                .append("\"currentPrice\":").append(rs.getDouble("current_price")).append(",")
                                .append("\"startPrice\":").append(rs.getDouble("start_price")).append(",")
                                .append("\"minIncrement\":").append(rs.getDouble("min_increment")).append(",")
                                .append("\"status\":\"").append(rs.getString("status")).append("\",")
                                .append("\"totalBids\":").append(rs.getInt("total_bids")).append(",")
                                .append("\"startTime\":\"").append(rs.getTimestamp("start_time")).append("\",")
                                .append("\"endTime\":\"").append(rs.getTimestamp("end_time")).append("\"")
                                .append("}");
                        first = false;
                    }
                    json.append("]");
                    sendResponse(exchange, 200, json.toString());
                } catch (Exception e) {
                    sendResponse(exchange, 200, "[]");
                }
            }
        });

        // Place Bid API
        server.createContext("/api/bid/place", exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body     = new String(exchange.getRequestBody().readAllBytes());
                String itemId   = extractJson(body, "itemId");
                String bidderId = extractJson(body, "bidderId");
                String amount   = extractJson(body, "amount");

                try {
                    java.sql.Connection conn = com.auction.util.DBConnection.getConnection();
                    String sql = "{CALL sp_place_bid(?, ?, ?, ?)}";
                    java.sql.CallableStatement stmt = conn.prepareCall(sql);
                    System.out.println("DEBUG itemId=" + itemId + " bidderId=" + bidderId + " amount=" + amount);   
                    stmt.setInt(1, Integer.parseInt(itemId));
                    stmt.setInt(2, Integer.parseInt(bidderId));
                    stmt.setDouble(3, Double.parseDouble(amount));


                    stmt.registerOutParameter(4, java.sql.Types.VARCHAR);
                    stmt.execute();
                    String result = stmt.getString(4);

                    if (result.startsWith("SUCCESS")) {
                        sendResponse(exchange, 200, "{\"success\":true,\"message\":\"Bid placed successfully!\"}");
                    } else {
                        sendResponse(exchange, 200, "{\"success\":false,\"message\":\"" + result + "\"}");
                    }
                } catch (Exception e) {
                    sendResponse(exchange, 200, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
                }
            }
        });

        // Admin Panel API
        server.createContext("/api/admin/data", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                try {
                    java.sql.Connection conn = com.auction.util.DBConnection.getConnection();

                    // All Users
                    StringBuilder users = new StringBuilder("[");
                    java.sql.ResultSet rs1 = conn.createStatement().executeQuery(
                            "SELECT user_id, full_name, email, created_at FROM users");
                    boolean first = true;
                    while (rs1.next()) {
                        if (!first) users.append(",");
                        users.append("{")
                                .append("\"userId\":").append(rs1.getInt("user_id")).append(",")
                                .append("\"name\":\"").append(rs1.getString("full_name")).append("\",")
                                .append("\"email\":\"").append(rs1.getString("email")).append("\",")
                                .append("\"createdAt\":\"").append(rs1.getTimestamp("created_at")).append("\"")
                                .append("}");
                        first = false;
                    }
                    users.append("]");

                    // All Bids
                    StringBuilder bids = new StringBuilder("[");
                    java.sql.ResultSet rs2 = conn.createStatement().executeQuery(
                            "SELECT b.bid_id, u.full_name as bidder, ai.title, b.bid_amount, b.bid_time, b.is_winning " +
                            "FROM bids b " +
                            "JOIN users u ON u.user_id = b.bidder_id " +
                            "JOIN auction_items ai ON ai.item_id = b.item_id " +
                            "ORDER BY b.bid_time DESC");
                    first = true;
                    while (rs2.next()) {
                        if (!first) bids.append(",");
                        bids.append("{")
                                .append("\"bidId\":").append(rs2.getInt("bid_id")).append(",")
                                .append("\"bidder\":\"").append(rs2.getString("bidder")).append("\",")
                                .append("\"title\":\"").append(rs2.getString("title").replace("\"", "'")).append("\",")
                                .append("\"amount\":").append(rs2.getDouble("bid_amount")).append(",")
                                .append("\"time\":\"").append(rs2.getTimestamp("bid_time")).append("\",")
                                .append("\"winning\":").append(rs2.getBoolean("is_winning"))
                                .append("}");
                        first = false;
                    }
                    bids.append("]");

                    // All Auctions
                    StringBuilder auctions = new StringBuilder("[");
                    java.sql.ResultSet rs3 = conn.createStatement().executeQuery(
                            "SELECT ai.item_id, ai.title, u.full_name as seller, c.name as category, " +
                            "ai.current_price, ai.status, ai.start_time, ai.end_time, COUNT(b.bid_id) as total_bids " +
                            "FROM auction_items ai " +
                            "JOIN users u ON u.user_id = ai.seller_id " +
                            "JOIN categories c ON c.category_id = ai.category_id " +
                            "LEFT JOIN bids b ON b.item_id = ai.item_id " +
                            "GROUP BY ai.item_id ORDER BY ai.created_at DESC");
                    first = true;
                    while (rs3.next()) {
                        if (!first) auctions.append(",");
                        auctions.append("{")
                                .append("\"itemId\":").append(rs3.getInt("item_id")).append(",")
                                .append("\"title\":\"").append(rs3.getString("title").replace("\"", "'")).append("\",")
                                .append("\"seller\":\"").append(rs3.getString("seller")).append("\",")
                                .append("\"category\":\"").append(rs3.getString("category")).append("\",")
                                .append("\"currentPrice\":").append(rs3.getDouble("current_price")).append(",")
                                .append("\"status\":\"").append(rs3.getString("status")).append("\",")
                                .append("\"totalBids\":").append(rs3.getInt("total_bids")).append(",")
                                .append("\"startTime\":\"").append(rs3.getTimestamp("start_time")).append("\",")
                                .append("\"endTime\":\"").append(rs3.getTimestamp("end_time")).append("\"")
                                .append("}");
                        first = false;
                    }
                    auctions.append("]");

                    String response = "{\"users\":" + users + ",\"bids\":" + bids + ",\"auctions\":" + auctions + "}";
                    sendResponse(exchange, 200, response);

                } catch (Exception e) {
                    sendResponse(exchange, 200, "{\"error\":\"" + e.getMessage() + "\"}");
                }
            }
        });
        // Your Biddings API
server.createContext("/api/bid/mybids", exchange -> {
    if ("GET".equals(exchange.getRequestMethod())) {
        String query    = exchange.getRequestURI().getQuery();
        String bidderId = query != null ? query.replace("bidderId=", "") : "1";

        try {
            java.sql.Connection conn = com.auction.util.DBConnection.getConnection();
            String sql = "SELECT * FROM vw_user_bids WHERE bidder_id = ? ORDER BY bid_time DESC";
            java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(bidderId));
            java.sql.ResultSet rs = stmt.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");
                json.append("{")
                    .append("\"bidId\":").append(rs.getInt("bid_id")).append(",")
                    .append("\"itemId\":").append(rs.getInt("item_id")).append(",")
                    .append("\"title\":\"").append(rs.getString("title").replace("\"","'")).append("\",")
                    .append("\"category\":\"").append(rs.getString("category")).append("\",")
                    .append("\"bidAmount\":").append(rs.getDouble("bid_amount")).append(",")
                    .append("\"currentPrice\":").append(rs.getDouble("current_price")).append(",")
                    .append("\"isWinning\":").append(rs.getBoolean("is_winning")).append(",")
                    .append("\"status\":\"").append(rs.getString("status")).append("\",")
                    .append("\"endTime\":\"").append(rs.getTimestamp("end_time")).append("\",")
                    .append("\"bidTime\":\"").append(rs.getTimestamp("bid_time")).append("\"")
                    .append("}");
                first = false;
            }
            json.append("]");
            sendResponse(exchange, 200, json.toString());
        } catch (Exception e) {
            sendResponse(exchange, 200, "[]");
        }
    }
}); 
    // Results API
server.createContext("/api/auction/results", exchange -> {
    if ("GET".equals(exchange.getRequestMethod())) {
        try {
            java.sql.Connection conn = com.auction.util.DBConnection.getConnection();
            String sql = "SELECT ar.result_id, ar.final_price, ar.ended_at, " +
                         "ai.title, ai.description, c.name as category, " +
                         "u.full_name as winner_name " +
                         "FROM auction_results ar " +
                         "JOIN auction_items ai ON ai.item_id = ar.item_id " +
                         "JOIN categories c ON c.category_id = ai.category_id " +
                         "LEFT JOIN users u ON u.user_id = ar.winner_id " +
                         "ORDER BY ar.ended_at DESC";
            java.sql.ResultSet rs = conn.createStatement().executeQuery(sql);

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");
                json.append("{")
                    .append("\"title\":\"").append(rs.getString("title").replace("\"","'")).append("\",")
                    .append("\"category\":\"").append(rs.getString("category")).append("\",")
                    .append("\"finalPrice\":").append(rs.getDouble("final_price")).append(",")
                    .append("\"winner\":\"").append(rs.getString("winner_name") != null ? rs.getString("winner_name") : "No bids").append("\",")
                    .append("\"endedAt\":\"").append(rs.getTimestamp("ended_at")).append("\"")
                    .append("}");
                first = false;
            }
            json.append("]");
            sendResponse(exchange, 200, json.toString());
        } catch (Exception e) {
            sendResponse(exchange, 200, "[]");
        }
    }
});
    // Change Password API
server.createContext("/api/auth/changepassword", exchange -> {
    if ("POST".equals(exchange.getRequestMethod())) {
        String body       = new String(exchange.getRequestBody().readAllBytes());
        String userId     = extractJson(body, "userId");
        String oldPass    = extractJson(body, "oldPassword");
        String newPass    = extractJson(body, "newPassword");
        String confirmNew = extractJson(body, "confirmNew");

        String result = authService.changePassword(
            Integer.parseInt(userId), oldPass, newPass, confirmNew
        );

        if (result.startsWith("SUCCESS")) {
            sendResponse(exchange, 200, "{\"success\":true,\"message\":\"Password changed!\"}");
        } else {
            sendResponse(exchange, 200, "{\"success\":false,\"message\":\"" + result.replace("ERROR: ", "") + "\"}");
        }
    }
});
        server.setExecutor(null);
        server.start();
        System.out.println("========================================");
        System.out.println("  ArtAntique Auction Server Started!");
        System.out.println("  Open: http://localhost:8080");
        System.out.println("========================================");
    }

    static void serveFile(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/"))
            path = "/index.html";
        File file = new File("webapp" + path);
        if (file.exists()) {
            byte[] bytes = Files.readAllBytes(file.toPath());
            String contentType = path.endsWith(".html") ? "text/html"
                    : path.endsWith(".css") ? "text/css"
                            : path.endsWith(".js") ? "application/javascript" : "text/plain";
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        } else {
            String msg = "404 Not Found";
            exchange.sendResponseHeaders(404, msg.length());
            exchange.getResponseBody().write(msg.getBytes());
            exchange.getResponseBody().close();
        }
    }

    static void sendResponse(HttpExchange exchange, int code, String body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(code, body.getBytes().length);
        exchange.getResponseBody().write(body.getBytes());
        exchange.getResponseBody().close();
    }

    static String extractJson(String json, String key) {
        try {
            String search = "\"" + key + "\"";
            int idx = json.indexOf(search);
            if (idx == -1)
                return "";
            int colon = json.indexOf(":", idx);
            int start = json.indexOf("\"", colon) + 1;
            int end   = json.indexOf("\"", start);
            return json.substring(start, end);
        } catch (Exception e) {
            return "";
        }
    }
}