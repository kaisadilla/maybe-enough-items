package dev.azariadev.mei.plugins.vanilla.gui;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.*;
import dev.azariadev.mei.api.gui.textures.StretchNineSliceTexture;
import dev.azariadev.mei.api.gui.textures.Texture;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.plugins.vanilla.info.TagsEntry;
import dev.azariadev.mei.util.Math2;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class TagsEntryWidget extends Box implements EntryWidget {
  public static final int PADDING = 6;
  public static final int TITLE_HEIGHT = 22;
  public static final int TITLE_MARGIN_BOTTOM = 3;
  public static final int COLUMNS = 8;

  /**
   * The height taken by this component if there were no rows.
   */
  public static final int NON_ROW_HEIGHT = (PADDING * 2)
    + TITLE_HEIGHT + TITLE_MARGIN_BOTTOM;

  private static final ResourceLocation TEX =
    P.getId("mei", "textures/gui/info_tags.png");

  private static final Texture TEX_ICON_SLOT = new Texture(
    TEX, 9, 0, 22, 22, 128, 128
  );

  private static final int ICON_SLOT_SIZE = 22;

  private static final StretchNineSliceTexture TEX_BG =
    new StretchNineSliceTexture(
      TEX,
      0, 4, 5, 9,
      0, 4, 5, 9,
      128, 128
    );

  private static final Vec2 ICON_SLOT_BG = new Vec2(6, 6);
  private static final Vec2 ICON_SLOT_ITEM = ICON_SLOT_BG.translate(2, 2);
  private static final Vec2 TAG_NAME = new Vec2(31, 7);
  private static final Vec2 MOD_NAME = new Vec2(31, 17);

  private final TagsEntry _entry;
  private List<Renderable> _renderables = List.of();
  private List<GuiEventListener> _listeners = List.of();

  private int _visibleRows;
  private final int _pageCount;
  private int _activePageIdx;
  private final int _itemsPerPage;

  public TagsEntryWidget (Rect bounds, TagsEntry entry) {
    _entry = entry;

    int heightForRows = bounds.height() - NON_ROW_HEIGHT;
    _visibleRows = heightForRows / MeiSlot.DEFAULT_SLOT_SIZE;

    bounds = new Rect(
      bounds.left(),
      bounds.top(),
      bounds.right(),
      bounds.top() + NON_ROW_HEIGHT + (_visibleRows * MeiSlot.DEFAULT_SLOT_SIZE)
    );

    moveTo(bounds);

    int rows = Math2.groups(COLUMNS, entry.tag().getStacks().size());

    if (rows <= _visibleRows) {
      _pageCount = 1;
      _activePageIdx = 0;
      _itemsPerPage = entry.tag().getStacks().size();
    }
    else if (_visibleRows > 1) {
      _visibleRows -= 1;
      _pageCount = Math2.groups(_visibleRows, rows);
      _activePageIdx = 0;
      _itemsPerPage = (_visibleRows * COLUMNS);
    }
    else {
      // There isn't space to show anything, so we don't show anything.
      _visibleRows = 0;
      _pageCount = 0;
      _activePageIdx = 0;
      _itemsPerPage = 0;
      return;
    }

    rebuild();
  }

  private void rebuild () {
    if (_visibleRows == 0) return;

    List<Renderable> renderables = new ArrayList<>();
    List<GuiEventListener> listeners = new ArrayList<>();

    Renderable bg = (g, ctx) -> GuiDraw.drawTextureNineSliced(
      g, TEX_BG, bounds().fromZero()
    );

    Renderable tagIconBg = (g, ctx) -> GuiDraw.drawTexture(
      g, TEX_ICON_SLOT, ICON_SLOT_BG
    );
    var tagIconSlot = _entry.tag().buildMeiSlot(ICON_SLOT_ITEM);

    int textWidth = bounds().width() - PADDING - PADDING - ICON_SLOT_SIZE - 3;

    Renderable tagName = (g, ctx) -> GuiDraw.drawStringEllipsed(
      g,
      P.unstyled(
        Component.literal("#")
          .append(P.getItemTagDisplayName(_entry.tag().tag()))
      ),
      TAG_NAME.x(), TAG_NAME.y(),
      textWidth,
      0xff946204,
      false
    );

    Renderable modName = (g, ctx) -> GuiDraw.drawStringEllipsed(
      g,
      P.unstyled(P.getModName(_entry.tag().tag())),
      MOD_NAME.x(), MOD_NAME.y(),
      textWidth,
      0xff3d3aab,
      false
    );

    renderables.add(bg);
    renderables.add(tagIconBg);
    renderables.add(tagIconSlot);
    renderables.add(tagName);
    renderables.add(modName);
    listeners.add(tagIconSlot);

    // Build navigation.
    int rowY = ICON_SLOT_BG.y() + ICON_SLOT_SIZE + TITLE_MARGIN_BOTTOM;
    if (_pageCount > 1) {
      var prevBtnTopleft = new Vec2(PADDING + 4, rowY + 1);
      var nextBtnTopleft = new Vec2(
        bounds().width() - PADDING - 4 - 12, rowY + 1
      );

      var prevBtn = TextureButton.prevSmallestButton(
        prevBtnTopleft, this::prevPage
      );
      var nextBtn = TextureButton.nextSmallestButton(
        nextBtnTopleft, this::nextPage
      );

      var pageTxt = new CenteredString(
        Component.translatable(
          "mei.info.tab.page", _activePageIdx + 1, _pageCount
        ),
        0xffffffff
      );
      pageTxt.setCenterVertical(true);
      pageTxt.setOffsetY(1);
      pageTxt.setBackgroundColor(0xff999999);
      pageTxt.moveTo(new Rect(
        prevBtnTopleft.x() + 12 + 3, prevBtnTopleft.y(),
        nextBtnTopleft.x() - 3, prevBtnTopleft.y() + 12
      ));

      renderables.add(prevBtn);
      renderables.add(nextBtn);
      renderables.add(pageTxt);
      listeners.add(prevBtn);
      listeners.add(nextBtn);

      rowY += MeiSlot.DEFAULT_SLOT_SIZE;
    }

    var stacks = _entry.tag().getStacks();

    outer:
    for (int y = 0; y < _visibleRows; y++) {
      for (int x = 0; x < COLUMNS; x++) {
        int idx = (y * COLUMNS) + x + (_activePageIdx * _itemsPerPage);
        if (idx >= stacks.size()) break outer;

        var topLeft = new Vec2(
          PADDING + x * MeiSlot.DEFAULT_SLOT_SIZE,
          rowY + y * MeiSlot.DEFAULT_SLOT_SIZE
        );

        var slotBg = Renderables.slotBackground(topLeft);
        renderables.add(slotBg);

        var slot = stacks.get(idx).buildMeiSlot(topLeft);
        renderables.add(slot);
        listeners.add(slot);
      }
    }

    _renderables = List.copyOf(renderables);
    _listeners = List.copyOf(listeners);
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _renderables;
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _listeners;
  }

  private void prevPage (int btn) {
    if (_pageCount < 2) return;

    _activePageIdx = Math.floorMod(_activePageIdx - 1, _pageCount);

    rebuild();
  }

  private void nextPage (int btn) {
    if (_pageCount < 2) return;

    _activePageIdx = (_activePageIdx + 1) % _pageCount;

    rebuild();
  }
}
