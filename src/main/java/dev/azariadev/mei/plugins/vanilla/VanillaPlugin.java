package dev.azariadev.mei.plugins.vanilla;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.MeiWritableRegistry;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.plugins.MeiPlugin;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.plugins.vanilla.info.CookingEntry;
import dev.azariadev.mei.plugins.vanilla.info.CraftingEntry;
import dev.azariadev.mei.plugins.vanilla.info.SmithingEntry;
import dev.azariadev.mei.plugins.vanilla.info.StonecuttingEntry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * A plugin that registers all of Vanilla's content to MEI. This works exactly
 * like any other plugin.
 */
public class VanillaPlugin implements MeiPlugin {
  private static final Logger LOGGER = LogUtils.getLogger();

  public static InfoCategory CRAFTING = new InfoCategory(
    P.getId("minecraft", "crafting"),
    Component.translatable("mei.info.categories.minecraft.crafting"),
    new ItemStack(Items.CRAFTING_TABLE),
    0
  );

  public static InfoCategory SMELTING = new InfoCategory(
    P.getId("minecraft", "smelting"),
    Component.translatable("mei.info.categories.minecraft.smelting"),
    new ItemStack(Items.FURNACE),
    0
  );

  public static InfoCategory BLASTING = new InfoCategory(
    P.getId("minecraft", "blasting"),
    Component.translatable("mei.info.categories.minecraft.blasting"),
    new ItemStack(Items.BLAST_FURNACE),
    0
  );

  public static InfoCategory SMOKING = new InfoCategory(
    P.getId("minecraft", "smoking"),
    Component.translatable("mei.info.categories.minecraft.smoking"),
    new ItemStack(Items.SMOKER),
    0
  );

  public static InfoCategory CAMPFIRE_COOKING = new InfoCategory(
    P.getId("minecraft", "campfire_cooking"),
    Component.translatable("mei.info.categories.minecraft.campfire_cooking"),
    new ItemStack(Items.CAMPFIRE),
    0
  );

  public static InfoCategory STONECUTTING = new InfoCategory(
    P.getId("minecraft", "stonecutting"),
    Component.translatable("mei.info.categories.minecraft.stonecutting"),
    new ItemStack(Items.STONECUTTER),
    0
  );

  public static InfoCategory SMITHING = new InfoCategory(
    P.getId("minecraft", "smithing"),
    Component.translatable("mei.info.categories.minecraft.smithing"),
    new ItemStack(Items.SMITHING_TABLE),
    0
  );

