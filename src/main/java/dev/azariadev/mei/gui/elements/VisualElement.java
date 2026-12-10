package dev.azariadev.mei.gui.elements;

import dev.azariadev.mei.types.Rect;
import net.minecraft.client.gui.components.Renderable;

public abstract class VisualElement implements Renderable {
  private Rect _bounds;

  protected VisualElement () {
    _bounds = Rect.EMPTY;
  }

  protected VisualElement (Rect bounds) {
    _bounds = bounds;
  }

  public Rect bounds () {
    return _bounds;
  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;
  }
}
