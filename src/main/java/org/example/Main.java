package org.example;

import com.sun.net.httpserver.HttpServer;
import org.example.controller.AuthController;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        // Server auf Port 8000 erstellen
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

        // Handler für verschiedene Pfade registrieren
        server.createContext("/api/auth", new AuthController());
       /* server.createContext("/hello", new HelloHandler());
        server.createContext("/api/user", new UserHandler());*/

        // Executor setzen (null = Standard-Executor)
        server.setExecutor(null);

        // Server starten
        server.start();
        System.out.println("Server läuft auf http://localhost:8000");
    }
}

