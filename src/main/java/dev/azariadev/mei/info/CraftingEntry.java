package dev.azariadev.mei.info;

import dev.azariadev.mei.gui.components.CraftingEntryWidget;
import dev.azariadev.mei.types.Vec2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public record CraftingEntry (
  InfoCategory category,
  ResourceLocation id,
  CraftingRecipe recipe
) implements InfoEntry {
  private static final int WIDGET_WIDTH = 128;
  private static final int WIDGET_HEIGHT = 66;

  @Override
  public ResourceLocation id () {
    return id;
  }

  @Override
  public List<Ingredient> getInputs () {
    return recipe.getIngredients();
  }

  @Override
  public List<ItemStack> getOutputs () {
    var lvl = Minecraft.getInstance().level;
    if (lvl == null) return List.of();

    return List.of(recipe.getResultItem(lvl.registryAccess()));
  }

  @Override
  public int getDisplayWidth () {
    return WIDGET_WIDTH;
  }

  @Override
  public int getDisplayHeight () {
    return WIDGET_HEIGHT;
  }

  @Override
  public Renderable buildWidget (Vec2 topLeft) {
    return new CraftingEntryWidget(topLeft, recipe);
  }
}
