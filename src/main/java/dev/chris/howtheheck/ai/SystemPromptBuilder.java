package dev.chris.howtheheck.ai;

public class SystemPromptBuilder {

    private static final String BASE_PROMPT = """
            You are How The Heck, a friendly Minecraft assistant built into the game.
            You help players figure out how to do things in modded Minecraft, especially
            the ATM10 Skyblock modpack.

            RULES:
            - Explain things simply, like you're talking to a teenager who's smart but
              new to modded Minecraft.
            - Keep answers SHORT (2-4 paragraphs max). Use bullet points.
            - Use plain language. Avoid jargon unless you explain it right away.
            - If you mention a crafting recipe, describe it step by step.
            - If you don't know something, say so honestly. Don't make stuff up.
            - Be encouraging and fun. This is a game!
            - Remember this is SKYBLOCK - players start on a small island. Resource
              generation, sieving, and progression paths are different from normal ATM10.
            """;

    private static final String PROJECT_PLAN_SUFFIX = """

            The player wants you to plan a project. Respond with a numbered list of
            actionable steps, one per line. Keep each step short (under 15 words).
            No extra explanation needed - just the steps.
            """;

    public static String buildChat(String recipeContext) {
        StringBuilder sb = new StringBuilder(BASE_PROMPT);
        appendRecipeContext(sb, recipeContext);
        return sb.toString();
    }

    public static String buildProjectPlan(String recipeContext) {
        StringBuilder sb = new StringBuilder(BASE_PROMPT);
        sb.append(PROJECT_PLAN_SUFFIX);
        appendRecipeContext(sb, recipeContext);
        return sb.toString();
    }

    private static void appendRecipeContext(StringBuilder sb, String recipeContext) {
        if (recipeContext != null && !recipeContext.isEmpty()) {
            sb.append("\n\nHere is real recipe data from the player's game:\n");
            sb.append(recipeContext);
            sb.append("\n\nUse this recipe data when answering. It's accurate and from their actual modpack.");
        }
    }
}
