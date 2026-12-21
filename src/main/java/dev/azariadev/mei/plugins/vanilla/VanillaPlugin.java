package dev.azariadev.mei.plugins.vanilla;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.MeiWritableRegistry;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.ItemStackResource;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.plugins.MeiPlugin;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.plugins.vanilla.comparisons.ItemIndexComparison;
import dev.azariadev.mei.plugins.vanilla.comparisons.PotionIndexComparison;
import dev.azariadev.mei.plugins.vanilla.info.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.registries.ForgeRegistries;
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

  public static InfoCategory BREWING = new InfoCategory(
    P.getId("minecraft", "brewing"),
    Component.translatable("mei.info.categories.minecraft.brewing"),
    new ItemStack(Items.BREWING_STAND),
    0
  );

  // MISSING:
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
    registerComparisons(registry);
  }

  private void registerCategories (MeiWritableRegistry registry) {
    registry.addInfoCategory(CRAFTING);
    registry.addInfoCategory(SMELTING);
    registry.addInfoCategory(BLASTING);
    registry.addInfoCategory(SMOKING);
    registry.addInfoCategory(CAMPFIRE_COOKING);
    registry.addInfoCategory(STONECUTTING);
    registry.addInfoCategory(SMITHING);
    registry.addInfoCategory(BREWING);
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
    registerBrewingRecipes(registry, access);
  }

  private void registerWorkstations (MeiWritableRegistry registry) {
    registry.addWorkstation(CRAFTING, new ItemStack(Items.CRAFTING_TABLE));
    registry.addWorkstation(SMELTING, new ItemStack(Items.FURNACE));
    registry.addWorkstation(BLASTING, new ItemStack(Items.BLAST_FURNACE));
    registry.addWorkstation(SMOKING, new ItemStack(Items.SMOKER));
    registry.addWorkstation(CAMPFIRE_COOKING, new ItemStack(Items.CAMPFIRE));
    registry.addWorkstation(STONECUTTING, new ItemStack(Items.STONECUTTER));
    registry.addWorkstation(SMITHING, new ItemStack(Items.SMITHING_TABLE));
    registry.addWorkstation(BREWING, new ItemStack(Items.BREWING_STAND));
  }

  private void registerComparisons (MeiWritableRegistry registry) {
    registry.addIndexComparison(new ItemIndexComparison());
    registry.addIndexComparison(new PotionIndexComparison());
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

  private void registerBrewingRecipes (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    var fuel = new ItemStackResource(Items.BLAZE_POWDER);

    // Generate brewing entries that illustrate the result of applying one
    // ingredient to a potion.
    for (var container : PotionBrewing.ALLOWED_CONTAINERS) {
      for (var stack : container.getItems()) {
        var itemId = P.getId(stack.getItem());
        if (itemId == null) {
          LOGGER.error(
            "Skipped brewing stack '{}' as it's unregistered.", stack
          );
          continue;
        }

        var potionSubId = P.getSubId(itemId);

        for (PotionBrewing.Mix<Potion> mix : PotionBrewing.POTION_MIXES) {
          if (mix.ingredient.getItems().length <= 0) continue;

          var mixRes = registry.convert(mix.ingredient);
          if (mixRes == null) {
            LOGGER.error("Skipped brewing mix '{}' as it's unrecognized.", mix);
            continue;
          }

          try {
            var input = mix.from.get();
            var output = mix.to.get();

            var inputStack = P.setPotion(stack.copy(), input);
            var outputStack = P.setPotion(stack.copy(), output);

            var ingSubId = P.getSubId(P.getIdOrThrow(
              mix.ingredient.getItems()[0].getItem()
            ));
            var inputSubId = P.getSubId(P.getIdOrThrow(input));
            var outputSubId = P.getSubId(P.getIdOrThrow(output));

            var sid = P.getSyntheticId(
              "mei",
              "brewing/" + potionSubId +
                "/" + ingSubId +
                "/" + inputSubId +
                "/" + outputSubId
            );

            registry.addInfoEntry(new BrewingEntry(
              sid,
              BREWING,
              fuel,
              new ItemStackResource(inputStack),
              mixRes,
              new ItemStackResource(outputStack)
            ));
          }
          catch (Exception ex) {
            LOGGER.error(
              "Failed to register potion mix '{}' due to an error: {}",
              mix,
              ex
            );
          }
        }
      }
    }

    // Generate brewing entries that illustrate transforming one container
    // into another.
    for (var mix : PotionBrewing.CONTAINER_MIXES) {
      var mixRes = registry.convert(mix.ingredient);
      if (mixRes == null) {
        LOGGER.error( "Skipped brewing mix '{}' as it's unrecognized.", mix);
        continue;
      }

      try {
        if (mix.ingredient.getItems().length <= 0) continue;

        var input = mix.from.get();
        var output = mix.to.get();

        var inputStack = new ItemStack(input);
        var outputStack = new ItemStack(output);

        var ingSubId = P.getSubId(P.getIdOrThrow(
          mix.ingredient.getItems()[0].getItem()
        ));
        var inputSubId = P.getSubId(P.getIdOrThrow(input));
        var outputSubId = P.getSubId(P.getIdOrThrow(output));

        if (mix.from.get() instanceof PotionItem) {
          for (var registryEntry : ForgeRegistries.POTIONS.getEntries()) {
            var pot = registryEntry.getValue();

            if (pot == Potions.EMPTY || !PotionBrewing.isBrewablePotion(pot)) {
              continue;
            }

            registry.addInfoEntry(buildBrewingEntry(
              pot,
              fuel,
              mixRes,
              inputStack,
              outputStack,
              ingSubId,
              inputSubId,
              outputSubId
            ));
          }
        }
        else {
          registry.addInfoEntry(buildBrewingEntry(
            Potions.AWKWARD,
            fuel,
            mixRes,
            inputStack,
            outputStack,
            ingSubId,
            inputSubId,
            outputSubId
          ));
        }
      }
      catch (Exception ex) {
        LOGGER.error(
          "Failed to register potion mix '{}' due to an error: {}",
          mix,
          ex
        );
      }
    }

    // Generate brewing entries for Forge's brewing recipes.
    for (var recipe : BrewingRecipeRegistry.getRecipes()) {
      if (!(recipe instanceof BrewingRecipe brewingRecipe)) continue;

      for (var stack : brewingRecipe.getInput().getItems()) {
        try {
          var ing = brewingRecipe.getIngredient();

          var input = new ItemStackResource(stack);

          var meiIngredient = registry.convert(ing);
          if (meiIngredient == null) {
            throw new Exception("Failed to convert ingredient.");
          }

          var output = new ItemStackResource(
            brewingRecipe.getOutput(stack, ing.getItems()[0])
          );

          var sid = P.getSyntheticId(
            "mei",
            "brewing/forge/" +
              P.getSubId(P.getIdOrThrow(input.item())) +
              "/" + P.getSubId(P.getIdOrThrow(ing.getItems()[0].getItem())) +
              "/" + P.getSubId(P.getIdOrThrow(output.item()))
          );

          registry.addInfoEntry(new BrewingEntry(
            sid,
            BREWING,
            fuel,
            input,
            meiIngredient,
            output
          ));
        }
        catch (Exception ex) {
          LOGGER.error(
            "Failed to register forge brewing recipe '{}' due to an error: {}",
            recipe,
            ex
          );
        }
      }
    }
  }

  private static BrewingEntry buildBrewingEntry (
    Potion potion,
    MeiResource fuel,
    MeiResource ingredient,
    ItemStack input,
    ItemStack output,
    String ingredientSubId,
    String inputSubId,
    String outputSubId
  ) {
    var inputStack = P.setPotion(input.copy(), potion);
    var outputStack = P.setPotion(output.copy(), potion);

    var sid = P.getSyntheticId(
      "mei",
      "brewing/item/" + P.getSubId(P.getIdOrThrow(potion)) +
        "/" + ingredientSubId +
        "/" + inputSubId +
        "/" + outputSubId
    );

    return new BrewingEntry(
      sid,
      BREWING,
      fuel,
      new ItemStackResource(inputStack),
      ingredient,
      new ItemStackResource(outputStack)
    );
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
