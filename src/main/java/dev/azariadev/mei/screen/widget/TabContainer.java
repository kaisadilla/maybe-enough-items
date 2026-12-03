package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.atlas.AtlasTab;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class TabContainer
  extends AbstractContainerEventHandler
  implements Renderable
{
  // TODO: Remove
  private static final int TAB_HEIGHT = 26;
  private static final int TAB_WIDTH = 26;
  private static final int TAB_GAP = 2;

  private Rect _box = Rect.EMPTY;

  private List<Tab> _tabs = new ArrayList<>();
  private IntConsumer _onSelectTab;

  public TabContainer (IntConsumer onSelectTab) {
    _onSelectTab = onSelectTab;
  }

  public void update (List<AtlasTab> tabs) {
    _tabs.clear();

    int x = _box.left();
    for (int i = 0; i < tabs.size(); i++) {
      int y = _box.top() + (i * (TAB_HEIGHT + TAB_GAP));
      if (y >= _box.bottom()) break;

      var tab = tabs.get(i);
      var idx = i;

      _tabs.add(new Tab(
        new Rect(x, y, x + TAB_WIDTH, y + TAB_HEIGHT),
        tab,
        () -> _onSelectTab.accept(idx)
      ));
    }
  }

  public void moveTo (Rect box) {
    _box = box;
  }

  public void setActiveTab (int index) {
    for (int i = 0; i < _tabs.size(); i++) {
      _tabs.get(i).setSelected(i == index);
    }
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    for (var tab : _tabs) {
      tab.render(g, mouseX, mouseY, partialTick);
    }
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return _tabs;
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return _box.contains((int)x, (int)y);
  }
}