  // MISSING:
  // BREWING
  // GRINDING?
  // ANVIL_REPAIRING?
  // WORLD_INTERACTION
  // FUEL?
  // COMPOSTING
  // INFO
  // TAG
  // STATUS EFFECTS
  // TRADES
  // PROFESSIONS?
  // MOB DROPS
  // CHEST LOOT
  // ORE GEN?
  // BREEDING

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
    registry.addInfoCategory(SMOKING);
    registry.addInfoCategory(CAMPFIRE_COOKING);
    registry.addInfoCategory(STONECUTTING);
    registry.addInfoCategory(SMITHING);
  }

  private void registerRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    registerCraftingRecipes(registry, access);
    registerSmeltingRecipes(registry, access);
    registerBlastingRecipes(registry, access);
    registerSmokingRecipes(registry, access);
    registerCampfireCookingRecipes(registry, access);
    registerStonecuttingRecipes(registry, access);
    registerSmithingRecipes(registry, access);
  }

  private void registerWorkstations (MeiWritableRegistry registry) {
    registry.addWorkstation(CRAFTING, new ItemStack(Items.CRAFTING_TABLE));
    registry.addWorkstation(CRAFTING, new ItemStack(Items.ACACIA_TRAPDOOR));
    registry.addWorkstation(CRAFTING, new ItemStack(Items.GRAY_BED));
    registry.addWorkstation(SMELTING, new ItemStack(Items.FURNACE));
    registry.addWorkstation(SMELTING, new ItemStack(Items.ACACIA_STAIRS));
    registry.addWorkstation(SMELTING, new ItemStack(Items.CLAY_BALL));
    registry.addWorkstation(SMELTING, new ItemStack(Items.FURNACE));
    registry.addWorkstation(SMELTING, new ItemStack(Items.ACACIA_STAIRS));
    registry.addWorkstation(SMELTING, new ItemStack(Items.CLAY_BALL));
    registry.addWorkstation(SMELTING, new ItemStack(Items.FURNACE));
    registry.addWorkstation(SMELTING, new ItemStack(Items.ACACIA_STAIRS));
    registry.addWorkstation(SMELTING, new ItemStack(Items.CLAY_BALL));
    registry.addWorkstation(SMELTING, new ItemStack(Items.FURNACE));
    registry.addWorkstation(SMELTING, new ItemStack(Items.ACACIA_STAIRS));
    registry.addWorkstation(SMELTING, new ItemStack(Items.CLAY_BALL));
    registry.addWorkstation(BLASTING, new ItemStack(Items.BLAST_FURNACE));
    registry.addWorkstation(SMOKING, new ItemStack(Items.SMOKER));
    registry.addWorkstation(CAMPFIRE_COOKING, new ItemStack(Items.CAMPFIRE));
    registry.addWorkstation(STONECUTTING, new ItemStack(Items.STONECUTTER));
    registry.addWorkstation(SMITHING, new ItemStack(Items.SMITHING_TABLE));
  }

  private void registerCraftingRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    for (var recipe : P.getAllRecipesFor(RecipeType.CRAFTING)) {
      var id = P.getId(recipe);

      if (recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe) {
        if (recipe.canCraftInDimensions(3, 3)) {
          registerEntry(
            registry, recipe, () -> new CraftingEntry(registry, access, recipe)
          );
        }
        else {
          LOGGER.warn("Ignored recipe '{}' as it doesn't fit a 3x3 grid", id);
        }
      }
      else if (!(recipe instanceof CustomRecipe)) {
        LOGGER.warn(
          "Registering unidentified crafting recipe as a generic crafting entry."
        );

        registerEntry(
          registry, recipe, () -> new CraftingEntry(registry, access, recipe)
        );
      }
    }
  }

  private void registerSmeltingRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    for (var recipe : P.getAllRecipesFor(RecipeType.SMELTING)) {
      registerEntry(
        registry,
        recipe,
        () -> new CookingEntry(registry, access, SMELTING, recipe)
      );
    }
  }

  private void registerBlastingRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    for (var recipe : P.getAllRecipesFor(RecipeType.BLASTING)) {
      registerEntry(
        registry,
        recipe,
        () -> new CookingEntry(registry, access, BLASTING, recipe)
      );
    }
  }

  private void registerSmokingRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    for (var recipe : P.getAllRecipesFor(RecipeType.SMOKING)) {
      registerEntry(
        registry,
        recipe,
        () -> new CookingEntry(registry, access, SMOKING, recipe)
      );
    }
  }

  private void registerCampfireCookingRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    for (var recipe : P.getAllRecipesFor(RecipeType.CAMPFIRE_COOKING)) {
      registerEntry(
        registry,
        recipe,
        () -> new CookingEntry(registry, access, CAMPFIRE_COOKING, recipe)
      );
    }
  }

  private void registerStonecuttingRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    for (var recipe : P.getAllRecipesFor(RecipeType.STONECUTTING)) {
      registerEntry(
        registry,
        recipe,
        () -> new StonecuttingEntry(registry, access, STONECUTTING, recipe)
      );
    }
  }

  private void registerSmithingRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    // We first collect all of them so we register transform recipes before
    // trim ones, as they are more interesting.
    List<SmithingTransformRecipe> transforms = new ArrayList<>();
    List<SmithingTrimRecipe> trims = new ArrayList<>();
    for (var recipe : P.getAllRecipesFor(RecipeType.SMITHING)) {
      if (recipe instanceof SmithingTransformRecipe transformRecipe) {
        transforms.add(transformRecipe);
      }
      else if (recipe instanceof SmithingTrimRecipe trimRecipe) {
        trims.add(trimRecipe);
      }
      else {
        LOGGER.warn(
          "Smithing recipe '{}' has unknown type: '{}'",
          P.getId(recipe),
          recipe.getClass().getName()
        );
      }
    }

    for (var recipe : transforms) {
      registerEntry(
        registry,
        recipe,
        () -> new SmithingEntry(registry, access, SMITHING, recipe)
      );
    }

    for (var recipe : trims) {
      var entries = SmithingEntry.generateTrimSamples(access, SMITHING, recipe);

      for (var entry : entries) {
        registry.addInfoEntry(entry);
      }
    }
  }

  /**
   * Helper function that adds the entry given to the registry, catching errors
   * that may be thrown when building the entry or adding it to the registry
   * and logging them.
   */
  private void registerEntry (
    MeiWritableRegistry registry, Recipe recipe, Supplier<InfoEntry> supplier
  ) {
    try {
      registry.addInfoEntry(supplier.get());
    }
    catch (Throwable err) {
      LOGGER.error(
        "Failed to parse vanilla recipe '{}'.", P.getId(recipe), err
      );
    }
  }
}
