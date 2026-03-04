package dev.chris.howtheheck.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.chris.howtheheck.HowTheHeck;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Handles Anthropic Messages API format.
 * POST to /v1/messages with x-api-key header.
 */
public class AnthropicProvider {

    public static HttpRequest buildRequest(String endpoint, String apiKey, String model,
                                           int maxTokens, String systemPrompt,
                                           MessageHistory history) {
        JsonObject body = new JsonObject();
        body.addProperty("model", model);
        body.addProperty("max_tokens", maxTokens);
        body.addProperty("system", systemPrompt);

        JsonArray messages = new JsonArray();
        for (MessageHistory.Entry entry : history.getEntries()) {
            JsonObject msg = new JsonObject();
            msg.addProperty("role", entry.role());
            msg.addProperty("content", entry.content());
            messages.add(msg);
        }
        body.add("messages", messages);

        return HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
    }

    public static String parseResponse(HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            return parseError(response.body(), response.statusCode());
        }

        try {
            JsonObject obj = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray content = obj.getAsJsonArray("content");
            StringBuilder text = new StringBuilder();
            for (var element : content) {
                JsonObject block = element.getAsJsonObject();
                if ("text".equals(block.get("type").getAsString())) {
                    text.append(block.get("text").getAsString());
                }
            }
            return text.toString();
        } catch (Exception e) {
            HowTheHeck.LOGGER.error("Failed to parse Anthropic response", e);
            return "Oops, couldn't understand the AI response. Try again!";
        }
    }

    private static String parseError(String body, int statusCode) {
        try {
            String msg = JsonParser.parseString(body).getAsJsonObject()
                    .getAsJsonObject("error")
                    .get("message").getAsString();
            return "API error (" + statusCode + "): " + msg;
        } catch (Exception e) {
            return "API error (" + statusCode + "): " + body;
        }
    }
}
