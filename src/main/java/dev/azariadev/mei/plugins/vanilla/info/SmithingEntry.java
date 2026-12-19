package dev.azariadev.mei.plugins.vanilla.info;

import dev.azariadev.mei.api.MeiRegistry;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.ItemStackResource;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.gui.SmithingEntryWidget;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;

import java.util.List;

public class SmithingEntry implements InfoEntry {
  private static final int WIDGET_WIDTH = 128;
  private static final int WIDGET_HEIGHT = 38;

  private final InfoCategory _category;
  private final ResourceLocation _id;
  private final MeiResource _template;
  private final MeiResource _base;
  private final MeiResource _addition;
  private final MeiResource _output;

  public SmithingEntry (
    MeiRegistry registry,
    RegistryAccess access,
    InfoCategory category,
    SmithingTransformRecipe recipe
  ) {
    _id = P.getId(recipe);
    _category = category;

    var template = registry.convert(recipe.template);
    var base = registry.convert(recipe.base);
    var addition = registry.convert(recipe.addition);

    _template = template != null ? template : MeiResource.EMPTY;
    _base = base != null ? base : MeiResource.EMPTY;
    _addition = addition != null ? addition : MeiResource.EMPTY;

    _output = new ItemStackResource(recipe.getResultItem(access));
  }

  @Override
  public InfoCategory category () {
    return _category;
  }

  @Override
  public ResourceLocation id () {
    return _id;
  }

  public MeiResource template () {
    return _template;
  }

  public MeiResource base () {
    return _base;
  }

  public MeiResource addition () {
    return _addition;
  }

  public MeiResource output () {
    return _output;
  }

  @Override
  public List<MeiResource> getInputs () {
    return List.of(_template, _base, _addition);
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
    return new SmithingEntryWidget(bounds, this);
  }
}
