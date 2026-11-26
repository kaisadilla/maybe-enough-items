package dev.azariadev.mei;

import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class JsonHelper {
  private JsonHelper() {}

  public static JsonObject readObject (Resource res) throws IOException {
    try (
      var reader = new InputStreamReader(res.open(), StandardCharsets.UTF_8)
    ) {
      var json = JsonParser.parseReader(reader);

      if (!json.isJsonObject()) {
        throw new JsonParseException("Expected a JSON object.");
      }

      return json.getAsJsonObject();
    }
  }

  public static JsonElement getRequired (JsonObject obj, String key) {
    var el = obj.get(key);

    if (el == null) throw new JsonParseException(
      "Missing required property '" + key + "'."
    );

    return el;
  }

  public static JsonArray getRequiredArray (JsonObject obj, String key) {
    var el = obj.get(key);

    if (el.isJsonArray() == false) throw new JsonParseException(
      "Expected '" + key + "' to be an array."
    );

    return el.getAsJsonArray();
  }

  public static String getRequiredString (JsonObject obj, String key) {
    var el = obj.get(key);

    if (el == null) {
      throw new JsonParseException("Missing required property '" + key + "'.");
    }

    return asString(el);
  }

  public static String asString (JsonElement el) {
    if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
      throw new JsonParseException("Expected a string.");
    }

    String val = el.getAsString().trim();

    if (val.isEmpty()) {
      throw new JsonParseException("String is empty.");
    }

    return val;
  }

  public static ResourceLocation parseId (String val) {
    var id = ResourceLocation.tryParse(val);

    if (id == null) {
      throw new JsonParseException("Invalid resource identifier '" + val + "'");
    }

    return id;
  }
}
