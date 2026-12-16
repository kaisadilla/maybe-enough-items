package dev.azariadev.mei.api.registry;

import dev.azariadev.mei.api.info.MeiResource;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Ingredient converters take Ingredients of a specific class and turn them into
 * MeiResources.
 * @param <T> The class (that extends Ingredient) this converter targets.
 */
@FunctionalInterface
public interface MeiIngredientConverter<T extends Ingredient> {
  /**
   * Converts the ingredient given into a MeiIngredient.
   */
  MeiResource convert (T ingredient);
}
