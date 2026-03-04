package dev.chris.howtheheck;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class HowTheHeckConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.ConfigValue<String> PROVIDER = BUILDER
            .comment("AI provider format: 'anthropic' or 'openai' (works with Ollama, OpenRouter, LM Studio, etc.)")
            .define("provider", "anthropic");

    public static final ModConfigSpec.ConfigValue<String> API_KEY = BUILDER
            .comment("Your API key. For Anthropic: get one at console.anthropic.com. For Ollama: leave empty.")
            .define("apiKey", "");

    public static final ModConfigSpec.ConfigValue<String> API_ENDPOINT = BUILDER
            .comment("API endpoint URL. Anthropic: https://api.anthropic.com/v1/messages, OpenAI-compatible: http://localhost:11434/v1/chat/completions (Ollama)")
            .define("apiEndpoint", "https://api.anthropic.com/v1/messages");

    public static final ModConfigSpec.ConfigValue<String> MODEL = BUILDER
            .comment("AI model to use (e.g., claude-sonnet-4-5-20250929, llama3.1, etc.)")
            .define("model", "claude-sonnet-4-5-20250929");

    public static final ModConfigSpec.IntValue MAX_TOKENS = BUILDER
            .comment("Maximum tokens in AI response (higher = longer answers, more cost)")
            .defineInRange("maxTokens", 1024, 100, 4096);

    public static final ModConfigSpec.IntValue FONT_SCALE = BUILDER
            .comment("Font scale percentage for the HowTheHeck screen (100 = normal, 150 = larger)")
            .defineInRange("fontScale", 100, 100, 200);

    static final ModConfigSpec SPEC = BUILDER.build();

    /**
     * Update all config values in memory and write the TOML file to disk.
     * In-memory values take effect immediately; file ensures persistence across restarts.
     */
    public static void saveToConfig(String provider, String apiKey, String endpoint,
                                    String model, int maxTokens, int fontScale) {
        PROVIDER.set(provider);
        API_KEY.set(apiKey);
        API_ENDPOINT.set(endpoint);
        MODEL.set(model);
        MAX_TOKENS.set(maxTokens);
        FONT_SCALE.set(fontScale);

        // Write TOML file so the settings survive a restart
        Path configFile = Minecraft.getInstance().gameDirectory.toPath()
                .resolve("config")
                .resolve("howtheheck-client.toml");
        try {
            String toml = buildToml(provider, apiKey, endpoint, model, maxTokens, fontScale);
            Files.writeString(configFile, toml);
        } catch (IOException e) {
            HowTheHeck.LOGGER.error("Failed to write config file", e);
        }
    }

    private static String buildToml(String provider, String apiKey, String endpoint,
                                    String model, int maxTokens, int fontScale) {
        return "#How The Heck mod configuration\n" +
               "\n" +
               "#AI provider: 'anthropic' or 'openai'\n" +
               "provider = " + quote(provider) + "\n" +
               "\n" +
               "#Your API key\n" +
               "apiKey = " + quote(apiKey) + "\n" +
               "\n" +
               "#API endpoint URL\n" +
               "apiEndpoint = " + quote(endpoint) + "\n" +
               "\n" +
               "#AI model to use\n" +
               "model = " + quote(model) + "\n" +
               "\n" +
               "#Maximum tokens in AI response\n" +
               "maxTokens = " + maxTokens + "\n" +
               "\n" +
               "#Font scale percentage (100 = normal)\n" +
               "fontScale = " + fontScale + "\n";
    }

    private static String quote(String s) {
        // Escape backslashes and quotes for TOML string literals
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
