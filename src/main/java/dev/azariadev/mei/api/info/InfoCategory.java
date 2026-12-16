package dev.azariadev.mei.api.info;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record InfoCategory (
  ResourceLocation id,
  Component name,
  ItemStack icon,
  int order
) {}