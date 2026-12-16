package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.mei.atlas.AtlasGroup;
import dev.azariadev.mei.mei.atlas.AtlasItem;

public sealed interface GridEntry
  permits GridEntry.Item, GridEntry.CollapsedGroup, GridEntry.GroupItem
{
  /**
   * Represents a free item in a tab.
   * @param item The item it contains.
   */
  record Item (
    AtlasItem item
  ) implements GridEntry {}

  /**
   * Represents an item that belongs to a group that is expanded.
   * @param item The item it contains.
   * @param group The group this item belongs to.
   * @param groupIndex The index of the group.
   */
  record GroupItem (
    AtlasItem item,
    AtlasGroup group,
    int groupIndex
  ) implements GridEntry {}

  /**
   * Represents a group in a tab that is collapsed.
   * @param group The group it contains.
   * @param groupIndex The index of the group.
   */
  record CollapsedGroup (
    AtlasGroup group,
    int groupIndex
  ) implements GridEntry {}
}
