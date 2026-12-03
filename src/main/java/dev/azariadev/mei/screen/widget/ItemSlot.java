package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.atlas.AtlasItem;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class ItemSlot extends AbstractWidget {
  private Rect _box;
  private AtlasItem _item;

  public ItemSlot (Rect box, AtlasItem item) {
    super(
      box.left(), box.top(), box.width(), box.height(),
      Component.translatable("TODO ")
    );

    _box = box;
    _item = item;
  }

  @Override
  protected void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    GuiDraw.renderItem(g, _item.getStack(), _box.left() + 1, _box.top() + 1);

    if (isHovered) {
      GuiDraw.fill(g, _box, 0x40ffffff);

      g.renderTooltip(
        Minecraft.getInstance().font, _item.getStack(), mouseX, mouseY
      );
    }
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }
}
