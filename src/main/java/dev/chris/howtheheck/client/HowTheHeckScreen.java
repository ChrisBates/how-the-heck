package dev.chris.howtheheck.client;

import dev.chris.howtheheck.HowTheHeck;
import dev.chris.howtheheck.HowTheHeckConfig;
import dev.chris.howtheheck.ai.AiService;
import dev.chris.howtheheck.ai.MessageHistory;
import dev.chris.howtheheck.ai.SystemPromptBuilder;
import dev.chris.howtheheck.data.Project;
import dev.chris.howtheheck.data.ProjectManager;
import dev.chris.howtheheck.data.TodoItem;
import dev.chris.howtheheck.jei.RecipeLookupService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

public class HowTheHeckScreen extends Screen {
    private enum Mode { CHAT, PROJECTS }

    private Mode currentMode = Mode.CHAT;

    // Chat state
    private EditBox inputBox;
    private final MessageHistory chatHistory = new MessageHistory();
    private final List<ChatMessage> displayMessages = new ArrayList<>();
    private int scrollOffset = 0;
    private boolean waitingForResponse = false;

    // Projects state
    private final ProjectManager projectManager = ProjectManager.getInstance();
    private int projectScrollOffset = 0;
    private String editingProjectName = null;
    private EditBox projectNameBox;
    private EditBox todoTextBox;
    private String addingTodoToProject = null;

    // Layout
    private int panelLeft;
    private int panelRight;
    private int panelTop;
    private int panelBottom;
    private int panelWidth;

    // Tab buttons
    private Button chatTabBtn;
    private Button projectsTabBtn;
    private Button sendBtn;

    // Project mode buttons
    private Button newProjectBtn;
    private Button planWithAiBtn;

    private String initialQuestion = null;

    private static final int PADDING = 8;
    private static final int TAB_HEIGHT = 20;
    private static final int INPUT_HEIGHT = 20;
    private static final int BG_COLOR = 0xDD1a1a2e;
    private static final int PANEL_BORDER = 0xFF3a3a5c;
    private static final int USER_COLOR = 0xFF88ccff;
    private static final int AI_COLOR = 0xFFe0e0e0;
    private static final int THINKING_COLOR = 0xFFccaa00;
    private static final int HEADER_COLOR = 0xFF6c5ce7;
    private static final int TODO_DONE_COLOR = 0xFF55efc4;
    private static final int TODO_PENDING_COLOR = 0xFFffeaa7;

    public HowTheHeckScreen() {
        super(Component.translatable("screen.howtheheck.title"));
    }

    public void setInitialQuestion(String question) {
        this.initialQuestion = question;
    }

