package dev.azariadev.mei.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public class Helpers {
  private Helpers () {}

  public static void playClickSound () {
    Minecraft.getInstance().getSoundManager().play(
      SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f)
    );
  }
}
