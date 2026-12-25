package dev.azariadev.mei.api.types;

import net.minecraft.client.gui.Font;

public record Rect (
  int left,
  int top,
  int right,
  int bottom
) {
  public static final Rect EMPTY = new Rect(0, 0, 0, 0);

  public Rect clone () {
    return new Rect(left, top, right, bottom);
  }

  public int width() {
    return right - left;
  }

  public int height() {
    return bottom - top;
  }

  public int centerX() {
    return left + (width() / 2);
  }

  public int centerY() {
    return top + (height() / 2);
  }

  /**
   * Returns the Y position that puts a line of text in the font given at the
   * center of the box.
   */
  public int textVerticalCenter (Font font) {
    return top + ((height() - font.lineHeight) / 2);
  }

  public boolean isEmpty() {
    return right <= left || bottom <= top;
  }

  public boolean contains (int x, int y) {
    return x >= left && x < right && y >= top && y < bottom;
  }

  public boolean contains (double x, double y) {
    return x >= left && x < right && y >= top && y < bottom;
  }

  /**
   * Returns a new Rect that is the result of applying the padding given to
   * all sides of this Rect.
   */
  public Rect shrinkBy (int padding) {
    return new Rect(
      left + padding, top + padding, right - padding, bottom - padding
    );
  }

  public Rect shrinkBy (int left, int top, int right, int bottom) {
    return new Rect(
      this.left + left, this.top + top, this.right - right, this.bottom - bottom
    );
  }

  public Rect offsetX (int offset) {
    return new Rect(left + offset, top, right + offset, bottom);
  }

  public Rect offsetY (int offset) {
    return new Rect(left, top + offset, right, bottom + offset);
  }

  public Rect offset (int x, int y) {
    return new Rect(left + x, top + y, right + x, bottom + y);
  }

  public Rect moveLeftBy (int amount) {
    return new Rect(left + amount, top, right, bottom);
  }

  public Rect moveTopBy (int amount) {
    return new Rect(left, top + amount, right, bottom);
  }

  public Rect moveRightBy (int amount) {
    return new Rect(left, top, right + amount, bottom);
  }

  public Rect moveBottomBy (int amount) {
    return new Rect(left, top, right, bottom + amount);
  }

  public Rect translate (int x, int y) {
    return new Rect(left + x, top + y, right + x, bottom + y);
  }

  /**
   * Returns a new Rect with the same size, but with its topleft at (0, 0).
   * @return
   */
  public Rect fromZero () {
    return new Rect(0, 0, width(), height());
  }
}