package dev.azariadev.mei.dtos;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record CatalogDef(
  boolean present,
  List<ResourceLocation> tabs
) {
  public CatalogDef {
    tabs = List.copyOf(tabs);
  }
}