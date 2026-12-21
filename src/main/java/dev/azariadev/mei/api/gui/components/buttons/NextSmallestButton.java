package dev.azariadev.mei.api.gui.components.buttons;

import dev.azariadev.mei.api.gui.components.TextureButton;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Vec2;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.function.IntConsumer;

public class NextSmallestButton extends TextureButton {
  private static final ResourceLocation TEX_BG =
    P.getId("mei", "textures/gui/buttons.png");

  public NextSmallestButton (Vec2 topLeft, IntConsumer clickHandler) {
    super(
      topLeft.asTopLeft(SMALLEST_SIZE, SMALLEST_SIZE),
      Component.empty(),
      clickHandler,
      TEX_BG,
      12, 0
    );
  }
}
