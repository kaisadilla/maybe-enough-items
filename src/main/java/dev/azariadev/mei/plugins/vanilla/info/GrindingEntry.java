package dev.azariadev.mei.plugins.vanilla.info;

import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.ItemStackResource;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.gui.GrindingEntryWidget;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class GrindingEntry implements InfoEntry {
  public enum Kind {
    REPAIRING,
    DISENCHANTING,
  }

  private static final int WIDGET_WIDTH = 128;
  private static final int WIDGET_HEIGHT = 68;

  private final ResourceLocation _id;
  private final InfoCategory _category;
  private final Kind _kind;
  private final ItemStack _item;

  public GrindingEntry (
    ResourceLocation id, InfoCategory category, Kind kind, ItemStack item
  ) {
    _id = id;
    _category = category;
    _kind = kind;
    _item = item;
  }

  @Override
  public ResourceLocation id () {
    return _id;
  }

  @Override
  public InfoCategory category () {
    return _category;
  }

  public Kind kind () {
    return _kind;
  }

  public ItemStack item () {
    return _item;
  }

  @Override
  public List<MeiResource> getInputs () {
    return List.of(new ItemStackResource(_item));
  }

  @Override
  public List<ItemStack> getOutputs () {
    return List.of(_item);
  }

  @Override
  public int getDisplayWidth () {
    return WIDGET_WIDTH;
  }

  @Override
  public int getDisplayHeight () {
    return WIDGET_HEIGHT;
  }

  @SuppressWarnings("NullAway")
  @Override
  public EntryWidget buildWidget (Rect bounds) {
    return new GrindingEntryWidget(bounds, this);
  }
}
