package dev.azariadev.mei.info;

import dev.azariadev.mei.gui.components.EntryWidget;
import dev.azariadev.mei.types.Rect;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public interface InfoEntry {
  InfoCategory category();
  ResourceLocation id();

  /**
   * A list of ingredients that participate in this entry as input.
   */
  List<Ingredient> getInputs();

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
}
