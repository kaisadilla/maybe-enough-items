package dev.azariadev.mei.api.gui.textures;

import net.minecraft.resources.ResourceLocation;

public record StretchNineSliceTexture (
  ResourceLocation id,
  int x0,
  int x1,
  int x2,
  int x3,
  int y0,
  int y1,
  int y2,
  int y3,
  int textureWidth,
  int textureHeight
) {
}