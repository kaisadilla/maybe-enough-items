package dev.azariadev.mei.util;

import net.minecraft.client.Minecraft;

import java.math.RoundingMode;
import java.text.NumberFormat;

/**
 * Contains functions that format values into strings. These methods may use
 * the user's Minecraft's client localization data so these functions can only
 * be safely called in the client.
 */
public final /*static*/ class MinecraftFmt {
  private MinecraftFmt () {}

  public static String format (double val, int maxDecimalDigits) {
    var locale = Minecraft.getInstance().getLanguageManager().getJavaLocale();

    var fmt = NumberFormat.getNumberInstance(locale);
    fmt.setMaximumFractionDigits(maxDecimalDigits);
    fmt.setMinimumFractionDigits(0);
    fmt.setRoundingMode(RoundingMode.HALF_UP);

    return fmt.format(val);
  }
}
