package org.example;

import com.sun.net.httpserver.HttpServer;
import org.example.controller.*;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) {

        try {
            // Server auf Port 8000 erstellen
            HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

            // Handler für verschiedene Pfade
            server.createContext("/api/auth", new AuthController());
            server.createContext("/api/leaderboard", new LeaderboardController());
            server.createContext("/api/userprofile", new UserController());
            server.createContext("/api/userStats", new UserStatsController());
            server.createContext("/api/media", new MediaController());
            server.createContext("/api/favorite", new FavoritesController());
            server.createContext("/api/ratings", new RatingController());
            server.createContext("/api/recommendation", new RecommendationController());

            // Executor setzen (null = Standard-Executor)
            server.setExecutor(null);

            // Server starten
            server.start();
            System.out.println("Server läuft auf http://localhost:8000");
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

