package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.RenderContext;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.gui.components.VisualElement;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.GuiGraphics;

public class PageNavbarLine extends VisualElement {
  private int _pages;
  private int _activePageIdx;
  private boolean _renderWithoutPages = false;

  private Renderable _activePageLine;

  public PageNavbarLine () {
    _pages = 0;
    _activePageIdx = 0;

    _activePageLine = Renderable.EMPTY;
  }

  public PageNavbarLine (int pages, int activePageIdx) {
    _pages = pages;
    _activePageIdx = activePageIdx;

    _activePageLine = buildActivePageRenderable();
  }

  /**
   * If set to true, the line will be rendered even when there's only one page.
   * @param val
   */
  public void setRenderWithoutPages (boolean val) {
    _renderWithoutPages = val;
  }

  @Override
  public void render (GuiGraphics g, RenderContext ctx) {
    if (!_renderWithoutPages && _pages < 2) return;

    GuiDraw.fill(g, bounds(), 0x20ffffff);
    _activePageLine.render(g, ctx);
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    _activePageLine = buildActivePageRenderable();
  }

  public void update (int pages, int activePageIdx) {
    _pages = pages;
    _activePageIdx = activePageIdx;

    _activePageLine = buildActivePageRenderable();
  }

  private Renderable buildActivePageRenderable () {
    int barLength = bounds().right() - bounds().left();

    int left = bounds().left()
      + (int)((double) barLength * _activePageIdx / _pages);
    int right = bounds().left()
      + (int)((double) barLength * (_activePageIdx + 1) / _pages);

    var activePageBarBounds = new Rect(
      left, bounds().top(), right, bounds().bottom()
    );

    return (g, ctx) -> {
      if (_pages < 2) return;

      GuiDraw.fill(g, activePageBarBounds, 0xffffffff);
    };
  }
}
