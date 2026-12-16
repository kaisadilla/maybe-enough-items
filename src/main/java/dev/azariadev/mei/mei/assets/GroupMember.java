package dev.azariadev.mei.mei.assets;


import com.google.gson.JsonElement;
import dev.azariadev.mei.JsonHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * A group member is either an item (id string, object for item stack, etc) or
 * a tag prefixed with "#".
 */
public sealed interface GroupMember
  permits GroupMember.Item, GroupMember.Tag
{
  record Item (ItemDef item) implements GroupMember {}
  record Tag (ResourceLocation tagId) implements GroupMember {}

  static GroupMember parse (JsonElement element) {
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