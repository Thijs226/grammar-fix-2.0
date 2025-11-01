
package com.thijs226.grammarfix.network;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thijs226.grammarfix.config.Config;

public class GrammarApi {

    private static final Gson GSON = new Gson();
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final URI POE_ENDPOINT = URI.create("https://api.poe.com/v1/chat/completions");

    public static CompletableFuture<String> correctGrammar(String message) {
        Config cfg = Config.getInstance();
        String key = cfg.apiKey == null ? "" : cfg.apiKey.trim();
        if (key == null || key.isBlank()) {
            return CompletableFuture.completedFuture(null);
        }

    JsonObject body = new JsonObject();
    body.addProperty("model", cfg.getBotSlug());

    JsonArray messages = new JsonArray();
    JsonObject userMessage = new JsonObject();
    userMessage.addProperty("role", "user");
    userMessage.addProperty("content", message);
    messages.add(userMessage);
    body.add("messages", messages);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(POE_ENDPOINT)
                .header("Authorization", "Bearer " + key)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();

        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(resp -> {
                    if (resp.statusCode() != 200) {
                        return null;
                    }

                    JsonObject root = GSON.fromJson(resp.body(), JsonObject.class);
                    if (root == null) {
                        return null;
                    }

                    JsonArray choices = root.getAsJsonArray("choices");
                    if (choices == null || choices.isEmpty()) {
                        return null;
                    }

                    JsonElement firstChoice = choices.get(0);
                    if (!firstChoice.isJsonObject()) {
                        return null;
                    }

                    JsonObject messageObject = firstChoice.getAsJsonObject().getAsJsonObject("message");
                    if (messageObject == null || !messageObject.has("content")) {
                        return null;
                    }

                    return cleanResponse(messageObject.get("content").getAsString());
                })
                .exceptionally(e -> null);
    }

    private static String cleanResponse(String raw) {
        if (raw == null) {
            return null;
        }

        String trimmed = raw.trim();

        // Poe wraps API responses in a code fence for the web UI; strip it if present for in-game display.
        if (trimmed.startsWith("```")) {
            int firstLineBreak = trimmed.indexOf('\n');
            if (firstLineBreak == -1) {
                return "";
            }
            trimmed = trimmed.substring(firstLineBreak + 1).trim();
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3).trim();
            }
        }

        if (trimmed.endsWith("Copy code")) {
            trimmed = trimmed.substring(0, trimmed.length() - "Copy code".length()).trim();
        }

        return trimmed;
    }
}
