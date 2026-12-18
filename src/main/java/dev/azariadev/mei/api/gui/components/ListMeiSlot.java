package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.tooltip.ItemGridTooltip;
import dev.azariadev.mei.api.gui.tooltip.MeiTooltip;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class ListMeiSlot extends MeiSlot {
  private static final int TEX_LIST_X = 8;
  private static final int TEX_LIST_Y = 248;
  private static final int TEX_LIST_WIDTH = 8;
  private static final int TEX_LIST_HEIGHT = 8;
  private static final int TEX_SIZE = 256;

  private static final ResourceLocation TEX_WIDGETS =
    P.getId("mei", "textures/gui/widgets.png");

  private static final long CYCLE_DURATION = 1000L;

  private final List<ItemStack> _stacks;
  private int _displayIdx = 0;
  private @Nullable Component _modName;

  private int _x = 0; // The x offset of the item.
  private int _y = 0; // The w offset of the item.

  public ListMeiSlot (Rect bounds, List<ItemStack> stacks) {
    super(bounds, Component.empty());
    _stacks = stacks;

    recalculateItemOffsets();
  }

  public ListMeiSlot (Vec2 topLeft, List<ItemStack> stacks) {
    this(topLeft.asTopLeft(ITEM_SIZE + 2, ITEM_SIZE + 2), stacks);
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    recalculateItemOffsets();
  }

  @Override
  public MeiTooltip getDefaultTooltip () {
    var tooltip = new MeiTooltip();

    tooltip.add(
      Component.translatable("mei.slot.list.tooltip.any_of")
        .withStyle(ChatFormatting.ITALIC)
    );

    tooltip.add(new ItemGridTooltip(_stacks));

    var stack = getCurrentStack();

    if (!stack.isEmpty()) {
      var itemTooltip = P.getStackTooltip(stack);

      tooltip.add(itemTooltip);

      if (Config.displayModsInTooltips() && _modName != null) {
        tooltip.add(_modName);
      }
    }

    return tooltip;
  }

  @Override
  protected void renderContent (GuiGraphics g, RenderContext ctx) {
    updateDisplayedIndex();

    var stack = getCurrentStack();

    if (stack.isEmpty()) return;

    GuiDraw.renderItem(g, stack, _x, _y);
    GuiDraw.withZ(g, 200, () -> GuiDraw.drawTexture(
      g,
      TEX_WIDGETS,
      _x + ITEM_SIZE - TEX_LIST_WIDTH, _y + ITEM_SIZE - TEX_LIST_HEIGHT,
      TEX_LIST_WIDTH, TEX_LIST_HEIGHT,
      TEX_LIST_X, TEX_LIST_Y,
      TEX_LIST_WIDTH, TEX_LIST_HEIGHT,
      TEX_SIZE, TEX_SIZE
    ));
  }

  private void updateDisplayedIndex () {
    if (_stacks.isEmpty()) {
      _displayIdx = -1;
      return;
    }

    long cycle = Util.getMillis() / CYCLE_DURATION;

    _displayIdx = (int)(cycle % _stacks.size());
    _modName = P.getModName(_stacks.get(_displayIdx));
  }

  private ItemStack getCurrentStack () {
    return _displayIdx < 0 ? ItemStack.EMPTY : _stacks.get(_displayIdx);
  }

  private void recalculateItemOffsets () {
    _x = bounds().left() + (bounds().width() - ITEM_SIZE) / 2;
    _y = bounds().top() + (bounds().height() - ITEM_SIZE) / 2;
  }
}
