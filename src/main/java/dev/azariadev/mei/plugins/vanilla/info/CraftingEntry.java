package dev.azariadev.mei.plugins.vanilla.info;

import dev.azariadev.mei.api.MeiRegistry;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.VanillaPlugin;
import dev.azariadev.mei.plugins.vanilla.gui.CraftingEntryWidget;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraftforge.common.crafting.IShapedRecipe;

import java.util.List;

public class CraftingEntry implements InfoEntry {
  private static final int WIDGET_WIDTH = 128;
  private static final int WIDGET_HEIGHT = 66;

  private final ResourceLocation _id;
  private final List<MeiResource> _inputs;
  private final ItemStack _output;

  private final boolean _shaped;
  private final int _width;
  private final int _height;

  /**
   * Builds a CraftingEntry from a vanilla CraftingRecipe. This method requests
   * a specific MeiRegistry rather than using the current one, which allows it
   * to use the very same registry the entry is being built for.
   * @param access The world's vanilla registry access.
   * @param registry The MeiProvider to use to build this entry.
   * @param recipe The recipe to build this entry from.
   * @throws IllegalStateException
   */
  public CraftingEntry (
    MeiRegistry registry, RegistryAccess access, CraftingRecipe recipe
  ) throws IllegalStateException {
    _id = P.getId(recipe);

    _output = recipe.getResultItem(access).copy();

    var ingredients = recipe.getIngredients();

    if (recipe instanceof IShapedRecipe<?> shaped) {
      _shaped = true;
      _width = shaped.getRecipeWidth();
      _height = shaped.getRecipeHeight();

      if (ingredients.size() != _width * _height) {
        throw new IllegalStateException("Invalid shaped recipe dimensions.");
      }

      _inputs = ingredients.stream()
        .map(ing -> {
          var res = registry.convert(ing);
          return res != null ? res : MeiResource.EMPTY;
        })
        .toList();
    }
    else {
      _shaped = false;
      _width = 0;
      _height = 0;

      _inputs = ingredients.stream()
        .filter(ing -> !ing.isEmpty())
        .map(ing -> {
          var res = registry.convert(ing);
          return res != null ? res : MeiResource.EMPTY;
        })
        .toList();
    }
  }

  @Override
  public InfoCategory category () {
    return VanillaPlugin.CRAFTING;
  }

  @Override
  public ResourceLocation id () {
    return _id;
  }

  /**
   * True if the recipe requires the specific shape formed by the order of
   * its inputs.
   * @return
   */
  public boolean shaped () {
    return _shaped;
  }

  /**
   * The width of the recipe in slots. Note that, for shapeless recipes, this
   * value is always 0.
   */
  public int width () {
    return _width;
  }

  /**
   * The height of the recipe in slots. Note that, for shapeless recipes, this
   * value is always 0.
   */
  public int height () {
    return _height;
  }

  @Override
  public List<MeiResource> getInputs () {
    return _inputs;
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
    return new CraftingEntryWidget(bounds, this);
  }
}
