package dev.azariadev.mei.api.gui.components;

public interface Updater {
  /**
   * A function called each frame.
   * @param deltaTime The time since the last frame, in seconds.
   */
  void update(double deltaTime);
}
