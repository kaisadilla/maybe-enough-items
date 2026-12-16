package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.Mei;
import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.LookupMode;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.mei.screen.screens.InfoScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ItemMeiSlot extends MeiSlot {
  public static final int ITEM_SIZE = 16;

  private final ItemStack _stack;
  private final @Nullable Component _modName;

  private int _x = 0; // The x offset of the item.
  private int _y = 0; // The w offset of the item.

  public ItemMeiSlot (Rect bounds, ItemStack stack) {
    super(bounds, stack.getDisplayName());

    _stack = stack;
    _modName = getModNameComponent(_stack);

    recalculateItemOffsets();
  }

  public ItemMeiSlot (Vec2 topLeft, ItemStack stack) {
    this(topLeft.asTopLeft(ITEM_SIZE + 2, ITEM_SIZE + 2), stack);
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    recalculateItemOffsets();
  }

  @Override
  public List<Component> getDefaultTooltip () {
    var tooltip = new ArrayList<>(_stack.getTooltipLines(
      Minecraft.getInstance().player,
      P.getCurrentTooltipFlag()
    ));

    if (Config.displayModsInTooltips() && _modName != null) {
      tooltip.add(_modName);
    }

    return tooltip;
  }

  @Override
  public boolean isEmpty () {
    return _stack.isEmpty();
  }

  @Override
  protected void onClickCallback (int button, double x, double y) {
    List<InfoEntry> entries = switch (button) {
      case GLFW.GLFW_MOUSE_BUTTON_LEFT ->
        Mei.registry().getEntries(_stack, LookupMode.PRODUCING);
      case GLFW.GLFW_MOUSE_BUTTON_RIGHT ->
        Mei.registry().getEntries(_stack, LookupMode.USING);
      default -> List.of();
    };

    if (entries.isEmpty()) return;

    var screen = Minecraft.getInstance().screen;

    if (screen instanceof InfoScreen infoScreen) {
      infoScreen.update(entries);
    }
    else {
      Minecraft.getInstance().setScreen(new InfoScreen(screen, entries));
    }
  }

  @Override
  protected void renderContent (GuiGraphics g, RenderContext ctx) {
    if (!_stack.isEmpty()) GuiDraw.renderItem(g, _stack, _x, _y);
  }

  private static @Nullable Component getModNameComponent (ItemStack stack) {
    var modId = stack.getItem().getCreatorModId(stack);
    if (modId == null) return null;

    var modName = ModList.get()
      .getModContainerById(modId).map(c -> c.getModInfo().getDisplayName())
      .orElse(modId);

    return P.withModNameStyle(Component.literal(modName));
  }

  private void recalculateItemOffsets () {
    _x = bounds().left() + (bounds().width() - ITEM_SIZE) / 2;
    _y = bounds().top() + (bounds().height() - ITEM_SIZE) / 2;
  }
}
