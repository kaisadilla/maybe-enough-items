package dev.azariadev.mei.api.types;

public enum LookupMode {
  /**
   * Return entries that produce the item given. e.g. for minecraft:crafting,
   * this would be recipes whose output is this item.
   */
  PRODUCING,
  /**
   * Return entries that use the item given. e.g. for minecraft:crafting, this
   * would be recipes that use this item as an ingredient.
   */
  USING,
  /**
   * Return entries related to this entry. Used for entries that aren't
   * transformative (e.g. mei:info).
   */
  ABOUT
}
