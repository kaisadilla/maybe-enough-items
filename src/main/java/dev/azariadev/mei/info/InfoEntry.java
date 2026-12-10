package dev.azariadev.mei.info;

import dev.azariadev.mei.types.Vec2;
import net.minecraft.client.gui.components.Renderable;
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
   * Returns a widget that renders this entry.
   */
  Renderable buildWidget (Vec2 topLeft);
}
