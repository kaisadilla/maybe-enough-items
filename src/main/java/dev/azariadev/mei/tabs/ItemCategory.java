package dev.azariadev.mei.tabs;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ItemCategory {
  private ItemStack _icon;
  private String _name;
  private List<AtlasEntry> _entries;

  public ItemCategory (
    ItemStack _icon, String _name, List<AtlasEntry> _entries
  ) {
    this._icon = _icon;
    this._name = _name;
    this._entries = _entries;
  }

  public ItemStack getIcon () {
    return _icon.copy();
  }

  public String getName () {
    return _name;
  }

  public List<AtlasEntry> getEntries () {
    return _entries;
  }
}
