package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.atlas.AtlasTab;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;

public abstract class Tab extends AbstractWidget {
  private final Rect _bounds;

  private final AtlasTab _tab;
  private final Runnable _onSelect;

  private boolean _isSelected = false;
  private boolean _isEmpty = false;

  protected Tab (Rect bounds, AtlasTab tab, Runnable onSelect) {
    super(
      bounds.left(), bounds.top(), bounds.width(), bounds.height(),
      tab.displayName()
    );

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

  public void setEmpty (boolean isEmpty) {
    _isEmpty = isEmpty;
  }

  public void setSelected (boolean selected) {
    _isSelected = selected;
  }

  @Override
  public void onClick (double x, double y) {
    _onSelect.run();
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }
}
