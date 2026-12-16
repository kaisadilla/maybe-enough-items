package dev.azariadev.mei.mei.assets;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.Main;
import dev.azariadev.mei.api.events.MeiAssetsUpdateEvent;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MeiAssets {
  private MeiAssets () {}

  private static final Logger LOGGER = LogUtils.getLogger();

  private static volatile State _state = State.empty();

  public static Map<ResourceLocation, GroupAsset> groups () {
    return _state.groups;
  }

  public static Map<ResourceLocation, TabAsset> tabs () {
    return _state.tabs;
  }

  /**
   * Builds registries from the prepared data given.
   */
  static void apply (MeiAssetLoader.PreparedData data) {
    LOGGER.debug("Updating asset registries...");

    _state = new State(
      immutableOrderedMap(data.groups()),
      immutableOrderedMap(data.tabs())
    );

    Main.EVENT_BUS.post(new MeiAssetsUpdateEvent());
    LOGGER.debug("Updated asset registries.");
  }

  private static <T> Map<ResourceLocation, T> immutableOrderedMap(
    Map<ResourceLocation, T> src
  ) {
    return Collections.unmodifiableMap(new LinkedHashMap<>(src));
  }

  private record State (
    Map<ResourceLocation, GroupAsset> groups,
    Map<ResourceLocation, TabAsset> tabs
  ) {
    private static State empty() {
      return new State(Map.of(), Map.of());
    }
  }
}
