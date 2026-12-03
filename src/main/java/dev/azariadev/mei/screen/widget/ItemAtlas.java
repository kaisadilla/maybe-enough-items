package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.atlas.AtlasCatalog;
import dev.azariadev.mei.atlas.AtlasTab;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;

import java.util.List;
import java.util.function.Consumer;

public class ItemAtlas
  extends AbstractContainerEventHandler
  implements Renderable
{
  // TODO: These settings will be driven by resource packs.
  public static final int SLOT_SIZE = 18;
  private static final int TAB_HEIGHT = 26;
  private static final int TAB_WIDTH = 26;
  private static final int TAB_GAP = 2;

  private static final int ITEM_PANEL_PADDING = 2;

  private Rect _box = Rect.EMPTY;

  private TabContainer _tabContainer = new TabContainer(this::handleSelectTab);
  private ItemPanel _itemPanel = new ItemPanel(this::handleUpdateQuery);

  /**
   * A list of the tabs currently managed by this item atlas.
   */
  private List<AtlasTab> _tabs = List.of();
  /**
   * The index of the tab that is currently active.
   */
  private int _activeTabIdx = 0;

  public ItemAtlas () {
  }

  public void update () {
    var addRestTab = Config.addRestTab();
    _tabs = AtlasCatalog.getTabs(addRestTab);

    if (_activeTabIdx >= _tabs.size()) _activeTabIdx = 0;

    _tabContainer.update(_tabs);
    _tabContainer.setActiveTab(_activeTabIdx);
    _itemPanel.update(_tabs.get(_activeTabIdx).getEntries());
  }

  public void moveTo (Rect space) {
    var columns = Config.atlasColumns();

    int itemPanelWidth = (columns * SLOT_SIZE) + (ITEM_PANEL_PADDING * 2);

    var itemPanelRect = new Rect(
      space.right() - itemPanelWidth,
      space.top(),
      space.right(),
      space.bottom()
    );
    var itemPanelInnerRect = itemPanelRect.withPadding(ITEM_PANEL_PADDING);

    var tabsRect = new Rect(
      itemPanelRect.left() - TAB_WIDTH,
      itemPanelRect.top() + 16, // TODO: Arbitrary value
      itemPanelRect.left(),
      space.bottom()
    );

    _tabContainer.moveTo(tabsRect);
    _itemPanel.moveTo(itemPanelInnerRect);

    _box = new Rect(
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
    _tabContainer.render(g, mouseX, mouseY, partialTick);
    _itemPanel.render(g, mouseX, mouseY, partialTick);
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return List.of(_tabContainer, _itemPanel);
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return _box.contains((int)x, (int)y);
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

  private void handleSelectTab (int idx) {
    _activeTabIdx = idx;
    _tabContainer.setActiveTab(idx);
    _itemPanel.update(_tabs.get(idx).getEntries());
  }

  private void handleUpdateQuery (String query) {

  }
}
