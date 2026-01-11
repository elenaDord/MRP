package org.example.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.service.LeaderboardService;
import org.example.utils.JsonHelper;

import java.io.IOException;

public class LeaderboardController implements HttpHandler {

    private final LeaderboardService service = new LeaderboardService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("GET")) {
            JsonHelper.sendError(exchange, 405, "Method not allowed");
            return;
        }

        try {
            JsonHelper.sendResponse(exchange, 200,
                    service.getLeaderboard(10)
            );
        } catch (Exception e) {
            e.printStackTrace();
            JsonHelper.sendError(exchange, 500, e.getMessage());
        }
    }
}
