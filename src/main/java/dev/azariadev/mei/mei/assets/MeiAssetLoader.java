package dev.azariadev.mei.mei.assets;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.JsonHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.*;

public final class MeiAssetLoader
  extends SimplePreparableReloadListener<MeiAssetLoader.PreparedData>
{
  private static final String GROUPS_PATH = "item_atlas/groups";
  private static final String TABS_PATH = "item_atlas/tabs";

  private static final Logger LOGGER = LogUtils.getLogger();

  @Override
  protected PreparedData prepare (
    ResourceManager mgr, ProfilerFiller profiler
  ) {
    var groups = loadGroups(mgr);
    var tabs = loadTabs(mgr);

    LOGGER.info(
      "MEI assets: loaded {} groups and {} tabs.", groups.size(), tabs.size()
    );

    return new PreparedData(groups, tabs);
  }

  @Override
  protected void apply (
    PreparedData data, ResourceManager mgr, ProfilerFiller profiler
  ) {
    MeiAssets.apply(data);
  }

  private static Map<ResourceLocation, GroupAsset> loadGroups (
    ResourceManager mgr
  ) {
    var resources = mgr.listResources(
      GROUPS_PATH,
      id -> id.getPath().startsWith(GROUPS_PATH + "/")
        && id.getPath().endsWith(".json")
    );
    Map<ResourceLocation, GroupAsset> result = new LinkedHashMap<>();

    var ordered = resources.entrySet().stream()
      .sorted(Comparator.comparing(
        entry -> getLogicalId(entry.getKey(), GROUPS_PATH).toString()
      ))
      .toList();

    for (var entry : ordered) {
      var id = getLogicalId(entry.getKey(), GROUPS_PATH);

      try {
        var root = JsonHelper.readObject(entry.getValue());
        var icon = ItemDef.parse(JsonHelper.getRequired(root, "icon"));
        var items = JsonHelper.getRequiredArray(root, "items");

        List<GroupMember> members = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
          try {
            members.add(GroupMember.parse(items.get(i)));
          }
          catch (RuntimeException ex) {
            LOGGER.warn(
              "Skipped invalid member {} of group '{}': {}",
              i,
              id,
              ex.getMessage()
            );
          }
        }

        result.put(id, new GroupAsset(id, icon, members));
      }
      catch (IOException | RuntimeException ex) {
        LOGGER.error(
          "Failed to load Item Atlas group '{}'",
          id,
          ex
        );
      }
    }

    return result;
  }

  private static Map<ResourceLocation, TabAsset> loadTabs (ResourceManager mgr) {
    var resources = mgr.listResources(
      TABS_PATH,
      id -> id.getPath().startsWith(TABS_PATH + "/")
        && id.getPath().endsWith(".json")
    );

    Map<ResourceLocation, TabAsset> result = new LinkedHashMap<>();

    var ordered = resources.entrySet().stream()
      .sorted(Comparator.comparing(
        entry -> getLogicalId(entry.getKey(), TABS_PATH).toString()
      ))
      .toList();

    for (var entry : ordered) {
      var id = getLogicalId(entry.getKey(), TABS_PATH);

      try {
        var root = JsonHelper.readObject(entry.getValue());
        var icon = ItemDef.parse(JsonHelper.getRequired(root, "icon"));
        var items = JsonHelper.getRequiredArray(root, "items");

        List<TabMember> defs = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
          try {
            defs.add(TabMember.parse(items.get(i)));
          }
          catch (RuntimeException ex) {
            LOGGER.warn(
              "Skipped invalid entry {} of tab '{}': {}",
              i,
              id,
              ex.getMessage()
            );
          }
        }
        
        result.put(id, new TabAsset(id, icon, defs));
      }
      catch (IOException | RuntimeException ex) {
        LOGGER.error(
          "Failed to load Item Atlas tab '{}'",
          id,
          ex
        );
      }
    }
    
    return result;
  }

  /**
   * Transforms `modid:item_atlas/groups/logs.json` into `modid:logs`.
   */
  private static ResourceLocation getLogicalId (
    ResourceLocation fileId, String dir
  ) {
    var path = fileId.getPath();
    var prefix = dir + "/";

    if (!path.startsWith(prefix) || !path.endsWith(".json")) {
      throw new IllegalArgumentException("Unexpected resource path: " + fileId);
    }

    var name = path.substring(
      prefix.length(), path.length() - ".json".length()
    );

    return ResourceLocation.fromNamespaceAndPath(fileId.getNamespace(), name);
  }

  record PreparedData (
    Map<ResourceLocation, GroupAsset> groups,
    Map<ResourceLocation, TabAsset> tabs
  ) {
    PreparedData {
      groups = Collections.unmodifiableMap(new LinkedHashMap<>(groups));
      tabs = Collections.unmodifiableMap(new LinkedHashMap<>(tabs));
    }
  }
}