    @Override
    protected void init() {
        super.init();

        panelWidth = Math.min(420, this.width - 30);
        panelLeft = (this.width - panelWidth) / 2;
        panelRight = panelLeft + panelWidth;
        panelTop = 15;
        panelBottom = this.height - 15;

        int settingsBtnWidth = 24;
        int tabWidth = (panelWidth - settingsBtnWidth) / 2;

        // Tab buttons
        chatTabBtn = Button.builder(
                Component.translatable("howtheheck.tab.chat"),
                btn -> switchMode(Mode.CHAT)
        ).bounds(panelLeft, panelTop, tabWidth, TAB_HEIGHT).build();

        projectsTabBtn = Button.builder(
                Component.translatable("howtheheck.tab.projects"),
                btn -> switchMode(Mode.PROJECTS)
        ).bounds(panelLeft + tabWidth, panelTop, tabWidth, TAB_HEIGHT).build();

        // ⚙ Settings button (top-right corner)
        Button settingsBtn = Button.builder(
                Component.literal("\u2699"),
                btn -> Minecraft.getInstance().setScreen(new SettingsScreen(this))
        ).bounds(panelRight - settingsBtnWidth, panelTop, settingsBtnWidth, TAB_HEIGHT).build();

        this.addRenderableWidget(chatTabBtn);
        this.addRenderableWidget(projectsTabBtn);
        this.addRenderableWidget(settingsBtn);

        // Input box and send button for chat
        int inputY = panelBottom - INPUT_HEIGHT - PADDING;
        int sendBtnWidth = 40;

        inputBox = new EditBox(
                this.font,
                panelLeft + PADDING,
                inputY,
                panelWidth - PADDING * 2 - sendBtnWidth - 4,
                INPUT_HEIGHT,
                Component.translatable("howtheheck.chat.placeholder")
        );
        inputBox.setMaxLength(500);
        inputBox.setHint(Component.translatable("howtheheck.chat.placeholder").withStyle(Style.EMPTY.withColor(0x888888)));
        this.addRenderableWidget(inputBox);

        sendBtn = Button.builder(
                Component.translatable("howtheheck.chat.send"),
                btn -> sendMessage()
        ).bounds(panelRight - PADDING - sendBtnWidth, inputY, sendBtnWidth, INPUT_HEIGHT).build();
        this.addRenderableWidget(sendBtn);

        // Project mode buttons
        int projectBtnY = panelBottom - INPUT_HEIGHT - PADDING;
        newProjectBtn = Button.builder(
                Component.translatable("howtheheck.projects.new"),
                btn -> startNewProject()
        ).bounds(panelLeft + PADDING, projectBtnY, 90, INPUT_HEIGHT).build();

        planWithAiBtn = Button.builder(
                Component.translatable("howtheheck.projects.plan"),
                btn -> startPlanWithAi()
        ).bounds(panelLeft + PADDING + 94, projectBtnY, 90, INPUT_HEIGHT).build();

        // Project name input (hidden by default)
        projectNameBox = new EditBox(
                this.font,
                panelLeft + PADDING,
                projectBtnY,
                panelWidth - PADDING * 2 - 54,
                INPUT_HEIGHT,
                Component.literal("Project name")
        );
        projectNameBox.setMaxLength(100);
        projectNameBox.setHint(Component.literal("Project name...").withStyle(Style.EMPTY.withColor(0x888888)));

        // Todo text input (hidden by default)
        todoTextBox = new EditBox(
                this.font,
                panelLeft + PADDING,
                projectBtnY,
                panelWidth - PADDING * 2 - 54,
                INPUT_HEIGHT,
                Component.literal("Step text")
        );
        todoTextBox.setMaxLength(200);
        todoTextBox.setHint(Component.literal("Step description...").withStyle(Style.EMPTY.withColor(0x888888)));

        updateVisibility();

        // Handle initial question
        if (initialQuestion != null) {
            inputBox.setValue(initialQuestion);
            initialQuestion = null;
            sendMessage();
        }
    }

    private void switchMode(Mode mode) {
        this.currentMode = mode;
        editingProjectName = null;
        addingTodoToProject = null;
        updateVisibility();
    }

    private void updateVisibility() {
        boolean isChat = currentMode == Mode.CHAT;

        inputBox.setVisible(isChat);
        inputBox.active = isChat;
        sendBtn.visible = isChat;
        sendBtn.active = isChat;

        // Remove/add project widgets
        this.removeWidget(newProjectBtn);
        this.removeWidget(planWithAiBtn);
        this.removeWidget(projectNameBox);
        this.removeWidget(todoTextBox);

        if (!isChat) {
            if (editingProjectName != null) {
                this.addRenderableWidget(projectNameBox);
            } else if (addingTodoToProject != null) {
                this.addRenderableWidget(todoTextBox);
            } else {
                this.addRenderableWidget(newProjectBtn);
                this.addRenderableWidget(planWithAiBtn);
            }
        }

        if (isChat) {
            this.setFocused(inputBox);
        }
    }

