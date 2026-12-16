package dev.azariadev.mei.api.port;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;

/**
 * A class containing common methods that are likely to change between game
 * versions.
 */
public class P {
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

  /**
   * Changes the component given to have the mod name style (blue and italic)
   * and returns it.
   */
  public static MutableComponent withModNameStyle (MutableComponent component) {
    return component.withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC);
  }

  public static MutableComponent withInternalNameStyle (
    MutableComponent component
  ) {
    return component.withStyle(ChatFormatting.DARK_GRAY);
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

  public static MutableComponent componentFromId (
    ResourceLocation id, String type
  ) {
    return Component.translatable(id.toLanguageKey(type));
  }

  /**
   * Given a component, returns a copy of it that has its styling removed.
   */
  public static Component unstyled (Component styled) {
    var unstyled = Component.empty();
    
    styled.toFlatList().forEach(unstyled::append);
    
    return unstyled;
  }
}
