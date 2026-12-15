package dev.azariadev.mei.api.registry;

import dev.azariadev.mei.api.info.MeiResource;
import net.minecraft.world.item.crafting.Ingredient;

@FunctionalInterface
public interface MeiIngredientConverter<T extends Ingredient> {
  /**
   * Converts the ingredient given into a MeiIngredient.
   */
  MeiResource convert (T ingredient);
}
