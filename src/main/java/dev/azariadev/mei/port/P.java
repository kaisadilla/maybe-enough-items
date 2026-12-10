package dev.azariadev.mei.port;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;

/**
 * A class containing common methods that are likely to change between game
 * versions.
 */
public class P {
  public static <
    C extends Container, T extends Recipe<C>
  > List<T> getAllRecipesFor (
    RecipeType<T> type
  ) {
    var lvl = Minecraft.getInstance().level;

    if (lvl == null) return List.of();

    return lvl.getRecipeManager().getAllRecipesFor(type);
  }

  public static ResourceLocation getId (String namespace, String path) {
    return ResourceLocation.fromNamespaceAndPath(namespace, path);
  }

  public static ResourceLocation getId (Recipe<?> recipe) {
    return recipe.getId();
  }
}
