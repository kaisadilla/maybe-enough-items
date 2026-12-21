package dev.azariadev.mei.api.port;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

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

  public static <
    C extends Container, T extends Recipe<C>
  > List<T> getAllRecipesFor (
    RecipeType<T> type
  ) {
    var lvl = Minecraft.getInstance().level;

    if (lvl == null) return List.of();

    return lvl.getRecipeManager().getAllRecipesFor(type);
  }

  public static ResourceLocation getId (String namespace, String path) {
    return ResourceLocation.fromNamespaceAndPath(namespace, path);
  }

  public static ResourceLocation getId (Recipe<?> recipe) {
    return recipe.getId();
  }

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
   * @param component
   * @return
   */
  public static MutableComponent withHotkeyInfoStyle (
    MutableComponent component
  ) {
    return component
      .withStyle(ChatFormatting.ITALIC)
      .withStyle(ChatFormatting.GRAY);
  }
  // endregion Component formatting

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
   * Given a component, returns a copy of it that has its styling removed.
   */
  public static Component unstyled (Component styled) {
    var unstyled = Component.empty();
    
    styled.toFlatList().forEach(unstyled::append);
    
    return unstyled;
  }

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

  public static List<Component> getStackTooltip (ItemStack stack) {
    return new ArrayList<>(stack.getTooltipLines(
      Minecraft.getInstance().player,
      P.getCurrentTooltipFlag()
    ));
  }

  // region Get mod name.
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
  // endregion Get mod name.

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
}