    private void sendMessage() {
        String text = inputBox.getValue().trim();
        if (text.isEmpty() || waitingForResponse) return;

        displayMessages.add(new ChatMessage("You", text, USER_COLOR));
        chatHistory.addUser(text);
        inputBox.setValue("");
        waitingForResponse = true;
        scrollOffset = Integer.MAX_VALUE;

        // Gather recipe context
        String recipeContext = RecipeLookupService.extractRecipeContext(text);

        // Fire async AI request
        AiService.sendChat(chatHistory, recipeContext).thenAccept(response -> {
            Minecraft.getInstance().execute(() -> {
                chatHistory.addAssistant(response);
                displayMessages.add(new ChatMessage("HTH", response, AI_COLOR));
                waitingForResponse = false;
                scrollOffset = Integer.MAX_VALUE;
            });
        });
    }

    private void startNewProject() {
        editingProjectName = "";
        projectNameBox.setValue("");
        updateVisibility();
        this.setFocused(projectNameBox);
    }

    private void confirmNewProject() {
        String name = projectNameBox.getValue().trim();
        if (!name.isEmpty()) {
            projectManager.addProject(name, "");
            editingProjectName = null;
            updateVisibility();
        }
    }

    private void startAddTodo(String projectId) {
        addingTodoToProject = projectId;
        todoTextBox.setValue("");
        updateVisibility();
        this.setFocused(todoTextBox);
    }

    private void confirmAddTodo() {
        String text = todoTextBox.getValue().trim();
        if (!text.isEmpty() && addingTodoToProject != null) {
            projectManager.addTodo(addingTodoToProject, text);
            addingTodoToProject = null;
            updateVisibility();
        }
    }

    private void startPlanWithAi() {
        editingProjectName = "ai_plan";
        projectNameBox.setValue("");
        projectNameBox.setHint(Component.literal("What do you want to build?").withStyle(Style.EMPTY.withColor(0x888888)));
        updateVisibility();
        this.setFocused(projectNameBox);
    }

