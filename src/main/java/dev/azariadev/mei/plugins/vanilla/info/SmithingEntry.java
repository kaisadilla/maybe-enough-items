package dev.azariadev.mei.plugins.vanilla.info;

import dev.azariadev.mei.api.MeiRegistry;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.info.*;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.gui.SmithingEntryWidget;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.armortrim.TrimPatterns;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;

import java.util.ArrayList;
import java.util.List;

public class SmithingEntry implements InfoEntry {
  private static final int WIDGET_WIDTH = 128;
  private static final int WIDGET_HEIGHT = 38;

  private final ResourceLocation _id;
  private final InfoCategory _category;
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

  public SmithingEntry (
    ResourceLocation id,
    InfoCategory category,
    MeiResource template,
    MeiResource base,
    MeiResource addition,
    MeiResource output
  ) {
    _id = id;
    _category = category;
    _template = template;
    _base = base;
    _addition = addition;
    _output = output;
  }

  /**
   * Given a trim smithing recipe, generates a list of smithing entries with the
   * following logic: an entry is generated for each different template-addition
   * item combination the recipe can produce. In each of these entries, base
   * and output are set each to a list of resources, each entry in the list
   * representing one valid base and one valid output, aligned so that the n
   * resource in the bases is what produces the n resource in the outputs.
   */
  public static List<SmithingEntry> generateTrimSamples (
    RegistryAccess access,
    InfoCategory category,
    SmithingTrimRecipe recipe
  ) {
    List<SmithingEntry> entries = new ArrayList<>();

    var id = P.getId(recipe);

    for (var template : recipe.template.getItems()) {
      var pattern = TrimPatterns.getFromTemplate(access, template).orElse(null);

      if (pattern == null) continue;

      for (var addition : recipe.addition.getItems()) {
        var material = TrimMaterials.getFromIngredient(access, addition)
          .orElse(null);

        if (material == null) continue;

        List<MeiResource> bases = new ArrayList<>();
        List<MeiResource> outputs = new ArrayList<>();

        var trim = new ArmorTrim(material, pattern);

        for (var base : recipe.base.getItems()) {
          if (base.isEmpty()) continue;

          var existing = ArmorTrim.getTrim(access, base);

          if (
            existing.isPresent()
              && existing.get().hasPatternAndMaterial(pattern, material)
          ) {
            continue;
          }

          var output = base.copy();
          output.setCount(1);

          if (!ArmorTrim.setTrim(access, output, trim)) continue;

          bases.add(new ItemStackResource(base));
          outputs.add(new ItemStackResource(output));
        }

        if (bases.isEmpty()) continue;

        entries.add(new SmithingEntry(
          id,
          category,
          new ItemStackResource(template),
          new ListResource(bases),
          new ItemStackResource(addition),
          new ListResource(outputs)
        ));
      }
    }

    return List.copyOf(entries);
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
    return _output.getStacks().stream()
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
    return new SmithingEntryWidget(bounds, this);
  }
}
