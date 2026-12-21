package dev.azariadev.mei.mei.atlas;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.Config;
import dev.azariadev.mei.Main;
import dev.azariadev.mei.api.events.AtlasCatalogUpdateEvent;
import dev.azariadev.mei.api.events.MeiAssetsUpdateEvent;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.mei.assets.DataException;
import dev.azariadev.mei.mei.assets.MeiAssets;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.CreativeModeTabRegistry;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import net.minecraftforge.registries.ForgeRegistries;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.*;

/**
 * Contains the information that backs up what's shown in the Item Atlas.
 * Contains the registries for groups and tabs.
 */
public class AtlasCatalog {
  private static final Logger LOGGER = LogUtils.getLogger();
  private static final AtlasItem DEFAULT_TAB_ICON =
    AtlasItem.from(new ItemStack(Items.CHEST)).orElseThrow();

  private static volatile State _state = State.empty();

  private AtlasCatalog () {}

  public static void registerMeiEvents () {
    Main.EVENT_BUS.addListener(AtlasCatalog::onAssetsUpdated);
  }

  public static void rebuild () {
    LOGGER.debug("Rebuilding atlas catalog.");

    var useAssetTabs = Config.useAssetTabs();
    var overrideCreativeTabs = Config.overrideCreativeTabs();

    Map<ResourceLocation, AtlasGroup> groups = useAssetTabs
      ? buildGroups()
      : Map.of();

    var tabs = useAssetTabs
      ? buildTabsFromAssets(groups)
      : buildTabsFromCreativeInventory();

    var restTab = createRestTab(tabs);

    // override-creative-tabs is ignored if we aren't using asset tabs.
    if (useAssetTabs && overrideCreativeTabs) {
      // TODO: Call to a method that does this.
    }

    synchronized (AtlasCatalog.class) {
      _state = new State(
        true,
        _state.registeredItems(),
        immutableOrderedMap(groups),
        List.copyOf(tabs),
        restTab
      );
    }

    Main.EVENT_BUS.post(new AtlasCatalogUpdateEvent());
  }

  /**
   * Returns the tabs defined to be displayed in the Item Atlas.
   * @param includeRest If true, appends a tab with the remaining items at the
   *                    end.
   */
  public static List<AtlasTab> getTabs (boolean includeRest) {
    var state = _state;

    if (!includeRest) return state.tabs();

    List<AtlasTab> res = new ArrayList<>(state.tabs());
    if (state.restTab != null) res.add(state.restTab);

    return res.stream().filter(t -> t.entries().size() > 0).toList();
  }

  /**
   * Updates content that rely on tags with the current definition of these
   * tags.
   */
  private static void initAndUpdateTags () {
    LOGGER.debug("Updating tag expansion in groups.");

    // We use the tags updated event as the first rebuild. TODO: This feels hacky.
    if (!_state.initialized) rebuild();

    var assets = MeiAssets.groups();

    for (var kv : _state.groups().entrySet()) {
      var asset = assets.get(kv.getKey());
      if (asset == null) {
        LOGGER.error("Cannot find asset for group '{}'", kv.getKey());
        continue;
      }

      kv.getValue().rebuildItemArray(asset.members());
    }
  }

  /**
   * Discard the catalog and replaces it with an empty one.
   */
  private static void reset () {
    _state = State.empty();
  }

  /**
   * Builds and returns an array of tabs based on the tabs in the creative
   * inventory.
   */
  private static List<AtlasTab> buildTabsFromCreativeInventory () {
    var mc = Minecraft.getInstance();

    // Creative tabs depend on the current world, feature flags and the player's
    // op status.
    if (mc.player == null || mc.level == null) return List.of();

    var isOp = mc.player.canUseGameMasterBlocks()
      && mc.options.operatorItemsTab().get();

    // Build the creative inventory so we can read it.
    CreativeModeTabs.tryRebuildTabContents(
      mc.level.enabledFeatures(), isOp, mc.level.registryAccess()
    );

    List<AtlasTab> result = new ArrayList<>();

    for (var tab : CreativeModeTabRegistry.getSortedCreativeModeTabs()) {
      // This tab isn't actually shown in the creative inventory.
      if (!tab.shouldDisplay()) continue;

      var creativeIcon = tab.getIconItem();

      var name = P.unstyled(tab.getDisplayName());
      var icon = creativeIcon == null
        ? DEFAULT_TAB_ICON
        : AtlasItem.from(creativeIcon).orElse(DEFAULT_TAB_ICON);

      List<AtlasEntry> entries = new ArrayList<>();

      for (var stack : tab.getDisplayItems()) {
        var itemOpt = AtlasItem.from(stack);
        if (itemOpt.isEmpty()) continue;

        var item = itemOpt.orElseThrow();

        entries.add(new AtlasEntry.Item(item));
      }

      result.add(new AtlasTab(name, icon, entries));
    }

    return result;
  }

  /**
   * Builds AtlasGroups from the groups that exist in assets. Returns a Map that
   * stores each group keyed by their id.
   */
  private static Map<ResourceLocation, AtlasGroup> buildGroups () {
    var groupAssets = MeiAssets.groups();

    Map<ResourceLocation, AtlasGroup> groups = new LinkedHashMap<>();

    for (var kv : groupAssets.entrySet()) {
      var asset = kv.getValue();
      try {
        var g = AtlasGroup.from(asset);

        if (g.items().isEmpty()) {
          LOGGER.warn("Skipped group '{}' because it's empty", asset.id());
        }
        else {
          groups.put(kv.getKey(), g);
        }
      }
      catch (DataException ex) {
        LOGGER.warn("Skipped group '{}': invalid icon.", asset.id());
      }
    }

    return groups;
  }

