package dev.azariadev.mei.api.info;

import dev.azariadev.mei.api.MeiRegistry;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;

public interface InfoEntry {
  InfoCategory category();
  ResourceLocation id();

  /**
   * A list of ingredients that participate in this entry as input.
   */
  List<MeiResource> getInputs();

  /**
   * A list of item stacks produced by this entry.
   */
  List<ItemStack> getOutputs();

  /**
   * Returns the width taken up by this entry's widget. MEI may allocate less
   * horizontal space to this entry's widget than requested by this method.
   */
  int getDisplayWidth();

  /**
   * Returns the height taken up by this entry's widget. MEI may allocate less
   * vertical space to this entry's widget than requested by this method.
   */
  int getDisplayHeight();

  /**
   * Builds and returns a widget that renders this entry.
   */
  EntryWidget buildWidget (Rect bounds);

  /**
   * Given a recipe that is expected to have one single input, extracts said
   * input. If the recipe has no inputs, throws. If the recipe's input produces
   * no MeiResource, returns the empty MeiResource.
   */
  static MeiResource getSingleInput (MeiRegistry registry, Recipe<?> recipe) {
    var ingredients = recipe.getIngredients();

    if (ingredients.isEmpty()) {
      throw new IllegalStateException("Cooking recipe has no ingredients.");
    }

    var input = registry.convert(ingredients.get(0));

    return input != null ? input : MeiResource.EMPTY;
  }
}
