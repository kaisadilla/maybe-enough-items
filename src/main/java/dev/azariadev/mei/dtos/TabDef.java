package dev.azariadev.mei.dtos;


import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record TabDef (
  ResourceLocation id,
  ItemDef icon,
  List<EntryDef> entries
) {
  public TabDef {
    entries = List.copyOf(entries);
  }
}