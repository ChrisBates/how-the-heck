package dev.chris.howtheheck.client;

import dev.chris.howtheheck.HowTheHeck;
import dev.chris.howtheheck.HowTheHeckConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.List;

public class SettingsScreen extends Screen {

    private static final int BG_COLOR     = 0xDD1a1a2e;
    private static final int PANEL_BORDER = 0xFF3a3a5c;
    private static final int HEADER_COLOR = 0xFF6c5ce7;
    private static final int LABEL_COLOR  = 0xFFcccccc;
    private static final int ROW_H = 20;
    private static final int GAP  = 8;

    // Per-provider preset models (last entry is always "Custom")
    private static final List<String> ANTHROPIC_MODELS = List.of(
            "claude-opus-4-6",
            "claude-sonnet-4-5-20250929",
            "claude-haiku-4-5-20251001",
            "Custom"
    );
    private static final List<String> OPENAI_MODELS = List.of(
            "gpt-5.2",
            "gpt-4.1",
            "gpt-4.1-mini",
            "Custom"
    );
    private static final List<String> GEMINI_MODELS = List.of(
            "gemini-3.1-pro-latest",
            "gemini-2.5-flash",
            "gemini-3.1-flash-lite",
            "Custom"
    );
    private static final String ANTHROPIC_ENDPOINT = "https://api.anthropic.com/v1/messages";
    private static final String OPENAI_ENDPOINT    = "https://api.openai.com/v1/chat/completions";
    private static final String GEMINI_ENDPOINT    = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";

    private final Screen parent;

    // Widgets
    private CycleButton<String> providerBtn;
    private CycleButton<String> modelBtn;
    private EditBox customModelBox;
    private EditBox apiKeyBox;
    private EditBox endpointBox;

    // Current state
    private String selectedProvider;
    private String selectedModel;

    public SettingsScreen(Screen parent) {
        super(Component.literal("\u2699 How The Heck - Settings"));
        this.parent = parent;
        this.selectedProvider = HowTheHeckConfig.PROVIDER.get();
        this.selectedModel    = HowTheHeckConfig.MODEL.get();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {}

    @Override
    protected void init() {
        super.init();

        int panelW    = Math.min(380, this.width - 30);
        int panelLeft = (this.width - panelW) / 2;
        int panelTop  = 20;
        int x         = panelLeft + GAP * 2;
        int fieldW    = panelW - GAP * 4;

        int y = panelTop + 28; // below title

        // ── Provider ─────────────────────────────────────
        List<String> providerOptions = List.of("anthropic", "openai", "gemini");
        providerBtn = CycleButton.<String>builder(s -> Component.literal(switch (s) {
                        case "anthropic" -> "Anthropic (Claude)";
                        case "gemini"    -> "Google Gemini";
                        default          -> "OpenAI / Compatible";
                }))
                .withValues(providerOptions)
                .withInitialValue(providerOptions.contains(selectedProvider)
                        ? selectedProvider : "anthropic")
                .create(x, y, fieldW, ROW_H,
                        Component.literal("Provider"),
                        (btn, val) -> onProviderChanged(val));
        this.addRenderableWidget(providerBtn);
        y += ROW_H + GAP;

        // ── Model ─────────────────────────────────────────
        List<String> modelList = modelListFor(selectedProvider);
        String initModel = modelList.contains(selectedModel) ? selectedModel : modelList.getLast();
        modelBtn = CycleButton.<String>builder(Component::literal)
                .withValues(modelList)
                .withInitialValue(initModel)
                .create(x, y, fieldW, ROW_H,
                        Component.literal("Model"),
                        (btn, val) -> onModelChanged(val));
        this.addRenderableWidget(modelBtn);
        y += ROW_H + GAP;

        // ── Custom model (shown only when "Custom" selected) ──
        customModelBox = new EditBox(this.font, x, y, fieldW, ROW_H, Component.empty());
        customModelBox.setMaxLength(128);
        customModelBox.setHint(Component.literal("Custom model ID...").withStyle(Style.EMPTY.withColor(0x666666)));
        if (isCustomModel()) customModelBox.setValue(selectedModel);
        customModelBox.setVisible(isCustomModel());
        customModelBox.active = isCustomModel();
        this.addRenderableWidget(customModelBox);
        if (isCustomModel()) y += ROW_H + GAP;

        // ── API Key ───────────────────────────────────────
        apiKeyBox = new EditBox(this.font, x, y, fieldW, ROW_H, Component.empty());
        apiKeyBox.setMaxLength(512);   // long enough for any real key
        apiKeyBox.setValue(HowTheHeckConfig.API_KEY.get());
        apiKeyBox.setHint(Component.literal("Paste API key here...").withStyle(Style.EMPTY.withColor(0x666666)));
        this.addRenderableWidget(apiKeyBox);
        y += ROW_H + GAP;

        // ── Endpoint ──────────────────────────────────────
        endpointBox = new EditBox(this.font, x, y, fieldW, ROW_H, Component.empty());
        endpointBox.setMaxLength(256);
        endpointBox.setValue(HowTheHeckConfig.API_ENDPOINT.get());
        endpointBox.setHint(Component.literal("API endpoint URL...").withStyle(Style.EMPTY.withColor(0x666666)));
        this.addRenderableWidget(endpointBox);
        y += ROW_H + GAP * 3;

        // ── Buttons ───────────────────────────────────────
        int btnW = 80;
        int btnGap = 10;
        int totalBtnW = btnW * 2 + btnGap;
        int btnX = (this.width - totalBtnW) / 2;

        this.addRenderableWidget(Button.builder(
                Component.literal("Save"),
                btn -> save()
        ).bounds(btnX, y, btnW, ROW_H).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Back"),
                btn -> onClose()
        ).bounds(btnX + btnW + btnGap, y, btnW, ROW_H).build());
    }

