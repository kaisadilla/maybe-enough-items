package dev.azariadev.mei.mei.atlas;

/**
 * Represents the content of one slot in the atlas. This can be either an item
 * or a group of items.
 */
public sealed interface AtlasEntry
  permits AtlasEntry.Item, AtlasEntry.Group
{
  record Item (AtlasItem item) implements AtlasEntry {}

  /**
   * Represents a group of items.
   * @param group The group it contains.
   * @param index The index of the group inside the tab it belongs to. This
   *              index starts at 0 for the first group in a given tab and
   *              increments by 1 for each subsequent group in that tab.
   */
  record Group (
    AtlasGroup group,
    int index
  ) implements AtlasEntry {}
}
