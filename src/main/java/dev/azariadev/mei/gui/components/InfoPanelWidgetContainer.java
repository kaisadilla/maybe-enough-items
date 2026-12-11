package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.gui.elements.Box;
import dev.azariadev.mei.gui.elements.Button;
import dev.azariadev.mei.gui.elements.CenteredString;
import dev.azariadev.mei.info.InfoCategory;
import dev.azariadev.mei.info.InfoEntry;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * This component manages the info entry widgets for one tab in the info panel.
 * This component maintains its own pagination, calculates which widgets go
 * into which page and draws widgets for the active page.
 */
public class InfoPanelWidgetContainer extends Box {
  private static final int GAP = 4;
  private static final int ENTRY_OFFSET_Y = 26;

  private final List<InfoEntry> _entries;
  private final List<List<EntryDisplay>> _pages;

  private final List<EntryWidget> _widgets;
  private final Button _prevBtn;
  private final Button _nextBtn;
  private final CenteredString _pageText;

  private final List<Renderable> _renderables;
  private final List<GuiEventListener> _listeners;

  private int _activePageIdx = 0;

  public InfoPanelWidgetContainer (
    InfoCategory category, List<InfoEntry> entries
  ) {
    _entries = entries;
    _pages = new ArrayList<>();
    _widgets = new ArrayList<>();

    _renderables = new ArrayList<>();
    _listeners = new ArrayList<>();

    _prevBtn = new Button(
      Component.literal("<"),
      btn -> prevPage()
    );
    _prevBtn.active = false;

    _nextBtn = new Button(
      Component.literal(">"),
      btn -> nextPage()
    );
    _nextBtn.active = false;

    _pageText = new CenteredString(
      Component.translatable("mei.info.tab.page", 0, 0), 0xffffffff
    );
    _pageText.setCenterVertical(true);
    _pageText.setBackgroundColor(0xff999999);

    updateChildren();
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    rebuildPages();
  }

  /**
   * Rebuilds the widgets that are currently being displayed.
   */
  public void rebuildWidgets () {
    _widgets.clear();

    for (var display : _pages.get(_activePageIdx)) {
      _widgets.add(display.entry.buildWidget(display.bounds));
    }

    updateChildren();
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _renderables;
  }

  @Override
  public @NonNull List<? extends GuiEventListener> children () {
    return _listeners;
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return bounds().contains((int)x, (int)y);
  }

  @Override
  public boolean mouseScrolled (double x, double y, double delta) {
    System.out.println("a");
    if (!isMouseOver(x, y)) return false;
    System.out.println("b");

    if (super.mouseScrolled(x, y, delta)) return true;
    System.out.println("c");

    if (delta > 0) prevPage();
    else if (delta < 0) nextPage();

    // Consume the event, stopping its propagation.
    return true;
  }

  /**
   * Rebuilds the contents of _pages from _entries.
   */
  private void rebuildPages () {
    _pages.clear();
    _pages.add(new ArrayList<>());

    int offsetY = ENTRY_OFFSET_Y;
    for (int i = 0; i < _entries.size(); i++) {
      var entry = _entries.get(i);
      var width = Math.min(entry.getDisplayWidth(), bounds().width());
      var height = Math.min(entry.getDisplayHeight(), bounds().height());

      if (offsetY + height > bounds().height()) {
        offsetY = ENTRY_OFFSET_Y;
        _pages.add(new ArrayList<>());
      }

      int left = (bounds().width() - width) / 2;

      var bounds = new Rect(
        left,
        offsetY,
        left + width,
        offsetY + height
      );

      _pages.get(_pages.size() - 1).add(new EntryDisplay(entry, bounds));

      offsetY += height + GAP;
    }

    _activePageIdx = Mth.clamp(_activePageIdx, 0, _pages.size() - 1);

    rebuildNavbar();
  }

  private void rebuildNavbar () {
    var prevBtnBox = new Rect(
      1,
      1,
      20,
      20
    );

    var nextBtnBox = new Rect(
      bounds().width() - 1 - 20,
      1,
      bounds().width() - 1,
      20
    );

    _prevBtn.moveTo(prevBtnBox);
    _nextBtn.moveTo(nextBtnBox);

    _prevBtn.active = _pages.size() > 1;
    _nextBtn.active = _pages.size() > 1;

    _pageText.moveTo(new Rect(
      prevBtnBox.right() + 2,
      prevBtnBox.top(),
      nextBtnBox.left() - 2,
      prevBtnBox.bottom()
    ));

    _pageText.setString(Component.translatable(
      "mei.info.tab.page", _activePageIdx + 1, _pages.size()
    ));
  }

  private void updateChildren () {
    _renderables.clear();
    _renderables.addAll(_widgets);
    _renderables.add(_prevBtn);
    _renderables.add(_nextBtn);
    _renderables.add(_pageText);
    _listeners.clear();
    _listeners.addAll(_widgets);
    _listeners.add(_prevBtn);
    _listeners.add(_nextBtn);
  }

  private void prevPage () {
    if (_pages.size() < 2) return;

    _activePageIdx = Math.floorMod(_activePageIdx - 1, _pages.size());

    rebuildWidgets();
    rebuildNavbar();
  }

  private void nextPage () {
    if (_pages.size() < 2) return;

    _activePageIdx = (_activePageIdx + 1) % _pages.size();

    rebuildWidgets();
    rebuildNavbar();
  }

  private record EntryDisplay (
    InfoEntry entry,
    Rect bounds
  ) {}
}
