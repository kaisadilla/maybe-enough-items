package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.*;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class InfoPanelWorkstationRow extends Box {
  private static final int PADDING_X = 2;

  public static final int FRAME_LEFT_X = 27;
  public static final int FRAME_CENTER_X = FRAME_LEFT_X + 4;
  public static final int FRAME_RIGHT_X = FRAME_LEFT_X + 5;
  public static final int FRAME_END_X = FRAME_LEFT_X + 9;
  public static final int FRAME_TOP_Y = 0;
  public static final int FRAME_CENTER_Y = 4;
  public static final int FRAME_BOTTOM_Y = 5;
  public static final int FRAME_END_Y = 9;
  public static final int FRAME_TEX_WIDTH = 256;
  public static final int FRAME_TEX_HEIGHT = 256;

  public static final int SLOT_X = 0;
  public static final int SLOT_Y = 0;
  public static final int SLOT_WIDTH = 18;
  public static final int SLOT_HEIGHT = 18;

  private static final ResourceLocation TEX_FRAME =
    P.getId("mei", "textures/gui/background.png");

  private static final ResourceLocation TEX_SLOT =
    P.getId("mei", "textures/gui/widgets.png");

  private final List<ItemStack> _workstations;
  private @Nullable TextureButton _prevBtn = null;
  private @Nullable TextureButton _nextBtn = null;

  /**
   * When we can't fit all workstations in the row, this indicates the index
   * of the first item shown.
   */
  private int _itemOffset = 0;
  /**
   * The amount of slots visible in the row. This value being zero is used as
   * a flag that this row isn't scrollable.
   */
  private int _slotCount = 0;
  /**
   * The left pixel position of the first slot in the row.
   */
  private int _slotStartX = 0;

  /**
   * When the row is scrollable, this holds renderables that don't change when
   * scrolling, so they can be reused.
   */
  private final List<Renderable> _staticRenderables = new ArrayList<>();

  private final List<Renderable> _renderables = new ArrayList<>();
  private final List<GuiEventListener> _listeners = new ArrayList<>();

  public InfoPanelWorkstationRow (List<ItemStack> workstations) {
    _workstations = workstations;
  }

  public boolean isEmpty () {
    return _workstations.isEmpty();
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    rebuild();
  }

  @Override
  public List<? extends Renderable> renderables () {
    //return List.of((g, ctx) -> GuiDraw.fill(g, bounds().fromZero(), 0x8000ca36));
    return _renderables;
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _listeners;
  }

  @Override
  protected boolean onMouseScrolled (double x, double y, double delta) {
    if (!isScrollable()) return false;

    if (delta > 0) prevOffset();
    else if (delta < 0) nextOffset();

    // Consume the event, stopping its propagation.
    return true;
  }

  private boolean isScrollable () {
    return _slotCount > 0;
  }

  private void rebuild () {
    _staticRenderables.clear();
    _renderables.clear();
    _listeners.clear();

    if (_workstations.isEmpty()) return;

    // The width of the area available to draw slots.
    int availableWidth = bounds().width() - (PADDING_X * 2);
    // The maximum amount of slots that can fit the available width.
    int maxSlots = availableWidth / MeiSlot.DEFAULT_SLOT_SIZE;

    // With fewer than 3 slots available, we simply don't have enough space to
    // draw one slot and navigation arrows. This is unlikely to ever happen in
    // any reasonable window dimensions, but just in case we simply skip drawing
    // it rather than producing a botched or unusable row.
    if (maxSlots <= 3) return;

    // When the amount of workstations is lower than the amount of slots, the
    // process is straightforward: we draw the row's frame and the slots inside
    // it starting from the left.
    if (_workstations.size() < maxSlots) {
      _slotCount = 0; // This flags the row as non-scrollable.

      int frameWidth = _workstations.size() * MeiSlot.DEFAULT_SLOT_SIZE + 5;

      _renderables.add((g, ctx) -> GuiDraw.drawTextureNineSliced(
        g,
        TEX_FRAME,
        new Rect(0, 0, frameWidth, bounds().height()),
        FRAME_LEFT_X, FRAME_CENTER_X, FRAME_RIGHT_X, FRAME_END_X,
        FRAME_TOP_Y, FRAME_CENTER_Y, FRAME_BOTTOM_Y, FRAME_END_Y,
        FRAME_TEX_WIDTH, FRAME_TEX_HEIGHT
      ));

      List<MeiSlot> slots = new ArrayList<>();

      for (int i = 0; i < _workstations.size(); i++) {
        int x = PADDING_X + (i * MeiSlot.DEFAULT_SLOT_SIZE);

        _renderables.add(buildSlotBgRendereable(x));

        slots.add(buildMeiSlot(_workstations.get(i), x));
      }

      _renderables.addAll(slots);
      _listeners.addAll(slots);
    }
    else {
      // IMPORTANT: Don't append to _renderables or _listeners here because
      // rebuildScrollableContent() clears them again. Instead use
      // _staticRenderables.

      // The minimum width we need for each arrow is the same as a slot size,
      // so we subtract 2 slot sizes to this row's width. We don't count any
      // padding here.
      int availableSlotWidth = bounds().width()
        - (MeiSlot.DEFAULT_SLOT_SIZE * 2);

      _slotCount = availableSlotWidth / MeiSlot.DEFAULT_SLOT_SIZE;
      int slotsWidth = _slotCount * MeiSlot.DEFAULT_SLOT_SIZE;
      _slotStartX = (bounds().width() - slotsWidth) / 2;
      int slotEndX = _slotStartX + slotsWidth;

      int prevX = (int)Math.floor((_slotStartX - 12) / 2d);
      int nextX = slotEndX
        + (int)Math.floor((bounds().width() - slotEndX - 12) / 2d);

      _staticRenderables.add((g, ctx) -> GuiDraw.drawTextureNineSliced(
        g,
        TEX_FRAME,
        bounds().fromZero(),
        FRAME_LEFT_X, FRAME_CENTER_X, FRAME_RIGHT_X, FRAME_END_X - 1,
        FRAME_TOP_Y, FRAME_CENTER_Y, FRAME_BOTTOM_Y, FRAME_END_Y - 1,
        FRAME_TEX_WIDTH, FRAME_TEX_HEIGHT
      ));

      for (int i = 0; i < _slotCount; i++) {
        int x = _slotStartX + (i * MeiSlot.DEFAULT_SLOT_SIZE);

        _staticRenderables.add(buildSlotBgRendereable(x));
      }

      _prevBtn = TextureButton.prevSmallestButton(
        new Vec2(prevX, 6), btn -> prevOffset()
      );
      _nextBtn = TextureButton.nextSmallestButton(
        new Vec2(nextX, 6), btn -> nextOffset()
      );

      rebuildScrollableContent();
    }
  }

  /**
   * Rebuilds the elements of this row that depend on
   */
  private void rebuildScrollableContent () {
    _renderables.clear();
    _listeners.clear();

    _renderables.addAll(_staticRenderables);

    if (_prevBtn != null) {
      _renderables.add(_prevBtn);
      _listeners.add(_prevBtn);
      _prevBtn.setDisabled(_itemOffset <= 0);
    }
    if (_nextBtn != null) {
      _renderables.add(_nextBtn);
      _listeners.add(_nextBtn);
      _nextBtn.setDisabled(_itemOffset >= _workstations.size() - _slotCount);
    }

    for (int i = 0; i < _slotCount; i++) {
      int x = _slotStartX + (i * MeiSlot.DEFAULT_SLOT_SIZE);

      var slot = buildMeiSlot(_workstations.get(_itemOffset + i), x);

      _renderables.add(slot);
      _listeners.add(slot);
    }
  }

  /**
   * Builds a Renderable that draws the background of an item slot in the row,
   * starting at the left position given.
   */
  private static Renderable buildSlotBgRendereable (int x) {
    return (g, ctx) -> GuiDraw.drawTexture(
      g,
      TEX_SLOT,
      x, 3, MeiSlot.DEFAULT_SLOT_SIZE, MeiSlot.DEFAULT_SLOT_SIZE,
      SLOT_X, SLOT_Y, SLOT_WIDTH, SLOT_HEIGHT,
      256, 256
    );
  }

  /**
   * Builds a MeiSlot with the stack given to be rendered in the row at the left
   * position given.
   */
  private static ItemMeiSlot buildMeiSlot (ItemStack stack, int x) {
    var slot = new ItemMeiSlot(new Vec2(x, 3), stack);
    slot.setTooltipSupplier(() -> {
      var tooltip = slot.getDefaultTooltip();

      tooltip.prepend(P.withHotkeyInfoStyle(
        Component.translatable("mei.info.tab.workstations.can_be_applied_at")
      ));

      return tooltip;
    });

    return slot;
  }

  private void prevOffset () {
    if (_itemOffset <= 0) return;

    _itemOffset -= 1;
    rebuildScrollableContent();
  }

  private void nextOffset () {
    if (_itemOffset >= _workstations.size() - _slotCount) return;

    _itemOffset += 1;
    rebuildScrollableContent();
  }
}
