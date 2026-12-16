package dev.azariadev.mei.mei.assets;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import dev.azariadev.mei.JsonHelper;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * An item is either a string containing an id
 * (e.g. {@code "minecraft:oak_log"})
 * or an object containing an id, and optionally a count and / or a NBT tag
 * (e.g. {@code
 * {
 *  "item": "minecraft:potion",
 *  "count": 1,
 *  "tag": "{Potion:\"minecraft:water\"}"
 *  }
 * })
 * @param itemId This item's id.
 * @param count The size of the stack.
 * @param tag An NBT tag.
 */
public record ItemDef (
  ResourceLocation itemId,
  int count,
  @Nullable String tag
) {
  private static final Logger LOGGER = LogUtils.getLogger();

  public static ItemDef parse (JsonElement json) {
    if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
      return new ItemDef(JsonHelper.parseId(json.getAsString()), 1, null);
    }

    if (json.isJsonObject() == false) {
      throw new JsonParseException(
        "Expected an item identifier or an item stack object."
      );
    }

    var obj = json.getAsJsonObject();
    var itemId = JsonHelper.parseId(JsonHelper.getRequiredString(obj, "item"));

    int count = 1;

    if (obj.has("count")) {
      var countEl = obj.get("count");

      if (
        countEl.isJsonPrimitive() == false
          || countEl.getAsJsonPrimitive().isNumber() == false
      ) {
        throw new JsonParseException("Expected 'count' to be an integer.");
      }

      try {
        count = countEl.getAsBigDecimal().intValueExact();
      }
      catch (ArithmeticException | NumberFormatException ex) {
        throw new JsonParseException("'count' must be an integer.");
      }

      if (count < 1 || count > 127) {
        throw new JsonParseException("'count' must be between 1 and 127.");
      }
    }

    String tag = null;

    if (obj.has("tag")) {
      tag = JsonHelper.getRequiredString(obj, "tag");

      try {
        TagParser.parseTag(tag);
      }
      catch (CommandSyntaxException ex) {
        throw new JsonParseException("Invalid item NBT: " + ex.getMessage());
      }
    }

    for (String key : obj.keySet()) {
      if (
        key.equals("item") == false
          && key.equals("count") == false
          && key.equals("tag") == false
      ) {
        LOGGER.warn("Ignored unknown item field '{}'.", key);
      }
    }

    return new ItemDef(itemId, count, tag);
  }
}