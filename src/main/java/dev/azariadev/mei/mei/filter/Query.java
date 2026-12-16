package dev.azariadev.mei.mei.filter;

public record Query (
  /**
   * The kind of query this is.
   */
  Kind kind,
  /**
   * The contents of the query.
   */
  String content,
  /**
   * If true, it filters out anything that matches it.
   */
  boolean isNegated,
  /**
   * The first character that belongs to this query (inclusive).
   */
  int start,
  /**
   * The last character that belongs to this query (exclusive).
   */
  int end
) {
  public enum Kind {
    TEXT, // text
    NAMESPACE, // @regions_unexplored
    TAG, // #minecraft:log
    TOOLTIP, // $grout
    COLOR, // ^red
    ID, // &tconstruct:seared_bricks
  }
}