package dev.chris.howtheheck.ai;

import dev.chris.howtheheck.HowTheHeck;
import dev.chris.howtheheck.HowTheHeckConfig;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class AiService {
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * Send a chat message and get a response asynchronously.
     */
    public static CompletableFuture<String> sendChat(MessageHistory history, String recipeContext) {
        String systemPrompt = SystemPromptBuilder.buildChat(recipeContext);
        return send(history, systemPrompt);
    }

    /**
     * Ask the AI to plan a project (returns numbered steps).
     */
    public static CompletableFuture<String> planProject(String goal, String recipeContext) {
        String systemPrompt = SystemPromptBuilder.buildProjectPlan(recipeContext);
        MessageHistory tempHistory = new MessageHistory();
        tempHistory.addUser("Plan a project for me: " + goal);
        return send(tempHistory, systemPrompt);
    }

    private static CompletableFuture<String> send(MessageHistory history, String systemPrompt) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String provider = HowTheHeckConfig.PROVIDER.get();
                String apiKey = HowTheHeckConfig.API_KEY.get();
                String endpoint = HowTheHeckConfig.API_ENDPOINT.get();
                String model = HowTheHeckConfig.MODEL.get();
                int maxTokens = HowTheHeckConfig.MAX_TOKENS.get();

                if (endpoint.isEmpty()) {
                    return "Set your API endpoint in the config! (Mods > How The Heck > Config)";
                }

                if ("anthropic".equalsIgnoreCase(provider) && apiKey.isEmpty()) {
                    return "Set your Anthropic API key in the config! (Mods > How The Heck > Config)";
                }

                HttpRequest request;
                if ("anthropic".equalsIgnoreCase(provider)) {
                    request = AnthropicProvider.buildRequest(
                            endpoint, apiKey, model, maxTokens, systemPrompt, history);
                } else {
                    request = OpenAiProvider.buildRequest(
                            endpoint, apiKey, model, maxTokens, systemPrompt, history);
                }

                HttpResponse<String> response = HTTP_CLIENT.send(
                        request, HttpResponse.BodyHandlers.ofString());

                if ("anthropic".equalsIgnoreCase(provider)) {
                    return AnthropicProvider.parseResponse(response);
                } else {
                    return OpenAiProvider.parseResponse(response);
                }

            } catch (Exception e) {
                HowTheHeck.LOGGER.error("AI request failed", e);
                return "Oops, something went wrong talking to the AI: " + e.getMessage();
            }
        });
    }
}
