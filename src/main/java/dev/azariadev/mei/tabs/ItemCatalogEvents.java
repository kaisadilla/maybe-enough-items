package dev.azariadev.mei.tabs;

import dev.azariadev.mei.Main;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
  modid = Main.MOD_ID,
  bus = Mod.EventBusSubscriber.Bus.FORGE,
  value = Dist.CLIENT
)
public final class ItemCatalogEvents {
  private ItemCatalogEvents () {}

  @SubscribeEvent
  public static void onTagsUpdated (TagsUpdatedEvent evt) {
    if (evt.shouldUpdateStaticData() == false) return;

    Minecraft.getInstance().execute(ItemCatalog::refreshTags);
  }
}
