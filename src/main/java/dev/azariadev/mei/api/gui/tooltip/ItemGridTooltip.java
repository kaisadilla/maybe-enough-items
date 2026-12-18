package dev.azariadev.mei.api.gui.tooltip;

import dev.azariadev.mei.api.port.P;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record ItemGridTooltip (
  List<ItemStack> items
) implements TooltipComponent {
  public ItemGridTooltip (TagKey<Item> tag) {
    this(P.getItemsFromItemTag(tag).stream()
      .map(it -> new ItemStack(it))
      .toList()
    );
  }
}