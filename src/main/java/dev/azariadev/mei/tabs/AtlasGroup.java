package dev.azariadev.mei.tabs;

import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import dev.azariadev.mei.JsonHelper;
import dev.azariadev.mei.dtos.DataException;
import dev.azariadev.mei.dtos.GroupDef;
import dev.azariadev.mei.dtos.ItemDef;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a group of items that can be displayed in a slot in the Item
 * Atlas.
 */
public final class AtlasGroup {
  private static final Logger LOGGER = LogUtils.getLogger();

  private final ResourceLocation _id;
  private final AtlasItem _icon;
  private final List<MemberDef> _defs;

  private volatile List<AtlasItem> _items = List.of();

  public AtlasGroup (
    ResourceLocation id, AtlasItem icon, List<MemberDef> defs
  ) {
    _id = id;
    _icon = icon;
    _defs = defs;
  }

  /**
   * Builds an AtlasTab from the information contained in the definition given.
   */
  public static AtlasGroup from (GroupDef def) throws DataException {
    var icon = AtlasItem.from(def.icon());

    return new AtlasGroup(def.id(), icon, def.members());
  }

  public ResourceLocation getId() {
    return _id;
  }

  public ItemStack getIcon() {
    return _icon.getStack();
  }

  public List<AtlasItem> getItems() {
    return _items;
  }

  /**
   * Updates the list of items contained in this group. This should be called
   * whenever item tags are updated.
   */
  void updateItems () {
    LOGGER.info("Updating items contained by groups.");

    List<AtlasItem> resolved = new ArrayList<>();

    for (MemberDef def : _defs) {
      if (def instanceof MemberDef.Item it) {
        try {
          var atlasIt = AtlasItem.from(it.item());
          addUnique(resolved, atlasIt);
        }
        catch (DataException ex) {
          LOGGER.warn("Skipped entry in group '{}' due to error: {}", _id, ex);
        }
      }
      else if (def instanceof MemberDef.Tag tagDef) {
        var tagKey = TagKey.create(Registries.ITEM, tagDef.tagId());
        var tag = ForgeRegistries.ITEMS.tags().getTag(tagKey);
        // Tags are unbound until Minecraft loads the world's tag data.
        if (tag.isBound() == false) continue;

        for (var it : tag) {
          var itemId = ForgeRegistries.ITEMS.getKey(it);
          if (itemId == null || it == Items.AIR) continue;

          addUnique(resolved, new AtlasItem(itemId, it, new ItemStack(it)));
        }
      }
    }

    _items = List.copyOf(resolved);
  }

  /**
   * Adds a candidate to the list given, if and only if it isn't already present
   * in that list. This allows the same item with different NBT tags to coexist.
   * @param items
   * @param candidate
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

  public sealed interface MemberDef permits MemberDef.Item, MemberDef.Tag {
    public record Item (ItemDef item) implements MemberDef {}
    public record Tag (ResourceLocation tagId) implements MemberDef {}

    public static MemberDef parse (JsonElement element) {
      if (
        element.isJsonPrimitive()
        && element.getAsJsonPrimitive().isString()
      ) {
        var val = JsonHelper.asString(element);

        if (val.startsWith("#")) return new Tag(
          JsonHelper.parseId(val.substring(1))
        );
      }

      return new Item(ItemDef.parse(element));
    }
  }
}
