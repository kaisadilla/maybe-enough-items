package dev.azariadev.mei.screen;

import dev.azariadev.mei.types.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ScreenEvent;

public class SearchboxOrig {
  private EditBox _editBox;

  public SearchboxOrig () {
    _editBox = new EditBox(
      Minecraft.getInstance().font,
      0, 0,
      0, 0,
      Component.translatable("mei.gui.search")
    );

    _editBox.setHint(Component.translatable("mei.gui.search_hint"));
    _editBox.setBordered(true);
    _editBox.setMaxLength(128);
  }

  public void update (Rect box) {
    _editBox.setX(box.left());
    _editBox.setY(box.top());
    _editBox.setWidth(box.right() - box.left());
    _editBox.setHeight(box.bottom() - box.top());
  }

  public void attach (ScreenEvent.Init.Post evt) {
    evt.addListener(_editBox);
  }
}
