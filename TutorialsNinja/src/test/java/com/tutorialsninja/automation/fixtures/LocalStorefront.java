package com.tutorialsninja.automation.fixtures;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/** Minimal owned UI fixture. It does not reproduce or certify the external demo. */
public final class LocalStorefront implements AutoCloseable {
    private final HttpServer server;

    public LocalStorefront() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String query = exchange.getRequestURI().getRawQuery();
            String term = "";
            if (query != null) {
                for (String parameter : query.split("&")) {
                    String[] pair = parameter.split("=", 2);
                    if (pair[0].equals("search") && pair.length == 2) {
                        term = URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
                    }
                }
            }
            StringBuilder cards = new StringBuilder();
            for (String product : List.of("MacBook", "iPhone")) {
                if (!term.isBlank() && product.toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT))) {
                    cards.append("<div class='product-thumb'><h4><a href='#'>")
                            .append(product).append("</a></h4><button><span>Add to Cart</span></button></div>");
                }
            }
            String html = "<!doctype html><html lang='en'><meta charset='UTF-8'><title>Local UI Test Fixture</title>"
                    + "<body><h1>Local automation fixture</h1><a href='/search'>Search</a>"
                    + "<form action='/search' method='get'><input aria-label='Search products' name='search'>"
                    + "<button class='btn-lg' type='submit'>Search</button></form>"
                    + "<input id='button-search' type='button' value='Search'><h2>Products</h2>"
                    + (cards.isEmpty() ? "<p>There is no product that matches the search criteria.</p>" : cards)
                    + "</body></html>";
            byte[] body = html.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    public String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
