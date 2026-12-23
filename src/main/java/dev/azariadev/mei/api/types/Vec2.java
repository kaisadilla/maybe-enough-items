package dev.azariadev.mei.api.types;

public record Vec2 (
  int x,
  int y
) {
  public static final Vec2 ORIGIN = new Vec2(0, 0);

  /**
   * Returns true if this Vec2 is (0, 0).
   * @return
   */
  public boolean isOrigin () {
    return x == 0 && y == 0;
  }

  /**
   * Returns a rect with the width and height given, and with this Vec2 as its
   * topleft corner.
   */
  public Rect asTopLeft (int width, int height) {
    return new Rect(x, y, x + width, y + height);
  }

  public Vec2 translate (int x, int y) {
    return new Vec2(this.x + x, this.y + y);
  }
}