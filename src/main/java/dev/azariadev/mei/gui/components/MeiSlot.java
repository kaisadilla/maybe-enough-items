package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.Mei;
import dev.azariadev.mei.gui.elements.Widget;
import dev.azariadev.mei.gui.elements.WithTooltip;
import dev.azariadev.mei.info.InfoEntry;
import dev.azariadev.mei.port.GuiDraw;
import dev.azariadev.mei.port.P;
import dev.azariadev.mei.screen.InfoScreen;
import dev.azariadev.mei.types.LookupMode;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.types.Vec2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class MeiSlot extends Widget implements WithTooltip {
  public static final int ITEM_HOVER_COL = 0x80ffffff;

  public static final int ITEM_SIZE = 16;

  private final ItemStack _stack;
  private final @Nullable Component _modName;
  private int _x;
  private int _y;

  private int _lastMouseBtn = -1;

  public MeiSlot (Rect bounds, ItemStack stack) {
    super(bounds, stack.getDisplayName());

    _stack = stack;
    _x = bounds.left() + (bounds.width() - ITEM_SIZE) / 2;
    _y = bounds.top() + (bounds.height() - ITEM_SIZE) / 2;

    _modName = getModNameTooltip(_stack);
  }

  public MeiSlot (Vec2 topLeft, ItemStack stack) {
    this(topLeft.asTopLeft(ITEM_SIZE + 2, ITEM_SIZE + 2), stack);
  }

  public static MeiSlot empty (Rect bounds) {
    return new MeiSlot(bounds, ItemStack.EMPTY);
  }

  public static MeiSlot empty (Vec2 topLeft) {
    return new MeiSlot(topLeft, ItemStack.EMPTY);
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    _x = bounds.left() + (bounds.width() - ITEM_SIZE) / 2;
    _y = bounds.top() + (bounds.height() - ITEM_SIZE) / 2;
  }

  @Override
  protected void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    if (!_stack.isEmpty()) GuiDraw.renderItem(g, _stack, _x, _y);

    if (isHovered) {
      GuiDraw.fill(g, bounds().shrinkBy(1), ITEM_HOVER_COL, 200);
    }
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }

  @Override
  public List<Component> getTooltip (int mouseX, int mouseY) {
    if (!isHovered || _stack.isEmpty()) return List.of();

    return getItemTooltip();
  }

  @Override
  public boolean mouseClicked (double x, double y, int btn) {
    if (_stack.isEmpty()) return false;

    _lastMouseBtn = btn;
    return super.mouseClicked(x, y, btn);
  }

  @Override
  public void onClick (double x, double y) {
    if (_stack.isEmpty()) return;

    List<InfoEntry> entries = switch (_lastMouseBtn) {
      case GLFW.GLFW_MOUSE_BUTTON_LEFT ->
        Mei.provider().getEntries(_stack, LookupMode.PRODUCING);
      case GLFW.GLFW_MOUSE_BUTTON_RIGHT ->
        Mei.provider().getEntries(_stack, LookupMode.USING);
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
  protected boolean isValidClickButton (int btn) {
    return btn == GLFW.GLFW_MOUSE_BUTTON_LEFT
      || btn == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
  }

  private List<Component> getItemTooltip () {
    var tooltip = new ArrayList<>(_stack.getTooltipLines(
      Minecraft.getInstance().player,
      P.getCurrentTooltipFlag()
    ));

    if (Config.displayModsInTooltips() && _modName != null) {
      tooltip.add(_modName);
    }

    return tooltip;
  }

  private static @Nullable Component getModNameTooltip (ItemStack stack) {
    var modId = stack.getItem().getCreatorModId(stack);
    if (modId == null) return null;

    var modName = ModList.get()
      .getModContainerById(modId).map(c -> c.getModInfo().getDisplayName())
      .orElse(modId);

    return P.withModNameStyle(Component.literal(modName));
  }
}
