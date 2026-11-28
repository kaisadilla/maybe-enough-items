package dev.azariadev.mei.util;

public class Math2 {
  private Math2 () {}

  public static int clamp (int val, int min, int max) {
    return Math.max(min, Math.min(val, max));
  }
}
