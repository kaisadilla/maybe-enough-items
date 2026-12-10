package dev.azariadev.mei.gui.elements;

import dev.azariadev.mei.types.Rect;
import net.minecraft.network.chat.Component;

public class Button extends  net.minecraft.client.gui.components.Button {
  public Button (Rect bounds, Component content, OnPress pressHandler) {
    super(
      bounds.left(), bounds.top(), bounds.width(), bounds.height(),
      content,
      pressHandler,
      net.minecraft.client.gui.components.Button.DEFAULT_NARRATION
    );
  }

  public Button (Component content, OnPress pressHandler) {
    this(Rect.EMPTY, content, pressHandler);
  }

  public void moveTo (Rect bounds) {
    setX(bounds.left());
    setY(bounds.top());
    setWidth(bounds.width());
    setHeight(bounds.height());
  }
}
