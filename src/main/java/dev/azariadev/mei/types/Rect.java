package dev.azariadev.mei.types;

public record Rect (
  int left,
  int top,
  int right,
  int bottom
) {
  public static final Rect EMPTY = new Rect(0, 0, 0, 0);

  public int width() {
    return right - left;
  }

  public int height() {
    return bottom - top;
  }

  public boolean isEmpty() {
    return right <= left || bottom <= top;
  }

  public boolean contains (int x, int y) {
    return x >= left && x < right && y >= top && y < bottom;
  }
}