package dev.azariadev.mei.plugins.vanilla.info;

import dev.azariadev.mei.api.MeiRegistry;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.gui.CookingEntryWidget;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;

import java.util.List;

public class CookingEntry implements InfoEntry {
  private static final int WIDGET_WIDTH = 94;
  private static final int WIDGET_HEIGHT = 50;

  private final InfoCategory _category;
  private final ResourceLocation _id;
  private final MeiResource _input;
  private final ItemStack _output;
  private final int _cookingTime;
  private final float _experience;

  public CookingEntry (
    MeiRegistry registry,
    RegistryAccess access,
    InfoCategory category,
    AbstractCookingRecipe recipe
  ) {
    _id = P.getId(recipe);
    _category = category;

    _input = InfoEntry.getSingleInput(registry, recipe);
    _output = recipe.getResultItem(access).copy();
    _cookingTime = recipe.getCookingTime();
    _experience = recipe.getExperience();
  }

  @Override
  public InfoCategory category () {
    return _category;
  }

  @Override
  public ResourceLocation id () {
    return _id;
  }

  public MeiResource input () {
    return _input;
  }

  public ItemStack output () {
    return _output;
  }

  public int cookingTime () {
    return _cookingTime;
  }

  public float experience () {
    return _experience;
  }

  @Override
  public List<MeiResource> getInputs () {
    return List.of(_input);
  }

  @Override
  public List<ItemStack> getOutputs () {
    return List.of(_output);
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
  public EntryWidget buildWidget (Rect bounds) {
    return new CookingEntryWidget(bounds, this);
  }
}
