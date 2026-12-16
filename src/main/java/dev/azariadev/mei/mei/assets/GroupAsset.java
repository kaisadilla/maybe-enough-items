package dev.azariadev.mei.mei.assets;


import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record GroupAsset (
  ResourceLocation id,
  ItemDef icon,
  List<GroupMember> members
) {
  public GroupAsset {
    members = List.copyOf(members);
  }
}