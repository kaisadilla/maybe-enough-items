package dev.azariadev.mei.util;

public final /*static*/ class Math2 {
  private Math2 () {}

  public static int clamp (int val, int min, int max) {
    return Math.max(min, Math.min(val, max));
  }

  /**
   * Returns how many groups are needed to hold the amount of items given.
   * If the amount of items is 0, this returns 0. If the capacity is 0 and items
   * is bigger than 0, this function throws.
   * @param capacity The maximum amount of items each group can hold.
   * @param items The amount of items.
   */
  public static int groups (int capacity, int items) {
    return items <= 0
      ? 0
      : ((items - 1) / capacity) + 1;
  }
}
