package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.atlas.AtlasGroup;
import dev.azariadev.mei.atlas.AtlasItem;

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
   * Represents a group in a tab that is collapsed.
   * @param group The group it contains.
   * @param groupId The group's id.
   */
  record CollapsedGroup (
    AtlasGroup group,
    int groupId
  ) implements GridEntry {}

  /**
   * Represents an item that belongs to a group that is expanded.
   * @param item The item it contains.
   * @param groupId The id of the group this item belongs to.
   */
  record GroupItem (
    AtlasItem item,
    int groupId
  ) implements GridEntry {}
}
