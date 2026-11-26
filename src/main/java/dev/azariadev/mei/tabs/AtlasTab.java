package dev.azariadev.mei.tabs;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.dtos.DataException;
import dev.azariadev.mei.dtos.EntryDef;
import dev.azariadev.mei.dtos.TabDef;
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

  private final ResourceLocation _id;
  private final AtlasItem _icon;
  private final List<AtlasEntry> _entries;

  public AtlasTab (
    ResourceLocation id, AtlasItem icon, List<AtlasEntry> entries
  ) {
    _id = id;
    _icon = icon;
    _entries = entries;
  }

  /**
   * Builds an AtlasTab from the information contained in the definition given.
   */
  public static AtlasTab from (
    TabDef def, Map<ResourceLocation, AtlasGroup> groupRegistry
  ) throws DataException {
    var icon = AtlasItem.from(def.icon());
    List<AtlasEntry> entries = new ArrayList<>();

    for (var entryDef : def.entries()) {
      if (entryDef instanceof EntryDef.Item itemDef) {
        try {
          var it = AtlasItem.from(itemDef.item());
          entries.add(new AtlasEntry.Item(it));
        }
        catch (DataException e) {
          LOGGER.warn(
            "Skipped item '{}' in tab '{}': invalid item.",
            itemDef.item().itemId(),
            def.id()
          );
        }
      }
      else if (entryDef instanceof EntryDef.Group groupDef) {
        var group = groupRegistry.get(groupDef.id());

        if (groupRegistry == null) {
          LOGGER.warn(
            "Tab '{}' references unknown group '{}'",
            def.id(),
            groupDef.id()
          );

          continue;
        }

        entries.add(new AtlasEntry.Group(group));
      }
    }

    return new AtlasTab(def.id(), icon, entries);
  }

  public ResourceLocation getId () {
    return _id;
  }

  public String getName () {
    return _id.getPath();
  }

  public ItemStack getIcon () {
    return _icon.getStack();
  }

  public List<AtlasEntry> getEntries () {
    return _entries;
  }
}
