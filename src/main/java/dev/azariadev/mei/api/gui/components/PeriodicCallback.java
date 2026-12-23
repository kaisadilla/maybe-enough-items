package dev.azariadev.mei.api.gui.components;

/**
 * A component that simply executes the callback given periodically.
 */
public class PeriodicCallback implements Updater {
  private final double _periodInSeconds;
  private final Runnable _callback;

  private double _elapsed;

  public PeriodicCallback (double periodInSeconds, Runnable callback) {
    _periodInSeconds = periodInSeconds;
    _callback = callback;
  }

  @Override
  public void update (double deltaTime) {
    if (deltaTime <= 0 || !Double.isFinite(deltaTime)) return;

    _elapsed += deltaTime;

    while (_elapsed >= _periodInSeconds) {
      _elapsed -= _periodInSeconds;
      _callback.run();
    }
  }
}
