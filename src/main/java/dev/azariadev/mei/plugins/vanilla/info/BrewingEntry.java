package dev.azariadev.mei.plugins.vanilla.info;

import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.gui.BrewingEntryWidget;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class BrewingEntry implements InfoEntry {
  private static final int WIDGET_WIDTH = 128;
  private static final int WIDGET_HEIGHT = 64;

  private final ResourceLocation _id;
  private final InfoCategory _category;
  private final MeiResource _fuel;
  private final MeiResource _input;
  private final MeiResource _ingredient;
  private final MeiResource _output;

  public BrewingEntry (
    ResourceLocation id,
    InfoCategory category,
    MeiResource fuel,
    MeiResource input,
    MeiResource ingredient,
    MeiResource output
  ) {
    _id = id;
    _category = category;
    _fuel = fuel;
    _input = input;
    _ingredient = ingredient;
    _output = output;
  }

  @Override
  public ResourceLocation id () {
    return _id;
  }

  @Override
  public InfoCategory category () {
    return _category;
  }

  public MeiResource fuel () {
    return _fuel;
  }

  public MeiResource input () {
    return _input;
  }

  public MeiResource ingredient () {
    return _ingredient;
  }

  public MeiResource output () {
    return _output;
  }

  @Override
  public List<MeiResource> getInputs () {
    return List.of(_input, _ingredient);
  }

  @Override
  public List<ItemStack> getOutputs () {
    return _output.getStacks().stream().map(s -> s.toVanillaStack()).toList();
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
    return new BrewingEntryWidget(bounds, this);
  }
}
