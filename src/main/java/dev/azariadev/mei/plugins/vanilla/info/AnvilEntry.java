package dev.azariadev.mei.plugins.vanilla.info;

import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.ItemStackResource;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.gui.AnvilEntryWidget;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class AnvilEntry implements InfoEntry {
  public enum Kind {
    REPAIRING,
    ENCHANTING,
  }

  private static final int WIDGET_WIDTH = 125;
  private static final int WIDGET_HEIGHT = 30;

  private final ResourceLocation _id;
  private final InfoCategory _category;
  private final Kind _kind;
  private final MeiResource _tool;
  /**
   * If this is empty, this is a repairing entry for mixing two stacks of the
   * same tool.
   */
  private final MeiResource _resource;

  public AnvilEntry (
    ResourceLocation id,
    InfoCategory category,
    Kind kind,
    MeiResource tool
  ) {
    _id = id;
    _category = category;
    _kind = kind;
    _tool = tool;
    _resource = MeiResource.EMPTY;
  }

  public AnvilEntry (
    ResourceLocation id,
    InfoCategory category,
    Kind kind,
    MeiResource tool,
    MeiResource resource
  ) {
    _id = id;
    _category = category;
    _kind = kind;
    _tool = tool;
    _resource = resource;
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

  public MeiResource tool () {
    return _tool;
  }

  public MeiResource resource () {
    return _resource;
  }

  @Override
  public List<MeiResource> getInputs () {
    return _resource.isEmpty() ? List.of(_tool) : List.of(_tool, _resource);
  }

  @Override
  public List<ItemStack> getOutputs () {
    return _tool.getStacks().stream()
      .map(ItemStackResource::toVanillaStack)
      .toList();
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
    return new AnvilEntryWidget(bounds, this);
  }
}