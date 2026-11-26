package dev.azariadev.mei.tabs;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.Main;
import dev.azariadev.mei.dtos.DataException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.*;

/**
 * Contains the information that backs up what's shown in the Item Atlas.
 * Contains the registries for groups and tabs.
 */
@Mod.EventBusSubscriber(
  modid = Main.MOD_ID,
  bus = Mod.EventBusSubscriber.Bus.MOD,
  value = Dist.CLIENT
)
public class ItemCatalog {
  private static final Logger LOGGER = LogUtils.getLogger();

  /**
   * The id used for the artificial "Rest" tab.
   */
  private static final ResourceLocation REST_ID
    = ResourceLocation.fromNamespaceAndPath("item_atlas", "rest");

  /**
   * A default AtlasItem for each item in the registry.
   */
  private static volatile List<AtlasItem> _registeredItems;

  private static volatile State _state = State.empty();

  private ItemCatalog() {}

  /**
   * Returns the tabs defined to be displayed in the Item Atlas.
   * @param includeRest If true, appends a tab with the remaining items at the
   *                    end.
   * @return
   */
  public static List<AtlasTab> getTabs (boolean includeRest) {
    var state = _state;

    if (includeRest == false) return state.tabs();

    List<AtlasTab> res = new ArrayList<>(state.tabs());
    res.add(state.restTab());

    return List.copyOf(res);
  }

  @SubscribeEvent
  public static void onRegisterReloadListeners (
    RegisterClientReloadListenersEvent evt
  ) {
    evt.registerReloadListener(new ItemCatalogLoader());
  }

  static void apply (ItemCatalogLoader.PreparedData data) {
    Map<ResourceLocation, AtlasGroup> groups = new LinkedHashMap<>();
    Map<ResourceLocation, AtlasTab> registeredTabs = new LinkedHashMap<>();

    // 1. Build the group registry.
    for (var def : data.groups().values()) {
      try {
        var group = AtlasGroup.from(def);
        group.updateItems();

        groups.put(def.id(), group);
      } catch (DataException e) {
        LOGGER.warn("Skipped group '{}': invalid icon.", def.id());
      }
    }

    // 2. Build the tab registry.
    for (var def : data.tabs().values()) {
      if (def.id().equals(REST_ID)) {
        LOGGER.warn("Skipped tab '{}' as this is a reserved name", REST_ID);
        continue;
      }

      try {
        var tab = AtlasTab.from(def, groups);
        registeredTabs.put(def.id(), tab);
      }
      catch (DataException e) {
        LOGGER.warn("Skipped tab '{}': invalid icon.", def.id());
      }
    }

    // 3. Determine the tabs that will be displayed.
    List<AtlasTab> shownTabs = new ArrayList<>();

    if (data.catalogPresent()) {
      for (var id : data.catalogTabs()) {
        var tab = registeredTabs.get(id);

        if (tab == null) {
          LOGGER.warn("Catalog references unknown tab '{}'.", id);
          continue;
        }

        shownTabs.add(tab);
      }
    }
    else {
      shownTabs.addAll(registeredTabs.values());
    }

    // 4. Build the 'rest' tab.
    var restTab = createRestTab(shownTabs);

    _state = new State(
      immutableOrderedMap(groups),
      immutableOrderedMap(registeredTabs),
      List.copyOf(shownTabs),
      restTab
    );

    LOGGER.info(
      "Loaded Item Atlas: {} groups, {} tabs, {} shown tabs, {} remaining items.",
      groups.size(),
      registeredTabs.size(),
      shownTabs.size(),
      restTab.getEntries().size()
    );
  }

  static void refreshTags() {
    var curr = _state;

    if (curr.registeredGroups().isEmpty()) return;

    for (var group : curr.registeredGroups().values()) {
      group.updateItems();
    }

    var restTab = createRestTab(curr.tabs());

    _state = new State(
      curr.registeredGroups(),
      curr.registeredTabs(),
      curr.tabs(),
      restTab
    );

    LOGGER.debug("Refreshed Item Atlas groups after tag updates.");
  }

  private static AtlasTab createRestTab (List<AtlasTab> tabs) {
    // Ids already represented somewhere in the existing tabs. This includes
    // groups.
    Set<ResourceLocation> representedItems = new HashSet<>();

    for (var tab : tabs) {
      for (var entry : tab.getEntries()) {
        if (entry instanceof AtlasEntry.Item it) {
          representedItems.add(it.item().getId());
        }
        else if (entry instanceof AtlasEntry.Group group) {
          for (var it : group.group().getItems()) {
            representedItems.add(it.getId());
          }
        }
      }
    }

    List<AtlasEntry> remaining = new ArrayList<>();

    for (var it : getRegisteredItems()) {
      if (representedItems.contains(it.getId()) == false) {
        remaining.add(new AtlasEntry.Item(it));
      }
    }

    var restIcon = new AtlasItem(
      ForgeRegistries.ITEMS.getKey(Items.CHEST),
      Items.CHEST,
      new ItemStack(Items.CHEST)
    );

    return new AtlasTab(REST_ID, restIcon, remaining);
  }

  /**
   * Returns AtlasItems for all items in the registry. This list is built only
   * once.
   */
  private static List<AtlasItem> getRegisteredItems() {
    if (_registeredItems != null) return _registeredItems;

    synchronized (ItemCatalog.class) {
      if (_registeredItems != null) return _registeredItems;

      List<AtlasItem> items = new ArrayList<>();

      for (var entry : ForgeRegistries.ITEMS.getEntries()) {
        var it = entry.getValue();
        if (it == Items.AIR) continue;

        var id = entry.getKey().location();
        items.add(new AtlasItem(id, it, new ItemStack(it)));
      }

      _registeredItems = List.copyOf(items);
      LOGGER.info("Cached {} registered items.", _registeredItems.size());

      return _registeredItems;
    }
  }

  private static <T> Map<ResourceLocation, T> immutableOrderedMap(
    Map<ResourceLocation, T> src
  ) {
    return Collections.unmodifiableMap(new LinkedHashMap<>(src));
  }

  private record State (
    Map<ResourceLocation, AtlasGroup> registeredGroups,
    Map<ResourceLocation, AtlasTab> registeredTabs,
    List<AtlasTab> tabs,
    AtlasTab restTab
  ) {
    private static State empty() {
      return new State(Map.of(), Map.of(), List.of(), null);
    }
  }
}
