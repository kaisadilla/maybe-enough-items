package dev.azariadev.mei.mei.atlas;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.mei.assets.DataException;
import dev.azariadev.mei.mei.assets.TabAsset;
import dev.azariadev.mei.mei.assets.TabMember;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Represents one tab in the Item Atlas.
 */
public final class AtlasTab {
  private static final Logger LOGGER = LogUtils.getLogger();

  private final Component _name;
  private final AtlasItem _icon;
  private final List<AtlasEntry> _entries;

  public AtlasTab (Component name, AtlasItem icon, List<AtlasEntry> entries) {
    _name = name;
    _icon = icon;
    _entries = entries;
  }

  /**
   * Builds an AtlasTab from the information contained in the definition given.
   */
  public static AtlasTab from (
    Component name, TabAsset def, Map<ResourceLocation, AtlasGroup> groupRegistry
  ) throws DataException {
    var icon = AtlasItem.from(def.icon());
    List<AtlasEntry> entries = new ArrayList<>();

    int groupIndex = 0;
    for (var entryDef : def.entries()) {
      if (entryDef instanceof TabMember.Item itemMember) {
        try {
          var it = AtlasItem.from(itemMember.item());
          entries.add(new AtlasEntry.Item(it));
        }
        catch (DataException e) {
          LOGGER.warn(
            "Skipped item '{}' in tab '{}': invalid item.",
            itemMember.item().itemId(),
            def.id()
          );
        }
      }
      else if (entryDef instanceof TabMember.Group groupMember) {
        var group = groupRegistry.get(groupMember.id());

        if (group == null) {
          LOGGER.warn(
            "CellTab '{}' references unknown group '{}'",
            def.id(),
            groupMember.id()
          );

          continue;
        }

        entries.add(new AtlasEntry.Group(group, groupIndex));

        groupIndex += 1;
      }
    }

    return new AtlasTab(name, icon, entries);
  }

  public Component displayName () {
    return _name;
  }

  public ItemStack icon () {
    return _icon.getStack();
  }

  public List<AtlasEntry> entries () {
    return _entries;
  }

  //public List<AtlasEntry> getFilteredEntries (String content) {
  //
  //}
}
