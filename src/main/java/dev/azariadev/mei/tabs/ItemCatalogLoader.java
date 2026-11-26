package dev.azariadev.mei.tabs;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.JsonHelper;
import dev.azariadev.mei.dtos.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.*;

public final class ItemCatalogLoader
  extends SimplePreparableReloadListener<ItemCatalogLoader.PreparedData>
{
  private static final String GROUPS_PATH = "item_atlas/groups";
  private static final String TABS_PATH = "item_atlas/tabs";

  private static final Logger LOGGER = LogUtils.getLogger();

  private static final ResourceLocation CATALOG_RESOURCE
    = ResourceLocation.fromNamespaceAndPath("item_atlas", "catalog.json");

  @Override
  protected PreparedData prepare (
    ResourceManager mgr, ProfilerFiller profiler
  ) {
    var groups = loadGroups(mgr);
    var tabs = loadTabs(mgr);
    var catalog = loadCatalog(mgr);

    LOGGER.info(
      "Item Atlas: loaded {} groups and {} tabs. Catalog present: {}",
      groups.size(),
      tabs.size(),
      catalog.present()
    );

    return new PreparedData(groups, tabs, catalog.present(), catalog.tabs());
  }

  @Override
  protected void apply (
    PreparedData data, ResourceManager mgr, ProfilerFiller profiler
  ) {
    ItemCatalog.apply(data);
  }

  private static Map<ResourceLocation, GroupDef> loadGroups (
    ResourceManager mgr
  ) {
    var resources = mgr.listResources(
      GROUPS_PATH,
      id -> id.getPath().startsWith(GROUPS_PATH + "/")
        && id.getPath().endsWith(".json")
    );
    Map<ResourceLocation, GroupDef> result = new LinkedHashMap<>();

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

        List<AtlasGroup.MemberDef> members = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
          try {
            members.add(AtlasGroup.MemberDef.parse(items.get(i)));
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

        result.put(id, new GroupDef(id, icon, members));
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

  private static Map<ResourceLocation, TabDef> loadTabs (ResourceManager mgr) {
    var resources = mgr.listResources(
      TABS_PATH,
      id -> id.getPath().startsWith(TABS_PATH + "/")
        && id.getPath().endsWith(".json")
    );

    Map<ResourceLocation, TabDef> result = new LinkedHashMap<>();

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

        List<EntryDef> defs = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
          try {
            defs.add(EntryDef.parse(items.get(i)));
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
        
        result.put(id, new TabDef(id, icon, defs));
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
  
  private static CatalogDef loadCatalog (ResourceManager mgr) {
    var res = mgr.getResource(CATALOG_RESOURCE);
    if (res.isEmpty()) return new CatalogDef(false, List.of());

    try {
      var root = JsonHelper.readObject(res.get());
      var tabs = JsonHelper.getRequiredArray(root, "tabs");

      List<ResourceLocation> tabIds = new ArrayList<>();

      for (int i = 0; i < tabs.size(); i++) {
        try {
          tabIds.add(JsonHelper.parseId(JsonHelper.asString(tabs.get(i))));
        }
        catch (RuntimeException ex) {
          LOGGER.warn(
            "Skipped invalid tab at catalogue index {}: {}",
            i,
            ex.getMessage()
          );
        }
      }

      return new CatalogDef(true, tabIds);
    }
    catch (IOException | RuntimeException ex) {
      LOGGER.error(
        "Failed to load Item Atlas catalogue '{}'.",
        CATALOG_RESOURCE,
        ex
      );

      return new CatalogDef(false, List.of());
    }
  }

  // #region Helpers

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
  // #endregion

  record PreparedData (
    Map<ResourceLocation, GroupDef> groups,
    Map<ResourceLocation, TabDef> tabs,
    boolean catalogPresent,
    List<ResourceLocation> catalogTabs
  ) {
    PreparedData {
      groups = Collections.unmodifiableMap(new LinkedHashMap<>(groups));
      tabs = Collections.unmodifiableMap(new LinkedHashMap<>(tabs));

      catalogTabs = List.copyOf(catalogTabs);
    }
  }
}
