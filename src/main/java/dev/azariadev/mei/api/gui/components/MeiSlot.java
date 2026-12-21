package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.tooltip.MeiTooltip;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.function.IntPredicate;
import java.util.function.Supplier;

public abstract class MeiSlot extends Widget {
  public static final int ITEM_SIZE = 16;
  public static final int DEFAULT_SLOT_SIZE = ITEM_SIZE + 2;

  private int _backgroundPadding = 1;
  private int _hoverBackgroundCol = 0x80ffffff;
  private boolean _disableClickSound = false;

  private Supplier<MeiTooltip> _tooltipSupplier =
    () -> getDefaultTooltip();

  private IntPredicate _onClick = btn -> false;

  private int _lastMouseBtn = -1;

  public MeiSlot (Rect bounds, Component message) {
    super(bounds, message);
  }

  public static MeiSlot empty (Rect bounds) {
    return new ItemMeiSlot(bounds, ItemStack.EMPTY);
  }

  public static MeiSlot empty (Vec2 topLeft) {
    return new ItemMeiSlot(topLeft, ItemStack.EMPTY);
  }

  /**
   * Sets the padding between the bounds of the slot and the background
   * rendered inside it. This controls, for example, the size of the background
   * square rendered when you hover over the slot without changing the slot's
   * actual size.
   */
  public void setBackgroundPadding (int val) {
    _backgroundPadding = val;
  }

  /**
   * Sets the color of the background when the slot is being hovered.
   */
  public void setHoverBackgroundColor (int val) {
    _hoverBackgroundCol = val;
  }

  /**
   * Sets a custom function to provide the tooltip shown when hovering over this
   * slot.
   */
  public void setTooltipSupplier (Supplier<MeiTooltip> supplier) {
    _tooltipSupplier = supplier;
  }

  /**
   * If true, clicking this slot won't play the default "click" sound.
   */
  public void disableClickSound (boolean val) {
    _disableClickSound = val;
  }

  /**
   * Sets a function that triggers when the slot is clicked. If this handler
   * returns true, the default click behavior for the slot is prevented.
   */
  public void setClickHandler (IntPredicate handler) {
    _onClick = handler;
  }

  /**
   * Returns the default tooltip for this slot.
   */
  public abstract MeiTooltip getDefaultTooltip();

  /**
   * Renders this slot's content. This is called during the process of rendering
   * the entire slot.
   */
  protected abstract void renderContent (GuiGraphics g, RenderContext ctx);

  /**
   * Returns true if this slot is empty.
   */
  public boolean isEmpty () {
    return false;
  }

  @Override
  protected void renderWidget (GuiGraphics g, RenderContext ctx) {
    renderContent(g, ctx);

    if (isHovered) {
      GuiDraw.fill(
        g, bounds().shrinkBy(_backgroundPadding), _hoverBackgroundCol, 400
      );
    }
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }

  @Override
  public MeiTooltip getTooltip (int mouseX, int mouseY) {
    if (!isHovered || isEmpty()) return MeiTooltip.EMPTY;

    return _tooltipSupplier.get();
  }

  @Override
  public boolean mouseClicked (double x, double y, int btn) {
    if (isEmpty()) return false;

    _lastMouseBtn = btn;
    return super.mouseClicked(x, y, btn);
  }

  @Override
  public final void onClick (double x, double y) {
    if (isEmpty()) return;

    // Run the click handler and, if it returns true, cancel default behavior.
    if (_onClick.test(_lastMouseBtn)) return;

    onClickCallback(_lastMouseBtn, x, y);
  }

  @Override
  public void playDownSound (SoundManager mgr) {
    if (_disableClickSound == false) super.playDownSound(mgr);
  }

  /**
   * A callback that triggers when this slot is clicked and default behavior
   * wasn't cancelled.
   */
  protected void onClickCallback (int button, double x, double y) {}

  @Override
  protected boolean isValidClickButton (int btn) {
    return btn == GLFW.GLFW_MOUSE_BUTTON_LEFT
      || btn == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
  }
}
