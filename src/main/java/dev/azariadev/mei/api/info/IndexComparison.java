package dev.azariadev.mei.api.info;

/**
 * Index comparisons are used by ItemStackResource to determine if two instances
 * should be indexed together. IndexComparisons are partial: this means that an
 * IndexComparison doesn't completely verify that two instances are equivalent -
 * it just implements one check and lets other comparisons deal with other
 * checks (e.g. PotionIndexComparison would only make a comparison if a and b
 * are potions, otherwise it would just return true because any other
 * discrimination would not be its concern).
 * Two instances of ItemStackResource are only considered equivalent when they
 * pass each and every registered IndexComparison, which means that you should
 * NEVER return false for states that aren't your concern.
 */
public interface IndexComparison {
  boolean areEqual (ItemStackResource a, ItemStackResource b);
  int getHash (ItemStackResource self);
}
