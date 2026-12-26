package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.exceptions.UnreachableError;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.atlas.AtlasEntry;
import dev.azariadev.mei.mei.atlas.AtlasTab;
import dev.azariadev.mei.mei.filter.Filter;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.IntStream;

public class ItemAtlas
  extends AbstractContainerEventHandler
  implements Renderable, GuiEventListener, NarratableEntry
{
  // TODO: These settings will be driven by resource packs.
  public static final int SLOT_SIZE = 18;

  public static final int ITEM_PANEL_GAP = 2;
  public static final int NAVBAR_BUTTON_SIZE = 20;
  public static final int ITEM_PANEL_PADDING = 2;

  public static final int ITEM_GRID_ODD_BG_COL = 0x2c8d8d8d; // = 0x2c3d3d3d;
  public static final int ITEM_GRID_EVEN_BG_COL = 0x203d3d3d; // = 0x2c8d8d8d;
  public static final int ITEM_GRID_HOVER_BG_COL = 0x80ffffff;

  public static final int ITEM_GRID_GROUP_BG_COL = 0x30ffffff;
  public static final int ITEM_GRID_GROUP_BORDER_COL = 0x40ffffff;

  public static final int TAB_BG_COL = ITEM_GRID_ODD_BG_COL;
  public static final int TAB_BG_HOVER_COL = 0x40ffffff;
  public static final int TAB_BG_SELECTED_COL = 0x80ffffff;
  public static final int TAB_BG_EMPTY_COL = 0x40000000;

  private Rect _bounds = Rect.EMPTY;

  private ItemAtlasTabContainer _tabContainer;
  private final ItemPanel _itemPanel = new ItemPanel();

  /**
   * A list of the tabs currently managed by this item atlas.
   */
  private List<AtlasTab> _tabs = List.of();
  /**
   * The index of the tab that is currently active.
   */
  private int _activeTabIdx = 0;
  /**
   * Maps each atlas tab to a set of group indices. Members of that set indicate
   * which groups are currently expanded in that tab.
   */
  private final HashMap<AtlasTab, IntSet> _expandedGroups = new HashMap<>();
  private Filter _filter = new Filter("");

  public ItemAtlas () {
    _itemPanel.setFilterChangeHandler(this::handleUpdateFilter);
    _itemPanel.setExpandGroupHandler(this::handleExpandGroup);
    _itemPanel.setCollapseGroupHandler(this::handleCollapseGroup);

    updateTabContainerStyle();
  }

  /**
   * Updates the information held by this item atlas.
   */
  public void updateInfo (List<AtlasTab> tabs) {
    _tabs = tabs;

    _expandedGroups.clear();
    for (var tab : _tabs) _expandedGroups.put(tab, new IntOpenHashSet());

    if (_activeTabIdx >= _tabs.size()) _activeTabIdx = 0;

    _tabContainer.updateInfo(_tabs);
    _tabContainer.setActiveTab(_activeTabIdx);
    _itemPanel.updateInfo(getCurrentEntries());

    markEmptyTabs();
  }

  /**
   * Moves this item atlas to the rect given.
   */
  public void moveTo (Rect space) {
    // The logic to fit the item atlas is as follows: if the entire atlas fits,
    // then we don't have to do anything. If it doesn't, then we shrink the tab
    // container as much as we can. If that isn't enough, then we also shrink
    // the item panel.
    var columns = Config.atlasColumns();
    int maxWidth = space.width() - 2;
    // 1. Give the item panel all the space it wants.
    int itemPanelWidth = _itemPanel.getTargetWidth();
    // 2. Give the tab container the space it needs, but constrained to whatever
    // the item panel left available.
    int tabContainerWidth =
      _tabContainer.getRequiredWidth(maxWidth - itemPanelWidth);
    // 3. Recalculate the item panel's width to fit within the space the tab
    // container has left available.
    itemPanelWidth = _itemPanel.getRequiredWidth(maxWidth - tabContainerWidth);

    var itemPanelRect = new Rect(
      space.right() - itemPanelWidth,
      space.top(),
      space.right(),
      space.bottom()
    );

    var tabsRect = new Rect(
      itemPanelRect.left() - tabContainerWidth,
      space.top(),
      itemPanelRect.left(),
      space.bottom()
    );

    _tabContainer.moveTo(tabsRect);
    _itemPanel.moveTo(itemPanelRect);

    markEmptyTabs();

    _bounds = new Rect(
      tabsRect.left(),
      space.top(),
      space.right(),
      space.bottom()
    );
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    _itemPanel.render(g, mouseX, mouseY, partialTick);
    _tabContainer.render(g, mouseX, mouseY, partialTick);
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return List.of(_tabContainer, _itemPanel);
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return _bounds.contains((int)x, (int)y);
  }

  @Override
  public boolean mouseScrolled (double x, double y, double delta) {
    if (!isMouseOver(x, y)) return false;

    if (super.mouseScrolled(x, y, delta)) return true;

    // Consume the event, stopping its propagation.
    return true;
  }

  @Override
  public boolean mouseClicked (double x, double y, int button) {
    var handled = super.mouseClicked(x, y, button);
    if (!handled) setFocused(null);

    return handled;
  }

  public boolean isSearchboxFocused () {
    return getFocused() == _itemPanel && _itemPanel.isTextboxFocused();
  }

  /**
   * Updates the tab container to use the style currently defined in the config.
   */
  private void updateTabContainerStyle () {
    switch (Config.tabBarStyle()) {
      case LIST -> {
        _tabContainer = new ItemAtlasListTabContainer(this::handleSelectTab);
      }
      case CELLS -> {
        _tabContainer = new ItemAtlasCellTabContainer(this::handleSelectTab);
      }
      default -> {
        throw new IllegalStateException(
          "Unexpected value: " + Config.tabBarStyle()
        );
      }
    }
  }

  private void handleSelectTab (int idx) {
    if (idx == _activeTabIdx) return;

    _activeTabIdx = idx;
    _tabContainer.setActiveTab(idx);
    _itemPanel.updateInfo(getCurrentEntries());
  }

  private void handleUpdateFilter (Filter filter) {
    _filter = filter;
    _itemPanel.updateInfo(getCurrentEntries());
    markEmptyTabs();
  }

  private void handleExpandGroup (int groupId) {
    getActiveExpandSet().add(groupId);
    _itemPanel.updateInfo(getCurrentEntries());
  }

  private void handleCollapseGroup (int groupId) {
    getActiveExpandSet().remove(groupId);
    _itemPanel.updateInfo(getCurrentEntries());
  }

  /**
   * Returns a list with the entries that are currently shown in the item panel.
   * This method expands groups that are expanded and filter entries according
   * to the current content.
   * @return
   */
  private List<GridEntry> getCurrentEntries () {
    List<GridEntry> entries = new ArrayList<>();

    var activeTab = _tabs.get(_activeTabIdx);
    var expandSet = getActiveExpandSet();

    for (var entry : activeTab.entries()) {
      if (entry instanceof AtlasEntry.Item it) {
        if (_filter.match(it.item())) {
          entries.add(new GridEntry.Item(it.item()));
        }
      }
      else if (entry instanceof AtlasEntry.Group g) {
        var expanded = expandSet.contains(g.index());

        if (expanded) {
          for (var it : g.group().items()) {
            if (_filter.match(it)) {
              entries.add(new GridEntry.GroupItem(it, g.group(), g.index()));
            }
          }
        }
        else {
          if (_filter.anyMatchIt(g.group().items())) {
            entries.add(new GridEntry.CollapsedGroup(g.group(), g.index()));
          }
        }
      }
      else throw new UnreachableError(AtlasEntry.class);
    }

    return entries;
  }

  /**
   * Check which tabs will display no items due to the current filter and marks
   * them as empty. This automatically removes the mark on tabs that are no
   * longer empty.
   */
  private void markEmptyTabs () {
    var emptyTabs = IntStream.range(0, _tabs.size())
      .filter(i -> !_filter.anyMatch(_tabs.get(i).entries()))
      .collect(IntOpenHashSet::new, IntSet::add, IntSet::addAll);

    _tabContainer.setEmptyTabs(emptyTabs);
  }

  private IntSet getActiveExpandSet () {
    var set = _expandedGroups.get(_tabs.get(_activeTabIdx));
    if (set == null) {
      set = new IntOpenHashSet();
      _expandedGroups.put(_tabs.get(_activeTabIdx), new IntOpenHashSet());
    }

    return set;
  }

  @Override
  public NarrationPriority narrationPriority () {
    return NarrationPriority.HOVERED;
  }

  @Override
  public void updateNarration (NarrationElementOutput pNarrationElementOutput) {

  }
}
