package dev.azariadev.mei.mei.runtime;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.Main;
import dev.azariadev.mei.api.Mei;
import dev.azariadev.mei.mei.plugins.MeiPluginManager;
import dev.azariadev.mei.mei.registry.MeiRegistryImpl;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(
  modid = Main.MOD_ID,
  bus = Mod.EventBusSubscriber.Bus.FORGE,
  value = Dist.CLIENT
)
public /*static*/ class MeiReloadManager {
  private MeiReloadManager () {}

  private static final Logger LOGGER = LogUtils.getLogger();

  private static final int RECIPES_UPDATED = 1;
  private static final int TAGS_UPDATED = 2;
  private static final int ALL_UPDATED = RECIPES_UPDATED | TAGS_UPDATED;

  private static int _syncMask = 0;

  private static @Nullable RecipeManager _recipeMgr;
  private static @Nullable RegistryAccess _registryAccess;

  @SubscribeEvent
  public static void onRecipesUpdated (RecipesUpdatedEvent evt) {
    _recipeMgr = evt.getRecipeManager();

    _syncMask |= RECIPES_UPDATED;
    tryRebuildRegistry();
  }

  @SubscribeEvent
  public static void onTagsUpdated (TagsUpdatedEvent evt) {
    if (EffectiveSide.get().isServer()) return;

    _registryAccess = evt.getRegistryAccess();

    _syncMask |= TAGS_UPDATED;
    tryRebuildRegistry();
  }

  private static void tryRebuildRegistry () {
    if (_syncMask != ALL_UPDATED) return;
    if (_recipeMgr == null || _registryAccess == null) return;

    _syncMask = 0;

    rebuildRegistry(_recipeMgr, _registryAccess);
  }

  private static void rebuildRegistry (
    RecipeManager mgr, RegistryAccess access
  ) {
    LOGGER.info("Rebuilding MEI registry.");

    var registry = new MeiRegistryImpl();

    for (var plugin : MeiPluginManager.getPlugins()) {
      try {
        plugin.registerConverters(registry, access);
      }
      catch (Exception err) {
        LOGGER.error(
          "Failed to register converters for MEI plugin '{}'.",
          plugin.getClass().getName(),
          err
        );
      }
    }

    for (var plugin : MeiPluginManager.getPlugins()) {
      try {
        plugin.register(registry, access);
      }
      catch (Exception err) {
        LOGGER.error(
          "Failed to register MEI plugin '{}'.",
          plugin.getClass().getName(),
          err
        );
      }
    }

    registry.bake();

    Mei.updateRegistry(registry);
  }
}
