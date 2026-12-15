package dev.azariadev.mei.plugins.vanilla;

import dev.azariadev.mei.api.info.ItemStackResource;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.registry.MeiIngredientConverter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class IngredientConverter implements MeiIngredientConverter<Ingredient> {
  @Override
  public MeiResource convert (Ingredient ingredient) {
    var stacks = ingredient.getItems();

    return new ItemStackResource(
      stacks.length > 0 ? stacks[0] : ItemStack.EMPTY
    );
  }
}
