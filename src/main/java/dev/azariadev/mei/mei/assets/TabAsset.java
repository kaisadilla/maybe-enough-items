package dev.azariadev.mei.mei.assets;


import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record TabAsset (
  ResourceLocation id,
  ItemDef icon,
  List<TabMember> entries
) {
  public TabAsset {
    entries = List.copyOf(entries);
  }
}