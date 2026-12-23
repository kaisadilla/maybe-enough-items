package dev.azariadev.mei.plugins.vanilla;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.MeiWritableRegistry;
import dev.azariadev.mei.api.info.*;
import dev.azariadev.mei.api.plugins.MeiPlugin;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.plugins.vanilla.comparisons.EnchantedBookIndexComparison;
import dev.azariadev.mei.plugins.vanilla.comparisons.ItemIndexComparison;
import dev.azariadev.mei.plugins.vanilla.comparisons.PotionIndexComparison;
import dev.azariadev.mei.plugins.vanilla.info.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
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

  public static InfoCategory ANVIL = new InfoCategory(
    P.getId("mei", "anvil"),
    Component.translatable("mei.info.categories.mei.anvil"),
    new ItemStack(Items.ANVIL),
    0
  );

  public static InfoCategory GRINDING = new InfoCategory(
    P.getId("mei", "grinding"),
    Component.translatable("mei.info.categories.mei.grinding"),
    new ItemStack(Items.GRINDSTONE),
    0
  );

  public static InfoCategory TAGS = new InfoCategory(
    P.getId("mei", "tags"),
    Component.translatable("mei.info.categories.mei.tags"),
    new ItemStack(Items.NAME_TAG),
    0
  );

  // MISSING:
  // ANVIL_REPAIRING?
  // WORLD_INTERACTION
  // FUEL?
  // COMPOSTING
  // INFO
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
    registerEntries(registry, access);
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

    registry.addInfoCategory(ANVIL);
    registry.addInfoCategory(GRINDING);
    registry.addInfoCategory(TAGS);
  }

  private void registerEntries (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    registerCraftingEntries(registry, access);
    registerSmeltingEntries(registry, access);
    registerBlastingEntries(registry, access);
    registerSmokingEntries(registry, access);
    registerCampfireCookingEntries(registry, access);
    registerStonecuttingEntries(registry, access);
    registerSmithingEntries(registry, access);
    registerBrewingEntries(registry, access);
    registerGrindingAndAnvilEntries(registry, access);
    registerTagsEntries(registry, access);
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

    registry.addWorkstation(ANVIL, new ItemStack(Items.ANVIL));
    registry.addWorkstation(GRINDING, new ItemStack(Items.GRINDSTONE));
  }

  private void registerComparisons (MeiWritableRegistry registry) {
    registry.addIndexComparison(new ItemIndexComparison());
    registry.addIndexComparison(new PotionIndexComparison());
    registry.addIndexComparison(new EnchantedBookIndexComparison());
  }

  private void registerCraftingEntries (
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

  private void registerSmeltingEntries (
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

  private void registerBlastingEntries (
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

  private void registerSmokingEntries (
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

  private void registerCampfireCookingEntries (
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

  private void registerStonecuttingEntries (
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

  private void registerSmithingEntries (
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

  private void registerBrewingEntries (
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

  private void registerGrindingAndAnvilEntries (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    var enchantments = collectEnchantments();
    var universal = enchantments.getA();
    var targeted = enchantments.getB();

    for (var entry : ForgeRegistries.ITEMS.getEntries()) {
      var item = entry.getValue();
      var id = entry.getKey().location();

      if (item.canBeDepleted()) {
        registerItemOnItemRepairEntries(registry, id, item);
        registerAnvilResourceRepairEntry(registry, item, id);
      }

      var defaultStack = item.getDefaultInstance();
      int targetedEnchantmentsCount = 0;

      for (var ench : targeted) {
        if (!ench.canEnchant(defaultStack)) continue;

        targetedEnchantmentsCount += 1;

        registerEnchantingEntry(registry, ench, item, id);
      }

      // If this item doesn't can't receive a single targeted enchantment, we
      // assume this item isn't supposed to be enchanted.
      if (targetedEnchantmentsCount <= 0) continue;

      registerDisenchantItemEntry(registry, item, id);

      for (var ench : universal) {
        if (!ench.canEnchant(defaultStack)) continue;

        registerEnchantingEntry(registry, ench, item, id);
      }
    }

    for (var entry : ForgeRegistries.ENCHANTMENTS.getEntries()) {
      var ench = entry.getValue();
      var id = entry.getKey().location();

      registerDisenchantBookEntry(registry, ench, id);
    }

    // Register repairing Elytra with Phantom Membrane.
    registry.addInfoEntry(new AnvilEntry(
      P.getSyntheticId(
        "mei",
        "anvil/repairing/material/minecraft/elytra/minecraft/phantom_membrane"
      ),
      ANVIL,
      AnvilEntry.Kind.REPAIRING,
      new ItemStackResource(Items.ELYTRA),
      new ItemStackResource(Items.PHANTOM_MEMBRANE)
    ));

    // Register repairing Shield with #minecraft:planks if the tag isn't empty.
    var tagMgr = ForgeRegistries.ITEMS.tags();
    if (tagMgr == null) return;

    var planksTag = tagMgr.getTag(ItemTags.PLANKS);
    if (planksTag.isEmpty()) return;

    registry.addInfoEntry(new AnvilEntry(
      P.getSyntheticId(
        "mei",
        "anvil/repairing/material/minecraft/shield/minecraft/planks"
      ),
      ANVIL,
      AnvilEntry.Kind.REPAIRING,
      new ItemStackResource(Items.SHIELD),
      new ItemTagResource(ItemTags.PLANKS)
    ));
  }

  private void registerTagsEntries (
    MeiWritableRegistry registry, RegistryAccess access
  ) {
    var tagMgr = ForgeRegistries.ITEMS.tags();
    if (tagMgr == null) return;

    var tags = tagMgr.getTagNames()
      .filter(tagMgr::isKnownTagName)
      .sorted(Comparator.comparing(tag -> tag.location().getPath()))
      .toList();

    for (var tag : tags) {
      var res = new ItemTagResource(tag);
      if (res.getStacks().size() <= 1) continue;

      registry.addInfoEntry(new TagsEntry(res));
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
   * Returns two lists: the first contains universal enchantments and the second
   * contains enchantments that are restricted to specific items.
   */
  private static Tuple<
    List<Enchantment>, List<Enchantment>
    > collectEnchantments () {
    List<Enchantment> universal = new ArrayList<>();
    List<Enchantment> targeted = new ArrayList<>();

    for (var ench : ForgeRegistries.ENCHANTMENTS.getValues()) {
      if (ench.canEnchant(ItemStack.EMPTY)) {
        universal.add(ench);
      }
      else {
        targeted.add(ench);
      }
    }

    return new Tuple(universal, targeted);
  }

  /**
   * Registers an anvil and a grinding entry for mixing two stacks of the same
   * item to obtain a repaired one.
   */
  private static void registerItemOnItemRepairEntries (
    MeiWritableRegistry registry, ResourceLocation id, Item item
  ) {
    execSafely(
      () -> {
        var anvilSid = P.getSyntheticId(
          "mei", "anvil/repairing/tool/" + P.getSubId(id)
        );
        var grindingSid = P.getSyntheticId(
          "mei", "grinding/repairing/" + P.getSubId(id)
        );

        registry.addInfoEntry(new AnvilEntry(
          anvilSid,
          ANVIL,
          AnvilEntry.Kind.REPAIRING,
          new ItemStackResource(item)
        ));

        registry.addInfoEntry(new GrindingEntry(
          grindingSid,
          GRINDING,
          GrindingEntry.Kind.REPAIRING,
          item.getDefaultInstance().copy()
        ));
      },
      "Failed to register anvil or grinding entry for repairing '" + item +
        "' with another copy of it: {}"
    );
  }

  /**
   * If the item can be repaired with a material, registers an anvil entry for
   * that action.
   */
  private static void registerAnvilResourceRepairEntry (
    MeiWritableRegistry registry, Item item, ResourceLocation id
  ) {
    execSafely(
      () -> {
        Ingredient ingredient;
        if (item instanceof ArmorItem armor) {
          var mat = armor.getMaterial();
          if (mat == null) return;

          ingredient = mat.getRepairIngredient();
        }
        else if (item instanceof TieredItem tool) {
          ingredient = tool.getTier().getRepairIngredient();
        }
        else {
          return;
        }

        if (ingredient == null || ingredient.isEmpty()) return;

        var resource = registry.convert(ingredient);
        if (resource == null) return;

        var repairId = P.getIdOrThrow(resource.getStacks().get(0).item());

        var sid = P.getSyntheticId(
          "mei",
          "anvil/repairing/material/" + P.getSubId(id) + "/" +
            P.getSubId(repairId)
        );

        registry.addInfoEntry(new AnvilEntry(
          sid,
          ANVIL,
          AnvilEntry.Kind.REPAIRING,
          new ItemStackResource(item),
          resource
        ));
      },
      "Failed to register anvil entry for repairing '" + item +
        "' with a material: {}"
    );

  }

  /**
   * Registers an avil entry for enchanting this item given with the enchantment
   * given.
   */
  private static void registerEnchantingEntry (
    MeiWritableRegistry registry,
    Enchantment enchantment,
    Item item,
    ResourceLocation itemId
  ) {
    execSafely(
      () -> {
        int maxLvl = enchantment.getMaxLevel();

        var sid = P.getSyntheticId(
          "mei",
          "anvil/enchanting/" + P.getSubId(itemId) +
            "/" + P.getSubId(P.getIdOrThrow(enchantment))
        );

        registry.addInfoEntry(new AnvilEntry(
          sid,
          ANVIL,
          AnvilEntry.Kind.ENCHANTING,
          new ItemStackResource(item),
          new ItemStackResource(EnchantedBookItem.createForEnchantment(
            new EnchantmentInstance(enchantment, maxLvl)
          ))
        ));
      },
      "Failed to register anvil enchanting entry for '" +
        item + "' + '" + enchantment + "': {}"
    );
  }

  /**
   * Registers a disenchanting grinding entry for the item given.
   */
  private static void registerDisenchantItemEntry (
    MeiWritableRegistry registry, Item item, ResourceLocation id
  ) {
    execSafely(
      () -> {
        var disenchantingId = P.getSyntheticId(
          "mei",
          "grinding/disenchanting/tool/" + P.getSubId(id)
        );

        registry.addInfoEntry(new GrindingEntry(
          disenchantingId,
          GRINDING,
          GrindingEntry.Kind.DISENCHANTING,
          item.getDefaultInstance().copy()
        ));
      },
      "Failed to register grinding disenchanting entry for '" + id + "': {}"
    );
  }

  /**
   * Registers a disenchanting grinding entry for the book given.
   */
  private static void registerDisenchantBookEntry (
    MeiWritableRegistry registry, Enchantment enchantment, ResourceLocation id
  ) {
    execSafely(
      () -> {
        if (enchantment.isCurse()) return;

        int minLvl = enchantment.getMinLevel();
        int maxLvl = enchantment.getMaxLevel();

        for (int lvl = minLvl; lvl <= maxLvl; lvl++) {
          var sid = P.getSyntheticId(
            "mei",
            "grinding/disenchanting/book/" +
              P.getSubId(id) + "/" + lvl
          );

          registry.addInfoEntry(new GrindingEntry(
            sid,
            GRINDING,
            GrindingEntry.Kind.DISENCHANTING,
            EnchantedBookItem.createForEnchantment(
              new EnchantmentInstance(enchantment, lvl)
            )
          ));
        }
      },
      "Failed to register grinding disenchanting entry for '" + enchantment +
        "': {}"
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

  /**
   * Executes the function given inside a try-catch block, and logs the error
   * given if the function fails. The error given places the exception inside a
   * "{}" placeholder in the error message string.
   */
  private static void execSafely (Runnable fn, String errorMsg) {
    try {
      fn.run();
    }
    catch (RuntimeException | LinkageError ex) {
      LOGGER.error(errorMsg, ex);
    }
  }
}
