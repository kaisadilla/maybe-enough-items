package dev.azariadev.mei.dtos;


import dev.azariadev.mei.tabs.AtlasGroup;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record GroupDef (
  ResourceLocation id,
  ItemDef icon,
  List<AtlasGroup.MemberDef> members
) {
  public GroupDef {
    members = List.copyOf(members);
  }
}