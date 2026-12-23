package dev.azariadev.mei.plugins.vanilla.info;

import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.gui.components.MeiSlot;
import dev.azariadev.mei.api.info.*;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.VanillaPlugin;
import dev.azariadev.mei.plugins.vanilla.gui.TagsEntryWidget;
import dev.azariadev.mei.util.Math2;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class TagsEntry implements InfoEntry {
  private static final int WIDGET_WIDTH = 156;

  private final ItemTagResource _tag;

  public TagsEntry (ItemTagResource tag) {
    _tag = tag;
  }

  @Override
  public ResourceLocation id () {
    return _tag.tag().location();
  }

  @Override
  public InfoCategory category () {
    return VanillaPlugin.TAGS;
  }

  public ItemTagResource tag () {
    return _tag;
  }

  @Override
  public List<MeiResource> getInputs () {
    return List.copyOf(_tag.getStacks());
  }

  @Override
  public List<ItemStack> getOutputs () {
    return _tag.getStacks().stream()
      .map(ItemStackResource::toVanillaStack)
      .toList();
  }

  @Override
  public int getDisplayWidth () {
    return WIDGET_WIDTH;
  }

  @Override
  public int getDisplayHeight () {
    // Paddings (12) + Tag names and icon + gap (3) + SlotSize per row.
    return TagsEntryWidget.NON_ROW_HEIGHT
      + (
        Math2.groups(
          TagsEntryWidget.COLUMNS,
          _tag.getStacks().size()
        ) * MeiSlot.DEFAULT_SLOT_SIZE
      );
  }

  @Override
  public EntryWidget buildWidget (Rect bounds) {
    return new TagsEntryWidget(bounds, this);
  }
}
