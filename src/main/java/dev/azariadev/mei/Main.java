package dev.azariadev.mei;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.gui.tooltip.ClientItemGridTooltip;
import dev.azariadev.mei.api.gui.tooltip.ItemGridTooltip;
import dev.azariadev.mei.mei.assets.MeiAssetLoader;
import dev.azariadev.mei.mei.atlas.AtlasCatalog;
import dev.azariadev.mei.mei.plugins.MeiPluginManager;
import dev.azariadev.mei.mei.screen.MeiOverlay;
import dev.azariadev.mei.plugins.vanilla.VanillaPlugin;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.BusBuilder;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Main.MOD_ID)
public class Main {
  public static final String MOD_ID = "mei";

  private static final Logger LOGGER = LogUtils.getLogger();

  public static final IEventBus EVENT_BUS = BusBuilder.builder().build();

  public Main (FMLJavaModLoadingContext ctx) {
    IEventBus unusedModEventBus = ctx.getModEventBus();

    AtlasCatalog.registerMeiEvents();
    MeiOverlay.registerMeiEvents();

    MinecraftForge.EVENT_BUS.register(this);

    ctx.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
  }

  @Mod.EventBusSubscriber(
    modid = MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.MOD,
    value = Dist.CLIENT
  )
  public static class ClientModEvents {
    @SubscribeEvent
    public static void onClientSetup (FMLClientSetupEvent evt) {
      MeiPluginManager.registerPlugin(new VanillaPlugin());
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners (
      RegisterClientReloadListenersEvent evt
    ) {
      LOGGER.debug("Registering reload listeners.");

      evt.registerReloadListener(new MeiAssetLoader());
    }

    @SubscribeEvent
    public static void onRegisterTooltipFactories (
      RegisterClientTooltipComponentFactoriesEvent evt
    ) {
      evt.register(ItemGridTooltip.class, ClientItemGridTooltip::new);
    }
  }
}