  /**
   * Builds and returns an array of tabs built from the tabs defined in assets.
   * @param groups The map that matches ids to atlas groups.
   */
  private static List<AtlasTab> buildTabsFromAssets (
    Map<ResourceLocation, AtlasGroup> groups
  ) {
    var tabAssets = MeiAssets.tabs();

    // TODO: Check if config defines a specific tab list.

    List<AtlasTab> tabs = new ArrayList<>();

    for (var kv : tabAssets.entrySet()) {
      var key = kv.getKey();
      var asset = kv.getValue();

      try {
        var tab = AtlasTab.from(
          Component.translatable(key.toLanguageKey("mei.tab")), asset, groups
        );
        tabs.add(tab);
      }
      catch (DataException ex) {
        LOGGER.warn("Skipped tab '{}': invalid icon.", asset.id());
      }
    }

    return tabs;
  }

  /**
   * Creates a tab containing every item in the registry that isn't present in
   * any of the tabs.
   * @param tabs The tabs that already exist.
   */
  private static AtlasTab createRestTab (List<AtlasTab> tabs) {
    // Ids already represented somewhere in the existing tabs. This includes
    // groups.
    Set<ResourceLocation> representedItems = new HashSet<>();

    for (var tab : tabs) {
      for (var entry : tab.entries()) {
        if (entry instanceof AtlasEntry.Item it) {
          representedItems.add(it.item().getId());
        }
        else if (entry instanceof AtlasEntry.Group group) {
          for (var it : group.group().items()) {
            representedItems.add(it.getId());
          }
        }
      }
    }

    List<AtlasEntry> remaining = new ArrayList<>();

    for (var it : getRegisteredItems()) {
      if (!representedItems.contains(it.getId())) {
        remaining.add(new AtlasEntry.Item(it));
      }
    }

    @SuppressWarnings("NullAway") // TODO: why would an icon be an atlas item anyway.
    var restIcon = new AtlasItem(
      ForgeRegistries.ITEMS.getKey(Items.CHEST),
      new ItemStack(Items.CHEST)
    );

    return new AtlasTab(
      Component.translatable("mei.item_atlas.tabs.rest"),
      restIcon,
      remaining
    );
  }

  /**
   * Returns AtlasItems for all items in the registry. This list is built only
   * once.
   */
  private static List<AtlasItem> getRegisteredItems() {
    if (_state.registeredItems != null) return _state.registeredItems;

    synchronized (AtlasCatalog.class) {
      if (_state.registeredItems != null) return _state.registeredItems;

      List<AtlasItem> items = new ArrayList<>();

      for (var entry : ForgeRegistries.ITEMS.getEntries()) {
        var it = entry.getValue();
        if (it == Items.AIR) continue;

        var id = entry.getKey().location();
        items.add(new AtlasItem(id, new ItemStack(it)));
      }

      _state = new State(
        _state.initialized,
        List.copyOf(items),
        _state.groups,
        _state.tabs,
        _state.restTab
      );

      LOGGER.info("Cached {} registered items.", _state.registeredItems.size());

      return _state.registeredItems;
    }
  }

  /**
   * Copies the map given as an immutable, ordered map.
   */
  private static <T> Map<ResourceLocation, T> immutableOrderedMap(
    Map<ResourceLocation, T> src
  ) {
    return Collections.unmodifiableMap(new LinkedHashMap<>(src));
  }

  private record State (
    boolean initialized,
    /**
     * A default AtlasItem for each item in the registry.
     */
    List<AtlasItem> registeredItems,
    Map<ResourceLocation, AtlasGroup> groups,
    List<AtlasTab> tabs,
    @Nullable AtlasTab restTab
  ) {
    private static State empty() {
      return new State(false, List.of(), Map.of(), List.of(), null);
    }
  }

  private static void onAssetsUpdated (MeiAssetsUpdateEvent evt) {
    Minecraft.getInstance().execute(AtlasCatalog::rebuild);
  }

  //#region EventListeners
  @Mod.EventBusSubscriber(
    modid = Main.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.FORGE,
    value = Dist.CLIENT
  )
  public static final class ForgeEvents {
    private ForgeEvents () {}

    @SubscribeEvent
    public static void onTagsUpdated (TagsUpdatedEvent evt) {
      if (EffectiveSide.get().isServer()) return;

      Minecraft.getInstance().execute(AtlasCatalog::initAndUpdateTags);
    }

    @SubscribeEvent
    public static void onLoggingIn (ClientPlayerNetworkEvent.LoggingIn evt) {
      LOGGER.debug("Reseting catalog on world log in...");
      AtlasCatalog.reset();
    }

    @SubscribeEvent
    public static void onLoggingOut (ClientPlayerNetworkEvent.LoggingOut evt) {
      LOGGER.debug("Reseting catalog on world log out...");
      AtlasCatalog.reset();
    }
  }

  @Mod.EventBusSubscriber(
    modid = Main.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.MOD,
    value = Dist.CLIENT
  )
  public static final class ModEvents {
    private ModEvents () {}

    @SubscribeEvent
    public static void onConfigReloading (ModConfigEvent.Reloading evt) {
      if (evt.getConfig().getSpec() != Config.SPEC) return;

      Minecraft.getInstance().execute(AtlasCatalog::rebuild);
    }
  }
  //#endregion Event listeners
}
