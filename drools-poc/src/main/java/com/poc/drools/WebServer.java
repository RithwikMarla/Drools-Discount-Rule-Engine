package com.poc.drools;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class WebServer {

    private static final RuleEngineService RULES = new RuleEngineService();

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", WebServer::handleForm);
        server.createContext("/evaluate", WebServer::handleEvaluate);
        server.setExecutor(null);
        server.start();
        System.out.println("Drools POC UI running at http://localhost:" + port);
    }

    private static void handleForm(HttpExchange exchange) throws IOException {
        respondHtml(exchange, formPage());
    }

    private static void handleEvaluate(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }
        Map<String, String> params = parseForm(exchange);

        String name = params.getOrDefault("name", "Guest");
        Customer.Tier tier = Customer.Tier.valueOf(params.getOrDefault("tier", "REGULAR"));
        double total = Double.parseDouble(params.getOrDefault("total", "0"));
        String coupon = params.getOrDefault("coupon", "").trim();
        if (coupon.isEmpty()) {
            coupon = "NONE";
        }

        Order order = new Order("WEB-" + Integer.toHexString(params.hashCode()), total, coupon);
        Customer customer = new Customer(name, tier);
        int rulesFired = RULES.evaluate(order, customer);

        respondHtml(exchange, resultPage(order, customer, rulesFired));
    }

    private static Map<String, String> parseForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> params = new HashMap<>();
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            params.put(key, value);
        }
        return params;
    }

    private static void respondHtml(HttpExchange exchange, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String formPage() {
        return "<!DOCTYPE html><html><head><title>Drools Discount Engine POC</title>"
                + "<style>" + CSS + "</style></head><body>"
                + "<div class='card'>"
                + "<h1>Order Discount Rule Engine</h1>"
                + "<form method='POST' action='/evaluate'>"
                + "<label>Customer name<input type='text' name='name' value='Alice' required></label>"
                + "<label>Tier<select name='tier'>"
                + "<option value='GOLD'>GOLD</option>"
                + "<option value='SILVER'>SILVER</option>"
                + "<option value='REGULAR' selected>REGULAR</option>"
                + "</select></label>"
                + "<label>Order total (₹)<input type='number' step='0.01' name='total' value='1899' required></label>"
                + "<label>Coupon code<input type='text' name='coupon' placeholder='e.g. SAVE15'></label>"
                + "<button type='submit'>Evaluate rules</button>"
                + "</form></div></body></html>";
    }

    private static String resultPage(Order order, Customer customer, int rulesFired) {
        StringBuilder rulesHtml = new StringBuilder();
        for (String rule : order.getAppliedRules()) {
            rulesHtml.append("<li>").append(rule).append("</li>");
        }
        if (rulesHtml.length() == 0) {
            rulesHtml.append("<li><em>No discount rules matched</em></li>");
        }

        return "<!DOCTYPE html><html><head><title>Result</title><style>" + CSS + "</style></head><body>"
                + "<div class='card'>"
                + "<h1>Result for " + customer.getName() + " (" + customer.getTier() + ")</h1>"
                + "<p>" + rulesFired + " rule(s) fired.</p>"
                + (order.isInvalidCoupon()
                        ? "<p class='error'>Invalid coupon code: '" + order.getCouponCode() + "'</p>" : "")
                + "<ul>" + rulesHtml + "</ul>"
                + "<table>"
                + "<tr><td>Order total</td><td>₹" + String.format("%.2f", order.getTotal()) + "</td></tr>"
                + "<tr><td>Coupon</td><td>" + order.getCouponCode()
                + (order.isInvalidCoupon() ? " (invalid)" : "") + "</td></tr>"
                + "<tr><td>Total discount</td><td>" + String.format("%.0f", order.getDiscountPercent()) + "%</td></tr>"
                + "<tr><td><strong>Final total</strong></td><td><strong>₹"
                + String.format("%.2f", order.getFinalTotal()) + "</strong></td></tr>"
                + "</table>"
                + "<a href='/'>&larr; Try another order</a>"
                + "</div></body></html>";
    }

    private static final String CSS =
            "body{font-family:system-ui,sans-serif;background:#f4f5f7;margin:0;padding:40px;}"
            + ".card{max-width:480px;margin:0 auto;background:#fff;padding:32px;border-radius:12px;"
            + "box-shadow:0 2px 12px rgba(0,0,0,.08);}"
            + "h1{font-size:20px;margin-top:0;}"
            + "label{display:block;margin-bottom:16px;font-size:14px;color:#333;}"
            + "input,select{display:block;width:100%;padding:8px;margin-top:4px;box-sizing:border-box;"
            + "border:1px solid #ccc;border-radius:6px;font-size:14px;}"
            + "button{background:#2563eb;color:#fff;border:none;padding:10px 18px;border-radius:6px;"
            + "font-size:14px;cursor:pointer;}"
            + "button:hover{background:#1d4ed8;}"
            + "table{width:100%;border-collapse:collapse;margin-top:16px;}"
            + "td{padding:6px 0;border-bottom:1px solid #eee;font-size:14px;}"
            + "ul{padding-left:20px;font-size:14px;}"
            + ".error{color:#dc2626;font-weight:600;}"
            + "a{display:inline-block;margin-top:16px;color:#2563eb;text-decoration:none;font-size:14px;}";
}
