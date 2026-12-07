package dev.azariadev.mei.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.List;

public /*static*/ class RecipeUtil {
  private RecipeUtil () {}

  /**
   * Returns all the recipes that produce the item given.
   */
  public static List<Recipe> producing (ItemStack stack) {
    var level = Minecraft.getInstance().level;
    if (level == null) return List.of();

    var recipeMgr = level.getRecipeManager();
    var reg = level.registryAccess();

    List<Recipe> recipes = new ArrayList<>();

    for (var recipe : recipeMgr.getRecipes()) {
      var result = recipe.getResultItem(reg);
      if (!result.isEmpty() && result.getItem() == stack.getItem()) {
        recipes.add(recipe);
      }
    }

    return recipes;
  }

  /**
   * Returns all the recipes that use the item stack given as an ingredient.
   */
  public static List<Recipe> using (ItemStack stack) {
    var level = Minecraft.getInstance().level;
    if (level == null) return List.of();

    var recipeMgr = level.getRecipeManager();
    var reg = level.registryAccess();

    List<Recipe> recipes = new ArrayList<>();

    for (var recipe : recipeMgr.getRecipes()) {
      var result = recipe.getResultItem(reg);

      if (recipe.getIngredients().stream().anyMatch(
        ing -> ing.test(stack)
      )) {
        recipes.add(recipe);
      }
    }

    return recipes;
  }
}
