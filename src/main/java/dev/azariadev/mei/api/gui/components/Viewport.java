package dev.azariadev.mei.api.gui.components;

public abstract class Viewport extends Box {
  private int _scrollX = 0;
  private int _scrollY = 0;

  //@Override
  //public void render (GuiGraphics g, RenderContext ctx) {
  //  if (hideOverflow()) GuiDraw.enableScissor(g, bounds());
//
  //  var outside = isMouseOver(ctx.localMouseX(), ctx.localMouseY());
  //  int localMouseX = outside ? Integer.MIN_VALUE : localX(ctx.screenMouseX());
  //  int localMouseY = outside ? Integer.MIN_VALUE : localY(ctx.screenMouseY());
//
  //  GuiDraw.withTranslation(
  //    g,
  //    bounds().left() - _scrollX,
  //    bounds().top() - _scrollY,
  //    () -> {
  //      for (var child : renderables()) {
  //        child.render(g, localMouseX, localMouseY, ctx.partialTick());
  //      }
  //    }
  //  );
//
  //  if (hideOverflow()) GuiDraw.disableScissor(g);
  //}

  @Override
  protected int localX (int x) {
    return super.localX(x) + _scrollX;
  }

  @Override
  protected double localX (double x) {
    return super.localX(x) + _scrollX;
  }

  @Override
  protected int localY (int y) {
    return super.localY(y) + _scrollY;
  }

  @Override
  protected double localY (double y) {
    return super.localY(y) + _scrollY;
  }

  /**
   * The width of the content inside the viewport.
   */
  public abstract int contentWidth();

  /**
   * The height of the content inside the viewport.
   */
  public abstract int contentHeight();
}
