package dev.azariadev.mei.api.types;

public enum TabBarStyle {
  LIST,
  CELLS,
  ;

  public static TabBarStyle parse (String value) {
    return switch (value) {
      case "list" -> TabBarStyle.LIST;
      case "cells" -> TabBarStyle.CELLS;
      default -> throw new IllegalArgumentException();
    };
  }
}
