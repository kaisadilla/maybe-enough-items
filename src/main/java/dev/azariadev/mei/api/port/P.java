package dev.azariadev.mei.api.port;

import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.jspecify.annotations.Nullable;

import java.util.*;

/**
 * A class containing common methods that are likely to change between game
 * versions.
 */
public final /*static*/ class P {
  private P () {}

  /**
   * The amount of nanoseconds in a Minecraft tick.
   */
  public static final long NANOS_PER_TICK = 50_000_000L;
  public static final long NANOS_PER_SECOND = 1_000_000_000L;

  private static final RandomSource RANDOM = RandomSource.create();

  // region Time
  public static double ticksToSeconds (int ticks) {
    return ticks / (double)SharedConstants.TICKS_PER_SECOND;
  }

  public static int secondsToTicks (int seconds) {
    return (int)(seconds * SharedConstants.TICKS_PER_SECOND);
  }
  // endregion Time

  // region Registries
  /**
   * Returns all items in the registry that aren't filtered out by config.
   */
  public static List<Item> getFilteredItems () {
    return ForgeRegistries.ITEMS.getValues().stream()
      .filter(it -> true)
      .toList();
  }
  // endregion Registries

  // region ResourceLocation
  public static ResourceLocation getId (String namespace, String path) {
    return ResourceLocation.fromNamespaceAndPath(namespace, path);
  }

  public static @Nullable ResourceLocation getId (Item item) {
    return ForgeRegistries.ITEMS.getKey(item);
  }

  public static ResourceLocation getIdOrThrow (@Nullable Item item) {
    Objects.requireNonNull(item);

    var id = P.getId(item);

    if (id == null) {
      throw new IllegalStateException("Unregistered item: " + item);
    }

    return id;
  }

  public static ResourceLocation getId (Recipe<?> recipe) {
    return recipe.getId();
  }

  public static @Nullable ResourceLocation getId (Potion potion) {
    return ForgeRegistries.POTIONS.getKey(potion);
  }

  public static ResourceLocation getIdOrThrow (@Nullable Potion potion) {
    Objects.requireNonNull(potion);

    var id = P.getId(potion);

    if (id == null) {
      throw new IllegalStateException("Unregistered potion: " + potion);
    }

    return id;
  }

  public static @Nullable ResourceLocation getId (Enchantment enchantment) {
    return ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
  }

  public static ResourceLocation getIdOrThrow (
    @Nullable Enchantment enchantment
  ) {
    Objects.requireNonNull(enchantment);

    var id = P.getId(enchantment);

    if (id == null) {
      throw new IllegalStateException(
        "Unregistered enchantment: " + enchantment
      );
    }

    return id;
  }

  /**
   * Builds a synthetic (pseudo) id (sid). This is an id that doesn't actually
   * exist in the game. Currently, this adopts EMI standard of
   * namespace:/location.
   * Use this method to create sids as it will automatically build sids with
   * whatever the current standard of this mod is.
   */
  public static ResourceLocation getSyntheticId (
    String namespace, String path
  ) {
    return P.getId(namespace, "/" + path);
  }

  /**
   * Transforms the id given into a path fragment. For example,
   * "minecraft:oak_log" is transformed into "minecraft/oak_log".
   */
  public static String getSubId (ResourceLocation id) {
    return id.getNamespace() + "/" + id.getPath();
  }
  // endregion ResourceLocation

  // region Tags
  /**
   * Given a tag, returns the list of items currently contained by that tag.
   */
  public static List<Item> getItemsFromItemTag (TagKey<Item> tag) {
    var registryTags = ForgeRegistries.ITEMS.tags();
    if (registryTags == null) return List.of();

    return registryTags
      .getTag(tag)
      .stream()
      .toList();
  }
  // endregion Tags

  public static <
    C extends Container, T extends Recipe<C>
  > List<T> getAllRecipesFor (
    RecipeType<T> type
  ) {
    var lvl = Minecraft.getInstance().level;

    if (lvl == null) return List.of();

    return lvl.getRecipeManager().getAllRecipesFor(type);
  }

  // region Tooltips
  public static TooltipFlag getCurrentTooltipFlag () {
    return Minecraft.getInstance().options.advancedItemTooltips
      ? TooltipFlag.ADVANCED
      : TooltipFlag.NORMAL;
  }

  /**
   * Returns true if "advanced item tooltips" is currently enabled.
   */
  public static boolean showAdvancedItemTooltips () {
    return Minecraft.getInstance().options.advancedItemTooltips;
  }

  public static List<Component> getStackTooltip (ItemStack stack) {
    return new ArrayList<>(stack.getTooltipLines(
      Minecraft.getInstance().player,
      P.getCurrentTooltipFlag()
    ));
  }
  // endregion Tooltips

  // region Components
  /**
   * Returns a component containing the localized name that belongs to the id
   * given.
   * @param type A prefix to append to the language key.
   */
  public static MutableComponent componentFromId (
    ResourceLocation id, String type
  ) {
    return Component.translatable(
      id.toLanguageKey(type).replace('/', '.')
    );
  }

  /**
   * Returns the display name for the item tag given.
   */
  public static MutableComponent getItemTagDisplayName (TagKey<Item> tagKey) {
    return Component.translatable(
      tagKey.location().toLanguageKey("tag.item").replace('/', '.')
    );
  }

  /**
   * Given a component, returns a copy of it that has its styling removed. This
   * also turns localized components into literal ones (containing the current
   * localization), so this shouldn't be used if the component will survive a
   * change in the client's localization.
   */
  public static Component unstyled (Component styled) {
    var unstyled = Component.empty();

    styled.toFlatList().forEach(unstyled::append);

    return unstyled;
  }
  // endregion Components

  // region Component formatting
  /**
   * Changes the component given to have the mod name style (blue and italic)
   * and returns it.
   */
  public static MutableComponent withModNameStyle (MutableComponent component) {
    return component.withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC);
  }

  /**
   * Changes the component given to have the style of internal ids (dark gray)
   * and returns it.
   */
  public static MutableComponent withInternalNameStyle (
    MutableComponent component
  ) {
    return component.withStyle(ChatFormatting.DARK_GRAY);
  }

  public static MutableComponent withTagStyle (MutableComponent component) {
    return component.withStyle(ChatFormatting.GOLD);
  }

  /**
   * Changes the component given to have the style of hotkey information (these
   * are things like "Ctrl to show more" or "Alt+Click to collapse").
   */
  public static MutableComponent withHotkeyInfoStyle (
    MutableComponent component
  ) {
    return component
      .withStyle(ChatFormatting.ITALIC)
      .withStyle(ChatFormatting.GRAY);
  }
  // endregion Component formatting

  // region Get mod name
  /**
   * Returns the display name, formatted, of the mod the item belongs to.
   */
  public static @Nullable Component getModName (ItemStack stack) {
    var modId = stack.getItem().getCreatorModId(stack);
    if (modId == null) return null;

    var modName = ModList.get()
      .getModContainerById(modId)
      .map(c -> c.getModInfo().getDisplayName())
      .orElse(modId);

    return P.withModNameStyle(Component.literal(modName));
  }

  /**
   * Returns the display name, formatted, of the mod the tag belongs to.
   */
  public static MutableComponent getModName (TagKey<?> tag) {
    var ns = tag.location().getNamespace();

    var modName = ModList.get()
      .getModContainerById(ns)
      .map(c -> c.getModInfo().getDisplayName())
      .orElse(ns);

    return P.withModNameStyle(Component.literal(modName));
  }
  // endregion Get mod name

  // region Animations
  /**
   * Calculates the current step in a multi-step task. For example, if cycling
   * through multiple items, this tells you the item you are currently at.
   * @param stepDuration The length, in seconds, of one step.
   * @param steps The amount of steps in the task.
   * @return The index of the step you are currently at.
   */
  public static int getStepProgressFromSeconds (double stepDuration, int steps) {
    double duration = stepDuration * P.NANOS_PER_SECOND;

    return (int)((Util.getNanos() / duration) % steps);
  }

  /**
   * Returns the point (from 0 to 1) of an animation we are currently at,
   * based on its duration in Minecraft ticks.
   */
  public static double getAnimationProgressFromTicks (int durationInTicks) {
    long duration = Math.max(1, durationInTicks) * P.NANOS_PER_TICK;

    return (Util.getNanos() % duration) / (double)duration;
  }

  /**
   * Returns the point (from 0 to 1) of an animation we are currently at,
   * based on its duration in seconds.
   */
  public static double getAnimationProgressFromSeconds (double seconds) {
    double duration = seconds * P.NANOS_PER_SECOND;

    return (Util.getNanos() % duration) / duration;
  }
  // endregion Animations

  // region Potions

  /**
   * Sets the potion type given to the stack given.
   */
  public static ItemStack setPotion (ItemStack stack, Potion potion) {
    return PotionUtils.setPotion(stack, potion);
  }
  // endregion Potions

  // region Item repairing
  /**
   * Given an item, returns a stack of that item with a random amount of damage.
   */
  public static ItemStack getRandomlyDamagedItem (Item tool) {
    var stack = tool.getDefaultInstance().copy();
    var maxDmg = stack.getMaxDamage();
    if (maxDmg <= 1) return stack;

    int dmg = RANDOM.nextInt(1, maxDmg);
    stack.setDamageValue(dmg);

    return stack;
  }

  /**
   * Given an item, returns a stack of that item with randomly selected valid
   * enchantments on it.
   */
  public static ItemStack getRandomlyEnchantedItem (
    Item tool, int maxEnchantments
  ) {
    var stack = tool.getDefaultInstance().copy();
    if (stack.isEmpty()) return stack;

    int amount = 1 + RANDOM.nextInt(maxEnchantments);
    var existing = new HashMap<>(EnchantmentHelper.getEnchantments(stack));

    for (int i = 0; i < amount; i++) {
      var candidates = ForgeRegistries.ENCHANTMENTS.getValues().stream()
        .filter(ench -> !existing.containsKey(ench))
        .filter(ench -> ench.canEnchant(stack))
        .filter(ench -> EnchantmentHelper.isEnchantmentCompatible(
          existing.keySet(), ench
        ))
        .toList();
      if (candidates.isEmpty()) break;

      var ench = candidates.get(RANDOM.nextInt(candidates.size()));
      int lvl = RANDOM.nextIntBetweenInclusive(
        ench.getMinLevel(), ench.getMaxLevel()
      );

      stack.enchant(ench, lvl);
      existing.put(ench, lvl);
    }

    return stack;
  }

  /**
   * Given two items, returns the result of combining them in an anvil. This
   * is NOT used to combine an item with a resource.
   */
  public static ItemStack repairInAnvil (ItemStack item, ItemStack resource) {
    if (
      item.isEmpty()
        || resource.isEmpty()
        || !item.isDamageableItem()
        || !item.getItem().isValidRepairItem(item, resource)
    ) {
      return ItemStack.EMPTY;
    }

    var result = item.copy();
    int maxRepair = result.getMaxDamage() / 4;
    if (maxRepair <= 0 || result.getDamageValue() <= 0) return ItemStack.EMPTY;

    // This is a bit awkward but technically we could receive a stack with
    // amount > 1.
    for (int i = 0; i < resource.getCount(); i++) {
      int repairAmount = Math.min(result.getDamageValue(), maxRepair);
      if (repairAmount <= 0) break;

      result.setDamageValue(result.getDamageValue() - repairAmount);
    }

    return result;
  }

  public static ItemStack combineItemsInAnvil (ItemStack t1, ItemStack t2) {
    return combineDamagedItems(t1, t2, 12);
  }

  /**
   * Given two items, returns the result of combining them in a grindstone.
   */
  public static ItemStack combineItemsInGrindstone (
    ItemStack t1, ItemStack t2
  ) {
    return combineDamagedItems(t1, t2, 5);
  }

  /**
   * Given an item and an enchantment book, produces a new stack that is the
   * result of enchanting the item with the enchanting book in an anvil.
   */
  public static ItemStack enchantWithBook (ItemStack target, ItemStack book) {
    if (target.isEmpty() || book.isEmpty() || !book.is(Items.ENCHANTED_BOOK)) {
      return ItemStack.EMPTY;
    }

    var result = target.copy();
    if (!result.isBookEnchantable(book)) return ItemStack.EMPTY;

    var bookEnchantments = EnchantmentHelper.getEnchantments(book);
    if (bookEnchantments.isEmpty()) return ItemStack.EMPTY;

    var enchantments = new LinkedHashMap<>(
      EnchantmentHelper.getEnchantments(target)
    );

    boolean applied = false;

    for (var entry : bookEnchantments.entrySet()) {
      var ench = entry.getKey();

      int currLvl = enchantments.getOrDefault(ench, 0);
      int bookLvl = entry.getValue();

      int newLvl = currLvl == bookLvl
        ? bookLvl + 1
        : Math.max(currLvl, bookLvl);

      boolean compatible = ench.canEnchant(target)
        || target.is(Items.ENCHANTED_BOOK);

      for (var existing : enchantments.keySet()) {
        if (existing != ench && !ench.isCompatibleWith(existing)) {
          compatible = false;
          break;
        }
      }

      if (!compatible) continue;

      newLvl = Math.min(newLvl, ench.getMaxLevel());

      enchantments.put(ench, newLvl);
      applied = true;
    }

    if (!applied) return ItemStack.EMPTY;

    EnchantmentHelper.setEnchantments(enchantments, result);

    return result;
  }

  private static ItemStack combineDamagedItems (
    ItemStack t1, ItemStack t2, int bonus
  ) {
    if (
      t1.isEmpty()
        || t2.isEmpty()
        || t1.getItem() != t2.getItem()
        || !t1.isDamageableItem()
    ) {
      return ItemStack.EMPTY;
    }

    var res = t1.copy();
    int maxDmg = t1.getMaxDamage();

    int dmg = Math.max(
      0,
      t1.getDamageValue() + t2.getDamageValue() - maxDmg -
        (maxDmg * bonus / 100)
    );

    res.setDamageValue(dmg);

    return res;
  }
  // endregion Item repairing
}
