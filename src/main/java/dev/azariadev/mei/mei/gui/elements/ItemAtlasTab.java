package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.components.Widget;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.atlas.AtlasTab;
import net.minecraft.client.gui.narration.NarrationElementOutput;

public abstract class ItemAtlasTab extends Widget {
  private final Rect _bounds;

  private final AtlasTab _tab;
  private final Runnable _onSelect;

  private boolean _isSelected = false;
  private boolean _isEmpty = false;
  private boolean _isAtEdge = false;

  protected ItemAtlasTab (Rect bounds, AtlasTab tab, Runnable onSelect) {
    super(bounds, tab.displayName());

    _bounds = bounds;
    _tab = tab;
    _onSelect = onSelect;
  }

  public Rect bounds () {
    return _bounds;
  }

  public AtlasTab tab () {
    return _tab;
  }

  public boolean isSelected () {
    return _isSelected;
  }

  public boolean isEmpty () {
    return _isEmpty;
  }

  public boolean isAtEdge () {
    return _isAtEdge;
  }

  public void setEmpty (boolean val) {
    _isEmpty = val;
  }

  public void setSelected (boolean val) {
    _isSelected = val;
  }

  public void setAtEdge (boolean val) {
    _isAtEdge = val;
  }

  @Override
  public void onLeftClick (double x, double y) {
    _onSelect.run();
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }
}
