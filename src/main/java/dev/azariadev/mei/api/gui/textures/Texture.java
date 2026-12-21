package dev.azariadev.mei.api.gui.textures;

import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import net.minecraft.resources.ResourceLocation;

/**
 * Represents a portion of a texture.
 * @param id The location of the texture within the assets.
 * @param left The left position where the portion starts.
 * @param top The left position where the portion ends.
 * @param width The portion's width.
 * @param height The portion's height.
 * @param textureWidth The entire texture's width.
 * @param textureHeight The entire texture's height.
 */
public record Texture (
  ResourceLocation id,
  int left,
  int top,
  int width,
  int height,
  int textureWidth,
  int textureHeight
) {
  public Rect bounds (Vec2 origin) {
    return origin.asTopLeft(width, height);
  }
}