    private void onProviderChanged(String provider) {
        selectedProvider = provider;
        // Auto-fill endpoint
        String defaultEndpoint = switch (provider) {
            case "anthropic" -> ANTHROPIC_ENDPOINT;
            case "gemini"    -> GEMINI_ENDPOINT;
            default          -> OPENAI_ENDPOINT;
        };
        endpointBox.setValue(defaultEndpoint);

        // Rebuild model button - Minecraft's CycleButton doesn't support runtime value changes,
        // so we just reinitialize the whole screen.
        reinit();
    }

    private void onModelChanged(String model) {
        selectedModel = model;
        if (customModelBox != null) {
            boolean custom = "Custom".equals(model);
            customModelBox.setVisible(custom);
            customModelBox.active = custom;
        }
    }

    private void reinit() {
        // Save current field values before rebuilding
        String savedKey      = apiKeyBox != null      ? apiKeyBox.getValue()      : HowTheHeckConfig.API_KEY.get();
        String savedEndpoint = endpointBox != null    ? endpointBox.getValue()    : HowTheHeckConfig.API_ENDPOINT.get();
        String savedCustom   = customModelBox != null ? customModelBox.getValue() : "";

        this.clearWidgets();
        this.init();

        // Restore
        if (apiKeyBox != null)      apiKeyBox.setValue(savedKey);
        if (endpointBox != null)    endpointBox.setValue(savedEndpoint);
        if (customModelBox != null && isCustomModel()) customModelBox.setValue(savedCustom);
    }

    private void save() {
        String provider = selectedProvider;
        String model = isCustomModel()
                ? customModelBox.getValue().trim()
                : selectedModel;
        String apiKey   = apiKeyBox.getValue().trim();
        String endpoint = endpointBox.getValue().trim();

        if (model.isEmpty()) model = selectedModel;
        if (endpoint.isEmpty()) {
            endpoint = switch (provider) {
                case "anthropic" -> ANTHROPIC_ENDPOINT;
                case "gemini"    -> GEMINI_ENDPOINT;
                default          -> OPENAI_ENDPOINT;
            };
        }

        HowTheHeckConfig.saveToConfig(provider, apiKey, endpoint, model,
                HowTheHeckConfig.MAX_TOKENS.get(),
                HowTheHeckConfig.FONT_SCALE.get());

        HowTheHeck.LOGGER.info("Settings saved: provider={} model={}", provider, model);
        onClose();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int panelW    = Math.min(380, this.width - 30);
        int panelLeft = (this.width - panelW) / 2;
        int panelTop  = 20;

        // Work out panel height dynamically
        int rows = isCustomModel() ? 6 : 5; // provider, model, [custom], key, endpoint, buttons
        int panelH = 30 + rows * (ROW_H + GAP) + GAP * 4 + ROW_H;

        g.fill(0, 0, this.width, this.height, 0x88000000);
        g.fill(panelLeft - 1, panelTop - 1, panelLeft + panelW + 1, panelTop + panelH + 1, PANEL_BORDER);
        g.fill(panelLeft, panelTop, panelLeft + panelW, panelTop + panelH, BG_COLOR);

        g.drawCenteredString(this.font, this.title, this.width / 2, panelTop + 8, HEADER_COLOR);

        // Row labels
        int x = panelLeft + GAP * 2;
        int y = panelTop + 28;

        drawLabel(g, "Provider", x, y - 10);
        y += ROW_H + GAP;
        drawLabel(g, "Model", x, y - 10);
        y += ROW_H + GAP;
        if (isCustomModel()) {
            drawLabel(g, "Custom model ID", x, y - 10);
            y += ROW_H + GAP;
        }
        drawLabel(g, "API Key", x, y - 10);
        y += ROW_H + GAP;
        drawLabel(g, "Endpoint URL", x, y - 10);

        super.render(g, mx, my, delta);
    }

    private void drawLabel(GuiGraphics g, String text, int x, int y) {
        g.drawString(this.font, text, x, y, LABEL_COLOR, false);
    }

    private boolean isCustomModel() {
        return "Custom".equals(selectedModel) || "Custom".equals(
                modelBtn != null ? modelBtn.getValue() : "");
    }

    private static List<String> modelListFor(String provider) {
        return switch (provider) {
            case "anthropic" -> ANTHROPIC_MODELS;
            case "gemini"    -> GEMINI_MODELS;
            default          -> OPENAI_MODELS;
        };
    }
}
