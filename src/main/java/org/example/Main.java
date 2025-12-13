package org.example;

import com.sun.net.httpserver.HttpServer;
import org.example.controller.AuthController;
import org.example.controller.FavoritesController;
import org.example.controller.MediaController;
import org.example.controller.RatingController;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) {

        try {
            // Server auf Port 8000 erstellen
            HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

            // Handler für verschiedene Pfade
            server.createContext("/api/auth", new AuthController());
            server.createContext("/api/media", new MediaController());
            server.createContext("/api/favorite", new FavoritesController());
            server.createContext("/api/ratings", new RatingController());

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

