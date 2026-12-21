package dev.azariadev.mei.api;

import dev.azariadev.mei.api.info.IndexComparison;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.registry.MeiIngredientConverter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public interface MeiWritableRegistry extends MeiRegistry {
  /**
   * Registers an ingredient converter. This is a function that takes an
   * Ingredient and returns a MeiIngredient.
   * @param ingredientType T's class.
   * @param converter The function that converts to a MeiIngredient.
   * @param <T> The specific type of Ingredient this converter is
   *           for.
   */
  <T extends Ingredient> void addIngredientConverter (
    Class<T> ingredientType, MeiIngredientConverter<T> converter
  );

  /**
   * Adds a category. Each category is a different tab in MEI's info panel.
   */
  void addInfoCategory (InfoCategory category);

  /**
   * Adds a workstation associated to the category given. In MEI's info panel,
   * that workstation will be shown in a horizontal bar below.
   */
  void addWorkstation (InfoCategory category, ItemStack workstation);

  /**
   * Adds an info entry to MEI.
   */
  void addInfoEntry (InfoEntry entry);

  /**
   * Adds a comparison to MEI's indexation system. Registered comparisons are
   * cumulative, meaning they cannot override each other.
   */
  void addIndexComparison (IndexComparison comparison);

  /**
   * Computes additional info. This should be called after all available data
   * has been added to the registry.
   */
  void bake ();
}
