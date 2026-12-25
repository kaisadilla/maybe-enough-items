package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.gui.components.FilterTextbox;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.filter.Filter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class ItemPanel
  extends AbstractContainerEventHandler
  implements Renderable
{
  private Layout _layout = Layout.DEFAULT;

  /**
   * The amount of pages in this panel.
   */
  private int _pages = 0;
  /**
   * The index of the page that is currently active.
   */
  private int _activePageIdx = 0;

  private Rect _bounds = Rect.EMPTY;
  private List<GridEntry> _entries = List.of();

  private final PageNavbar _pageNavbar = new PageNavbar();
  private final ItemGrid _itemGrid;
  private final FilterTextbox _searchBox;

  public ItemPanel () {
    _itemGrid = new ItemGrid();

    _searchBox = new FilterTextbox(
      Rect.EMPTY,
      Minecraft.getInstance().font,
      Component.translatable("mei.gui.search")
    );

    _searchBox.setHint(
      Component.translatable("mei.item_atlas.search_hint")
        .withStyle(s -> s.withColor(0x808080))
    );
    _searchBox.setMaxLength(128);

    _pageNavbar.setPrevHandler(this::prevPage);
    _pageNavbar.setNextHandler(this::nextPage);
  }

  public Layout layout () {
    return _layout;
  }

  public void setExpandGroupHandler (@Nullable IntConsumer onExpandGroup) {
    _itemGrid.setExpandGroupHandler(onExpandGroup);
  }

  public void setCollapseGroupHandler (@Nullable IntConsumer onCollapseGroup) {
    _itemGrid.setCollapseGroupHandler(onCollapseGroup);
  }

  public void setFilterChangeHandler (
    @Nullable Consumer<Filter> onUpdateQuery
  ) {
    _searchBox.setFilterChangeHandler(onUpdateQuery);
  }

  /**
   * Returns the minimum amount of width this component requires to render
   * its content meaningfully.
   */
  public int getMinimumWidth () {
    return (_itemGrid.layout().slotSize() * 3) + _layout.paddingX();
  }

  /**
   * Returns the width this component needs to render its contents the way it's
   * supposed to.
   */
  public int getTargetWidth () {
    return (_itemGrid.layout().slotSize() * Config.atlasColumns())
      + _layout.paddingX();
  }

  /**
   * Given a maximum width, returns the width this component will actually use.
   * This method will return, at least, the minimum width this component needs.
   */
  public int getRequiredWidth (int availableWidth) {
    var min = getMinimumWidth();
    if (availableWidth < min) return min;

    var target = getTargetWidth();
    if (availableWidth > target) return target;

    int slotSize = _itemGrid.layout().slotSize();

    return (
      Math.floorDiv(availableWidth - _layout.paddingX(), slotSize) * slotSize
    ) + _layout.paddingX();
  }

  public void updateInfo (List<GridEntry> entries) {
    _entries = entries;
    _activePageIdx = 0;

    rebuildPanel();
  }

  public void moveTo (Rect box) {
    _bounds = box;
    var innerBox = box.shrinkBy(
      _layout.paddingLeft, _layout.paddingTop,
      _layout.paddingRight, _layout.paddingBottom
    );

    var navbarRect = new Rect(
      innerBox.left(),
      innerBox.top(),
      innerBox.right(),
      innerBox.top() + ItemAtlas.NAVBAR_BUTTON_SIZE
    );

    var searchboxRect = new Rect(
      innerBox.left(),
      innerBox.bottom() - 20,
      innerBox.right(),
      innerBox.bottom()
    );

    _searchBox.moveTo(searchboxRect);

    var itemGridRect = new Rect(
      innerBox.left(),
      navbarRect.bottom() + ItemAtlas.ITEM_PANEL_GAP,
      innerBox.right(),
      searchboxRect.top() - ItemAtlas.ITEM_PANEL_GAP
    );

    _pageNavbar.moveTo(navbarRect);
    _itemGrid.moveTo(itemGridRect);

    rebuildPanel();
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    _itemGrid.render(g, mouseX, mouseY, partialTick);
    _pageNavbar.render(g, mouseX, mouseY, partialTick);
    _searchBox.render(g, mouseX, mouseY, partialTick);
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return List.of(_pageNavbar, _searchBox, _itemGrid);
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return _bounds.contains((int)x, (int)y);
  }

  @Override
  public boolean mouseScrolled (double x, double y, double delta) {
    if (!isMouseOver(x, y)) return false;

    if (super.mouseScrolled(x, y, delta)) return true;

    if (delta > 0) prevPage();
    else if (delta < 0) nextPage();

    // Consume the event, stopping its propagation.
    return true;
  }

  public boolean isTextboxFocused () {
    return getFocused() == _searchBox && _searchBox.isFocused();
  }

  private void prevPage () {
    if (_pages < 2) return;

    _activePageIdx = Math.floorMod(_activePageIdx - 1, _pages);
    rebuildPanel();
  }

  private void nextPage () {
    if (_pages < 2) return;

    _activePageIdx = (_activePageIdx + 1) % _pages;
    rebuildPanel();
  }

  private void rebuildPanel () {
    int slotsPerPage = _itemGrid.getSlots();

    if (_entries.isEmpty() || slotsPerPage <= 0) {
      _pages = 1;
      _activePageIdx = 0;
      _itemGrid.updateInfo(List.of());
      return;
    }

    _pages = (_entries.size() + slotsPerPage - 1) / slotsPerPage;
    if (_activePageIdx >= _pages) _activePageIdx = Math.max(0, _pages - 1);

    int start = _activePageIdx * slotsPerPage;
    int end = Math.min(start + slotsPerPage, _entries.size());
    _itemGrid.updateInfo(List.copyOf(_entries.subList(start, end)));

    _pageNavbar.update(_pages, _activePageIdx);
  }

  public record Layout (
    int paddingLeft,
    int paddingTop,
    int paddingRight,
    int paddingBottom
  ) {
    private static final int PADDING = 2;

    public static final Layout DEFAULT = new Layout(
      PADDING,
      PADDING,
      PADDING,
      PADDING
    );

    public int paddingX () {
      return paddingLeft + paddingRight;
    }

    public int paddingY () {
      return paddingTop + paddingBottom;
    }
  }
}
