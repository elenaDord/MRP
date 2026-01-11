package org.example.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sun.net.httpserver.HttpExchange;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.exception.InvalidInputException;

/*
HttpExchange kann:
-den Request-Body lesen (getRequestBody())
-Header setzen (getResponseHeaders())
-HTTP-Status senden (sendResponseHeaders(...))
-Antwort-Body schreiben (getResponseBody()) */

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class JsonHelper {
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /* ObjectMapper` ist die zentrale Klasse von Jackson.
       Sie kann:
         - JSON-Text in Java-Objekte einlesen (`readValue`)
         - Java-Objekte in JSON umwandeln (`writeValueAsString`)
         - `SerializationFeature` erlaubt es, das Verhalten der Serialisierung (also JSON-Erstellung) zu konfigurieren.*/


    static {
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false); /*Damit Jackson ein leeres Objekt (ohne Felder) mit {} ausgibt, statt einen Fehler.*/
    }


    // Parse JSON from request body and return Java-Object with those values
    //Generic erlaubt, dass diese Methode für beliebige Typen funktioniert (User, Media, etc
    public static <T> T parseRequest(HttpExchange exchange, Class<T> clazz) throws IOException {
        InputStream is = exchange.getRequestBody();
        return mapper.readValue(is, clazz);
    }


    // Convert object to JSON string
    public static String toJson(Object object) { //object kann alles sein: Map, User, etc
        try {
            return mapper.writeValueAsString(object);
        } catch (Exception e) {
            e.printStackTrace();
            return "{}";
        }
    }

    // Send JSON response
    public static void sendResponse(HttpExchange exchange, int statusCode, Object response) throws IOException {
        String jsonResponse = toJson(response);
        byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8); //Text in Bytes konvertiert (UTF-8), da HTTP über Bytes arbeitet

        exchange.getResponseHeaders().set("Content-Type", "application/json"); //HTTP-Header setzen
        exchange.sendResponseHeaders(statusCode, responseBytes.length); //Status-Code & Länge senden

        try (OutputStream os = exchange.getResponseBody()) { //Body
            os.write(responseBytes);
        }
    }

    // Send error response
    public static void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        sendResponse(exchange, statusCode, error);
    }

    // Send success response with message
    public static void sendSuccess(HttpExchange exchange, String message) throws IOException {
        Map<String, String> success = new HashMap<>();
        success.put("message", message);
        sendResponse(exchange, 200, success);
    }

    /*
    // Parse JSON from string
    public static <T> T parseJson(String json, Class<T> clazz) throws IOException {
        return mapper.readValue(json, clazz);
    }*/

    //Parse query parameters from URL
    public static Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query != null && !query.isEmpty()) {
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length == 2) {
                    params.put(keyValue[0], keyValue[1]);
                } else if (keyValue.length == 1) {
                    params.put(keyValue[0], "");
                }
            }
        }
        return params;
    }

    // Get path segments from URI
    public static String[] getPathSegments(String path) {
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        return path.split("/");
    }

    public static String getQueryParam(String query, String key) {
        Map<String, String> params = parseQueryParams(query);
        return params.get(key);
    }

    public static Integer getQueryParamAsInt(String query, String key) {
        String value = getQueryParam(query, key);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer for query param: " + key);
        }
    }

    public static <E extends Enum<E>> E getQueryParamAsEnum(
            String query, String key, Class<E> enumClass
    ) {
        String value = getQueryParam(query, key);
        if (value == null) return null;
        try {
            return Enum.valueOf(enumClass, value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException("Invalid value for " + key + ": " + value);
        }
    }

}

/*Ein HttpExchange-Objekt repräsentiert eine einzelne HTTP-Anfrage und -Antwort, also genau eine Client-Server-Kommunikation.*/


