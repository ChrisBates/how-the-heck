package dev.chris.howtheheck.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.chris.howtheheck.HowTheHeck;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Handles OpenAI-compatible Chat Completions API format.
 * Works with Ollama, OpenRouter, LM Studio, and any OpenAI-compatible endpoint.
 * POST to /v1/chat/completions with Authorization: Bearer header.
 */
public class OpenAiProvider {

    public static HttpRequest buildRequest(String endpoint, String apiKey, String model,
                                           int maxTokens, String systemPrompt,
                                           MessageHistory history) {
        JsonObject body = new JsonObject();
        body.addProperty("model", model);
        body.addProperty("max_completion_tokens", maxTokens);

        JsonArray messages = new JsonArray();

        // System message first
        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content", systemPrompt);
        messages.add(systemMsg);

        // Conversation history
        for (MessageHistory.Entry entry : history.getEntries()) {
            JsonObject msg = new JsonObject();
            msg.addProperty("role", entry.role());
            msg.addProperty("content", entry.content());
            messages.add(msg);
        }
        body.add("messages", messages);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()));

        // Only add auth header if API key is provided (Ollama doesn't need one)
        if (apiKey != null && !apiKey.isEmpty()) {
            builder.header("Authorization", "Bearer " + apiKey);
        }

        return builder.build();
    }

    public static String parseResponse(HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            return parseError(response.body(), response.statusCode());
        }

        try {
            JsonObject obj = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray choices = obj.getAsJsonArray("choices");
            if (choices != null && !choices.isEmpty()) {
                JsonObject message = choices.get(0).getAsJsonObject().getAsJsonObject("message");
                return message.get("content").getAsString();
            }
            return "No response from AI.";
        } catch (Exception e) {
            HowTheHeck.LOGGER.error("Failed to parse OpenAI response", e);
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
