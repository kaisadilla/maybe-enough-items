package dev.azariadev.mei.atlas;

/**
 * Represents the content of one slot in the atlas. This can be either an item
 * or a group of items.
 */
public sealed interface AtlasEntry
  permits AtlasEntry.Item, AtlasEntry.Group
{
  record Item (AtlasItem item) implements AtlasEntry {}
  record Group (AtlasGroup group) implements AtlasEntry {}
}
