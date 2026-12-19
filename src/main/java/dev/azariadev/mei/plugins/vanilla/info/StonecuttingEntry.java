package dev.azariadev.mei.plugins.vanilla.info;

import dev.azariadev.mei.api.MeiRegistry;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.gui.StonecuttingEntryWidget;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.StonecutterRecipe;

import java.util.List;

public class StonecuttingEntry implements InfoEntry {
  private static final int WIDGET_WIDTH = 94;
  private static final int WIDGET_HEIGHT = 38;

  private final InfoCategory _category;
  private final ResourceLocation _id;
  private final MeiResource _input;
  private final ItemStack _output;

  public StonecuttingEntry (
    MeiRegistry registry,
    RegistryAccess access,
    InfoCategory category,
    StonecutterRecipe recipe
  ) {
    _id = P.getId(recipe);
    _category = category;

    _input = InfoEntry.getSingleInput(registry, recipe);
    _output = recipe.getResultItem(access).copy();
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
    return new StonecuttingEntryWidget(bounds, this);
  }
}
