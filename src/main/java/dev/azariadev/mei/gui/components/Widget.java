package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.types.Rect;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

public abstract class Widget extends AbstractWidget {
  private Rect _bounds;

  public Widget (Rect bounds, Component message) {
    super(
      bounds.left(), bounds.top(), bounds.width(), bounds.height(), message
    );

    _bounds = bounds;
  }

  public Widget (Component message) {
    this(Rect.EMPTY, message);
  }

  public Rect bounds () {
    return _bounds;
  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;

    super.setX(bounds.left());
    super.setY(bounds.top());
    super.setWidth(bounds.width());
    super.setHeight(bounds.height());
  }
}
