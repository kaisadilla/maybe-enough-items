package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.types.Rect;

/**
 * A VisualElement is a Renderable class that has defined bounds and can be
 * moved without having to make a new instance of it.
 */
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
