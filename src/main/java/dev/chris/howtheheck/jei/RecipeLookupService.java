package dev.chris.howtheheck.jei;

import dev.chris.howtheheck.HowTheHeck;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RecipeLookupService {
    private static final Pattern ITEM_ID_PATTERN = Pattern.compile("([a-z_][a-z0-9_]*):([a-z0-9_/]+)");

    /**
     * Extract recipe context from a user question.
     * Looks for mod:item_name patterns and common item names,
     * then queries JEI for recipes.
     */
    public static String extractRecipeContext(String question) {
        if (HowTheHeckJeiPlugin.getRuntime().isEmpty()) return "";

        StringBuilder context = new StringBuilder();

        // Look for explicit mod:item patterns
        Matcher matcher = ITEM_ID_PATTERN.matcher(question.toLowerCase());
        while (matcher.find()) {
            String itemId = matcher.group();
            String result = lookupRecipesFor(itemId);
            if (result != null && !result.startsWith("Item not found") && !result.startsWith("No recipes") && !result.isEmpty()) {
                context.append(result).append("\n");
            }
        }

        // Also try to find items by display name keywords
        Pattern craftPattern = Pattern.compile(
                "(?:craft|make|get|recipe for|create|build|produce)\\s+(?:a |an |the )?(.+?)(?:\\?|$|\\.|,)",
                Pattern.CASE_INSENSITIVE);
        Matcher craftMatcher = craftPattern.matcher(question);
        if (craftMatcher.find()) {
            String itemName = craftMatcher.group(1).trim();
            String result = lookupByDisplayName(itemName);
            if (result != null && !result.isEmpty()) {
                context.append(result).append("\n");
            }
        }

        return context.toString().trim();
    }

    /**
     * Look up recipes that produce an item by registry name.
     */
    public static String lookupRecipesFor(String itemId) {
        return HowTheHeckJeiPlugin.getRuntime().map(runtime -> {
            try {
                ResourceLocation id = ResourceLocation.parse(itemId);
                Item item = BuiltInRegistries.ITEM.get(id);
                if (item == Items.AIR) return "Item not found: " + itemId;

                return lookupRecipesForStack(runtime, new ItemStack(item), itemId);
            } catch (Exception e) {
                HowTheHeck.LOGGER.error("Recipe lookup failed for: {}", itemId, e);
                return "Error looking up: " + itemId;
            }
        }).orElse("");
    }

    /**
     * Search for an item by display name and look up its recipes.
     */
    private static String lookupByDisplayName(String displayName) {
        return HowTheHeckJeiPlugin.getRuntime().map(runtime -> {
            String lower = displayName.toLowerCase().trim();

            for (var entry : BuiltInRegistries.ITEM.entrySet()) {
                Item item = entry.getValue();
                ItemStack stack = new ItemStack(item);
                String name = stack.getHoverName().getString().toLowerCase();
                if (name.equals(lower) || name.contains(lower)) {
                    String itemId = entry.getKey().location().toString();
                    return lookupRecipesForStack(runtime, stack, itemId);
                }
            }
            return (String) null;
        }).orElse(null);
    }

    private static String lookupRecipesForStack(IJeiRuntime runtime, ItemStack stack, String label) {
        try {
            IJeiHelpers helpers = runtime.getJeiHelpers();
            var focusFactory = helpers.getFocusFactory();
            IRecipeManager recipeManager = runtime.getRecipeManager();

            var typed = helpers.getIngredientManager()
                    .createTypedIngredient(stack)
                    .orElse(null);
            if (typed == null) return "No recipes found for: " + label;

            // Use var to avoid explicit IFocus type import issues across JEI versions
            var focus = focusFactory.createFocus(RecipeIngredientRole.OUTPUT, typed);
            var focusList = List.of(focus);

            StringBuilder sb = new StringBuilder();
            sb.append("Recipes that produce ").append(label).append(":\n");

            var categories = recipeManager.createRecipeCategoryLookup()
                    .limitFocus(focusList)
                    .get()
                    .toList();

            if (categories.isEmpty()) return "No recipes found for: " + label;

            int totalRecipes = 0;
            for (var category : categories) {
                if (totalRecipes >= 5) break;
                RecipeType<?> recipeType = category.getRecipeType();
                totalRecipes += appendRecipesForType(recipeManager, recipeType, focusList, category, sb, 5 - totalRecipes);
            }

            return totalRecipes > 0 ? sb.toString() : "No recipes found for: " + label;
        } catch (Exception e) {
            HowTheHeck.LOGGER.error("Recipe lookup failed for stack", e);
            return "Error looking up: " + label;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int appendRecipesForType(IRecipeManager manager, RecipeType recipeType,
                                            List focusList, IRecipeCategory category,
                                            StringBuilder sb, int maxCount) {
        try {
            var recipes = manager.createRecipeLookup(recipeType)
                    .limitFocus(focusList)
                    .get()
                    .limit(maxCount)
                    .toList();

            for (var recipe : recipes) {
                sb.append("\n[").append(category.getTitle().getString()).append("]\n");
                sb.append(serializeRecipe(recipe));
            }

            return recipes.size();
        } catch (Exception e) {
            HowTheHeck.LOGGER.warn("Could not read recipes for category: {}", category.getTitle().getString());
            return 0;
        }
    }

    private static String serializeRecipe(Object recipe) {
        if (recipe instanceof RecipeHolder<?> holder) {
            Recipe<?> r = holder.value();
            StringBuilder sb = new StringBuilder();

            sb.append("  Inputs: ");
            var ingredients = r.getIngredients();
            boolean first = true;
            for (var ing : ingredients) {
                if (ing.isEmpty()) continue;
                if (!first) sb.append(", ");
                first = false;

                ItemStack[] stacks = ing.getItems();
                if (stacks.length > 0) {
                    sb.append(stacks[0].getHoverName().getString());
                    if (stacks[0].getCount() > 1) {
                        sb.append(" x").append(stacks[0].getCount());
                    }
                    if (stacks.length > 1) {
                        sb.append(" (or ").append(stacks.length - 1).append(" others)");
                    }
                }
            }

            try {
                ItemStack result = r.getResultItem(null);
                if (result != null && !result.isEmpty()) {
                    sb.append("\n  Output: ").append(result.getHoverName().getString());
                    if (result.getCount() > 1) {
                        sb.append(" x").append(result.getCount());
                    }
                }
            } catch (Exception e) {
                sb.append("\n  Output: (couldn't read)");
            }

            sb.append("\n");
            return sb.toString();
        }

        return "  (modded recipe - details unavailable)\n";
    }
}
