package dev.azariadev.mei.vanilla;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.MeiRegistry;
import dev.azariadev.mei.info.CraftingEntry;
import dev.azariadev.mei.info.InfoCategory;
import dev.azariadev.mei.plugin.MeiPlugin;
import dev.azariadev.mei.port.P;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
  public void register (MeiRegistry registry) {
    registerCategories(registry);
    registerRecipes(registry);
    registerWorkstations(registry);
  }

  private void registerCategories (MeiRegistry registry) {
    registry.addInfoCategory(CRAFTING);
    registry.addInfoCategory(SMELTING);
    registry.addInfoCategory(BLASTING);
  }

  private void registerRecipes (MeiRegistry registry) {
    registerCraftingRecipes(registry);
    registerSmeltingRecipes(registry);
    registerBlastingRecipes(registry);
  }

  private void registerWorkstations (MeiRegistry registry) {
    registry.addWorkstation(CRAFTING, new ItemStack(Items.CRAFTING_TABLE));
    registry.addWorkstation(SMELTING, new ItemStack(Items.FURNACE));
    registry.addWorkstation(BLASTING, new ItemStack(Items.BLAST_FURNACE));
  }

  private void registerCraftingRecipes (MeiRegistry registry) {
    for (var recipe : P.getAllRecipesFor(RecipeType.CRAFTING)) {
      var id = P.getId(recipe);

      try {
        if (recipe.canCraftInDimensions(3, 3)) {
          registry.addInfoEntry(new CraftingEntry(CRAFTING, id, recipe));
        }
      }
      catch (Throwable err) {
        LOGGER.error("Failed to parse vanilla recipe '{}'.", id, err);
      }
    }
  }

  private void registerSmeltingRecipes (MeiRegistry registry) {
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

  private void registerBlastingRecipes (MeiRegistry registry) {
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
