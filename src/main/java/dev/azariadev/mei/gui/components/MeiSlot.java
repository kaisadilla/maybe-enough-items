package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.gui.elements.Widget;
import dev.azariadev.mei.gui.elements.WithTooltip;
import dev.azariadev.mei.port.GuiDraw;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.types.Vec2;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.world.item.ItemStack;

public class MeiSlot extends Widget implements WithTooltip {
  public static final int ITEM_HOVER_COL = 0x80ffffff;

  public static final int ITEM_SIZE = 16;

  private final ItemStack _stack;
  private int _x;
  private int _y;

  public MeiSlot (Rect bounds, ItemStack stack) {
    super(bounds, stack.getDisplayName());

    _stack = stack;
    _x = bounds.left() + (bounds.width() - ITEM_SIZE) / 2;
    _y = bounds.top() + (bounds.height() - ITEM_SIZE) / 2;
  }

  public MeiSlot (Vec2 topLeft, ItemStack stack) {
    this(topLeft.asTopLeft(ITEM_SIZE, ITEM_SIZE), stack);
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
    if (_stack != ItemStack.EMPTY) GuiDraw.renderItem(g, _stack, _x, _y);

    if (isHovered) {
      GuiDraw.fill(g, bounds(), ITEM_HOVER_COL, 200);
    }
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }

  @Override
  public void renderTooltip (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    if (_stack == ItemStack.EMPTY) return;
    if (!isHovered) return;

    GuiDraw.renderTooltip(g, _stack, mouseX, mouseY);
  }

  @Override
  public void onClick (double x, double y) {
    System.out.println("Click!");
  }
}
