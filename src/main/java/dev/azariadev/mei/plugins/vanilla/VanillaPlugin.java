package dev.azariadev.mei.plugins.vanilla;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.MeiWritableRegistry;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.plugins.MeiPlugin;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.plugins.vanilla.info.CraftingEntry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import org.slf4j.Logger;

/**
 * A plugin that registers all of Vanilla's content to MEI. This works exactly
 * like any other plugin.
 */
public class VanillaPlugin implements MeiPlugin {
  private static final Logger LOGGER = LogUtils.getLogger();

  public static InfoCategory CRAFTING = new InfoCategory(
    P.getId("minecraft", "crafting"),
    Component.translatable("mei.info.tabs.minecraft.crafting"),
    new ItemStack(Items.CRAFTING_TABLE),
    0
  );

  public static InfoCategory SMELTING = new InfoCategory(
    P.getId("minecraft", "smelting"),
    Component.translatable("mei.info.tabs.minecraft.smelting"),
    new ItemStack(Items.FURNACE),
    0
  );

  public static InfoCategory BLASTING = new InfoCategory(
    P.getId("minecraft", "blasting"),
    Component.translatable("mei.info.tabs.minecraft.blasting"),
    new ItemStack(Items.BLAST_FURNACE),
    0
  );

  @Override
  public void registerConverters (MeiWritableRegistry registry, RegistryAccess access) {
    registry.addIngredientConverter(
      Ingredient.class, new IngredientConverter()
    );
  }

  @Override
  public void register (MeiWritableRegistry registry, RegistryAccess access) {
    registerCategories(registry);
    registerRecipes(registry, access);
    registerWorkstations(registry);
  }

  private void registerCategories (MeiWritableRegistry registry) {
    registry.addInfoCategory(CRAFTING);
    registry.addInfoCategory(SMELTING);
    registry.addInfoCategory(BLASTING);
  }

  private void registerRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    registerCraftingRecipes(registry, access);
    registerSmeltingRecipes(registry);
    registerBlastingRecipes(registry);
  }

  private void registerWorkstations (MeiWritableRegistry registry) {
    registry.addWorkstation(CRAFTING, new ItemStack(Items.CRAFTING_TABLE));
    registry.addWorkstation(SMELTING, new ItemStack(Items.FURNACE));
    registry.addWorkstation(BLASTING, new ItemStack(Items.BLAST_FURNACE));
  }

  private void registerCraftingRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    for (var recipe : P.getAllRecipesFor(RecipeType.CRAFTING)) {
      var id = P.getId(recipe);

      try {
        if (recipe.canCraftInDimensions(3, 3)) {
          if (recipe.getResultItem(access).is(Items.TORCH)) {
            System.out.println("Hello");
          }
          registry.addInfoEntry(new CraftingEntry(access, registry, recipe));
        }
        else {
          LOGGER.warn("Ignored recipe '{}'.", id);
        }
      }
      catch (Throwable err) {
        LOGGER.error("Failed to parse vanilla recipe '{}'.", id, err);
      }
    }
  }

  private void registerSmeltingRecipes (MeiWritableRegistry registry) {
    for (var recipe : P.getAllRecipesFor(RecipeType.SMELTING)) {
      var id = P.getId(recipe);

      try {
        //registry.addInfoEntry(new CraftingEntry(SMELTING, id, recipe));
      }
      catch (Throwable err) {
        LOGGER.error("Failed to parse vanilla recipe '{}'.", id, err);
      }
    }
  }

  private void registerBlastingRecipes (MeiWritableRegistry registry) {
    for (var recipe : P.getAllRecipesFor(RecipeType.BLASTING)) {
      var id = P.getId(recipe);

      try {
        //registry.addInfoEntry(new CraftingEntry(BLASTING, id, recipe));
      }
      catch (Throwable err) {
        LOGGER.error("Failed to parse vanilla recipe '{}'.", id, err);
      }
    }
  }
}