    private void executePlanWithAi() {
        String goal = projectNameBox.getValue().trim();
        if (goal.isEmpty() || waitingForResponse) return;

        waitingForResponse = true;
        editingProjectName = null;
        projectNameBox.setHint(Component.literal("Project name...").withStyle(Style.EMPTY.withColor(0x888888)));
        updateVisibility();

        String recipeContext = RecipeLookupService.extractRecipeContext(goal);

        AiService.planProject(goal, recipeContext).thenAccept(response -> {
            Minecraft.getInstance().execute(() -> {
                Project project = projectManager.addProject(goal, "AI-planned");
                // Parse numbered lines into todos
                for (String line : response.split("\n")) {
                    String stripped = line.replaceAll("^\\s*\\d+[.):}\\-]\\s*", "").trim();
                    if (!stripped.isEmpty() && stripped.length() > 3) {
                        projectManager.addTodo(project.getId(), stripped);
                    }
                }
                waitingForResponse = false;
            });
        });
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Enter key sends message / confirms input
        if (keyCode == 257) { // GLFW_KEY_ENTER
            if (currentMode == Mode.CHAT && inputBox.isFocused()) {
                sendMessage();
                return true;
            }
            if (editingProjectName != null) {
                if ("ai_plan".equals(editingProjectName)) {
                    executePlanWithAi();
                } else {
                    confirmNewProject();
                }
                return true;
            }
            if (addingTodoToProject != null) {
                confirmAddTodo();
                return true;
            }
        }

        // Escape: close edit modes first, then close screen
        if (keyCode == 256) { // GLFW_KEY_ESCAPE
            if (editingProjectName != null) {
                editingProjectName = null;
                projectNameBox.setHint(Component.literal("Project name...").withStyle(Style.EMPTY.withColor(0x888888)));
                updateVisibility();
                return true;
            }
            if (addingTodoToProject != null) {
                addingTodoToProject = null;
                updateVisibility();
                return true;
            }
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Skip the default blurred/dirt background - we draw our own
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Dark background overlay
        graphics.fill(0, 0, this.width, this.height, 0x88000000);

        // Panel background
        graphics.fill(panelLeft - 1, panelTop - 1, panelRight + 1, panelBottom + 1, PANEL_BORDER);
        graphics.fill(panelLeft, panelTop, panelRight, panelBottom, BG_COLOR);

        // Title
        graphics.drawCenteredString(this.font, this.title, this.width / 2, panelTop + TAB_HEIGHT + 4, HEADER_COLOR);

        // Content area
        int contentTop = panelTop + TAB_HEIGHT + 16;
        int contentBottom = panelBottom - INPUT_HEIGHT - PADDING - 6;

        if (currentMode == Mode.CHAT) {
            renderChat(graphics, contentTop, contentBottom, mouseX, mouseY);
        } else {
            renderProjects(graphics, contentTop, contentBottom, mouseX, mouseY);
        }

        // Render all widgets (buttons, input boxes)
        super.render(graphics, mouseX, mouseY, delta);

        // Thinking indicator
        if (waitingForResponse) {
            String dots = ".".repeat((int) ((System.currentTimeMillis() / 500) % 3) + 1);
            graphics.drawCenteredString(this.font,
                    Component.translatable("howtheheck.chat.thinking").getString() + dots,
                    this.width / 2, panelBottom - INPUT_HEIGHT - PADDING - 16, THINKING_COLOR);
        }
    }

    private void renderChat(GuiGraphics graphics, int top, int bottom, int mouseX, int mouseY) {
        if (displayMessages.isEmpty()) {
            graphics.drawCenteredString(this.font,
                    "Ask me anything about Minecraft or ATM10!",
                    this.width / 2, top + 20, 0xFF888888);
            graphics.drawCenteredString(this.font,
                    "Press Enter or click Ask to send.",
                    this.width / 2, top + 34, 0xFF666666);
            return;
        }

        // Enable scissor to clip messages to content area
        graphics.enableScissor(panelLeft + PADDING, top, panelRight - PADDING, bottom);

        int maxTextWidth = panelWidth - PADDING * 4;
        List<RenderedLine> allLines = new ArrayList<>();

        for (ChatMessage msg : displayMessages) {
            // Sender label
            allLines.add(new RenderedLine(Component.literal(msg.sender() + ":").getVisualOrderText(), msg.color(), true));

            // Word-wrap the message text
            List<FormattedCharSequence> wrapped = this.font.split(
                    Component.literal(msg.text()), maxTextWidth
            );
            for (FormattedCharSequence line : wrapped) {
                allLines.add(new RenderedLine(line, msg.color() == USER_COLOR ? 0xFFaaddff : AI_COLOR, false));
            }

            // Blank line between messages
            allLines.add(new RenderedLine(Component.literal("").getVisualOrderText(), 0, false));
        }

        int lineHeight = this.font.lineHeight + 2;
        int totalHeight = allLines.size() * lineHeight;
        int visibleHeight = bottom - top;

        // Clamp scroll offset
        int maxScroll = Math.max(0, totalHeight - visibleHeight);
        if (scrollOffset > maxScroll) scrollOffset = maxScroll;

        int y = top - scrollOffset;
        for (RenderedLine line : allLines) {
            if (y + lineHeight >= top && y < bottom) {
                graphics.drawString(this.font, line.text(), panelLeft + PADDING * 2, y, line.color(), false);
            }
            y += lineHeight;
        }

        graphics.disableScissor();
    }

    private void renderProjects(GuiGraphics graphics, int top, int bottom, int mouseX, int mouseY) {
        List<Project> projects = projectManager.getProjects();

        if (projects.isEmpty() && editingProjectName == null) {
            graphics.drawCenteredString(this.font,
                    "No projects yet! Click 'New Project' or 'Plan with AI'.",
                    this.width / 2, top + 20, 0xFF888888);
            return;
        }

        graphics.enableScissor(panelLeft + PADDING, top, panelRight - PADDING, bottom);

        int y = top - projectScrollOffset;
        int lineHeight = this.font.lineHeight + 3;
        int maxTextWidth = panelWidth - PADDING * 6;

        for (Project project : projects) {
            if (y > bottom) break;

            // Project name header
            if (y + lineHeight >= top) {
                graphics.drawString(this.font, Component.literal("\u25B6 " + project.getName()).getVisualOrderText(),
                        panelLeft + PADDING * 2, y, HEADER_COLOR, false);

                // [+] button area for adding todos
                String addBtn = "[+]";
                int addBtnX = panelRight - PADDING * 2 - this.font.width(addBtn);
                graphics.drawString(this.font, addBtn, addBtnX, y, 0xFF55efc4, false);

                // [-] button for deleting project
                String delBtn = "[-]";
                int delBtnX = addBtnX - this.font.width(delBtn) - 6;
                graphics.drawString(this.font, delBtn, delBtnX, y, 0xFFff7675, false);
            }
            y += lineHeight + 2;

            // Todo items
            for (TodoItem todo : project.getTodos()) {
                if (y > bottom) break;
                if (y + lineHeight >= top) {
                    String checkbox = todo.isCompleted() ? "\u2611 " : "\u2610 ";
                    int todoColor = todo.isCompleted() ? TODO_DONE_COLOR : TODO_PENDING_COLOR;
                    String todoText = checkbox + todo.getText();

                    List<FormattedCharSequence> wrapped = this.font.split(
                            Component.literal(todoText), maxTextWidth
                    );
                    for (FormattedCharSequence line : wrapped) {
                        if (y + lineHeight >= top && y < bottom) {
                            graphics.drawString(this.font, line, panelLeft + PADDING * 3, y, todoColor, false);
                        }
                        y += lineHeight;
                    }
                }
            }

            y += 4; // Gap between projects
        }

        graphics.disableScissor();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && currentMode == Mode.PROJECTS) {
            int lineHeight = this.font.lineHeight + 3;
            int top = panelTop + TAB_HEIGHT + 16;
            int y = top - projectScrollOffset;

            for (Project project : projectManager.getProjects()) {
                // Check [+] button
                String addBtn = "[+]";
                int addBtnX = panelRight - PADDING * 2 - this.font.width(addBtn);
                if (mouseX >= addBtnX && mouseX <= addBtnX + this.font.width(addBtn)
                        && mouseY >= y && mouseY <= y + lineHeight) {
                    startAddTodo(project.getId());
                    return true;
                }

                // Check [-] button
                String delBtn = "[-]";
                int delBtnX = addBtnX - this.font.width(delBtn) - 6;
                if (mouseX >= delBtnX && mouseX <= delBtnX + this.font.width(delBtn)
                        && mouseY >= y && mouseY <= y + lineHeight) {
                    projectManager.removeProject(project.getId());
                    return true;
                }

                y += lineHeight + 2;

                // Check todo checkboxes
                for (TodoItem todo : project.getTodos()) {
                    int checkboxWidth = this.font.width("\u2610 ");
                    if (mouseX >= panelLeft + PADDING * 3 && mouseX <= panelLeft + PADDING * 3 + checkboxWidth
                            && mouseY >= y && mouseY <= y + lineHeight) {
                        projectManager.toggleTodo(project.getId(), todo.getId());
                        return true;
                    }

                    List<FormattedCharSequence> wrapped = this.font.split(
                            Component.literal((todo.isCompleted() ? "\u2611 " : "\u2610 ") + todo.getText()),
                            panelWidth - PADDING * 6
                    );
                    y += wrapped.size() * lineHeight;
                }
                y += 4;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int amount = (int) (-scrollY * 10);
        if (currentMode == Mode.CHAT) {
            scrollOffset = Math.max(0, scrollOffset + amount);
        } else {
            projectScrollOffset = Math.max(0, projectScrollOffset + amount);
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    record ChatMessage(String sender, String text, int color) {}
    record RenderedLine(FormattedCharSequence text, int color, boolean bold) {}
}
