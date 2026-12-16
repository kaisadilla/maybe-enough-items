package dev.azariadev.mei.mei.atlas;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.mei.assets.DataException;
import dev.azariadev.mei.mei.assets.GroupAsset;
import dev.azariadev.mei.mei.assets.GroupMember;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.tags.ITagManager;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a group of items that can be displayed in a slot in the Item
 * Atlas.
 */
public final class AtlasGroup {
  private static final Logger LOGGER = LogUtils.getLogger();

  private final AtlasItem _icon;
  private volatile List<AtlasItem> _items = List.of();
  private Component _displayName;

  private AtlasGroup (Component displayName, AtlasItem icon) {
    _displayName = displayName;
    _icon = icon;
  }

  public ItemStack getIcon () {
    return _icon.getStack();
  }

  public List<AtlasItem> items () {
    return _items;
  }

  public Component displayName () {
    return _displayName;
  }

  /**
   * Builds an AtlasTab from the information contained in the definition given.
   */
  public static AtlasGroup from (GroupAsset def) throws DataException {
    var icon = AtlasItem.from(def.icon());
    var atlas = new AtlasGroup(P.componentFromId(def.id(), "mei.groups"), icon);
    atlas.rebuildItemArray(def.members());

    return atlas;
  }

  /**
   * Rebuilds the array of items contained in this group from the member array
   * given.
   * @param members An array of members of a group.
   */
  public void rebuildItemArray (List<GroupMember> members) {
    @Nullable ITagManager<Item> tags = ForgeRegistries.ITEMS.tags();

    List<AtlasItem> resolved = new ArrayList<>();

    for (var def : members) {
      if (def instanceof GroupMember.Item it) {
        try {
          var atlasIt = AtlasItem.from(it.item());
          addUnique(resolved, atlasIt);
        }
        catch (DataException ex) {
          LOGGER.warn(
            "Skipped entry '{}' in group due to error: {}",
            it.item().itemId(),
            ex
          );
        }
      }
      else if (def instanceof GroupMember.Tag tagDef && tags != null) {
        var tagKey = TagKey.create(Registries.ITEM, tagDef.tagId());
        var tag = tags.getTag(tagKey);

        // Tags are unbound until Minecraft loads the world's tag data.
        if (!tag.isBound()) continue;

        for (var it : tag) {
          var itemId = ForgeRegistries.ITEMS.getKey(it);
          if (itemId == null || it == Items.AIR) continue;

          addUnique(resolved, new AtlasItem(itemId, new ItemStack(it)));
        }
      }
    }

    _items = List.copyOf(resolved);
  }

  /**
   * Adds a candidate to the list given, if and only if it isn't already present
   * in that list. This allows the same item with different NBT tags to coexist.
   */
  private static void addUnique (List<AtlasItem> items, AtlasItem candidate) {
    var stack = candidate.getStack();

    for (var existing : items) {
      if (ItemStack.isSameItemSameTags(existing.getStack(), stack)) {
        return;
      }
    }

    items.add(candidate);
  }
}
