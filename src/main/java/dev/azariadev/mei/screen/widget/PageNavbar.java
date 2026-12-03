package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;

import java.util.List;

public class PageNavbar
  extends AbstractContainerEventHandler
  implements Renderable
{
  public static final int NAVBAR_BUTTON_SIZE = 20;

  private Rect _box = Rect.EMPTY;

  private int _pages;
  private int _activePageIdx;

  private final Button _prevBtn;
  private final Button _nextBtn;
  private Rect _pageBar = Rect.EMPTY;
  private Rect _activePageBar = Rect.EMPTY;
  private Rect _pageTextBox = Rect.EMPTY;

  private Component _pageText;

  public PageNavbar (Runnable onPrev, Runnable onNext) {
    _prevBtn = Button.builder(
      Component.literal("<"),
      btn -> onPrev.run()
    ).build();
    _prevBtn.active = false;

    _nextBtn = Button.builder(
      Component.literal(">"),
      btn -> onNext.run()
    ).build();
    _nextBtn.active = false;

    _pageText = Component.translatable("mei.item_atlas.page", 0, 0);
  }

  public void update (int pages, int activePage) {
    _pages = pages;
    _activePageIdx = activePage;

    _prevBtn.active = pages > 1;
    _nextBtn.active = pages > 1;

    _pageText = Component.translatable(
      "mei.item_atlas.page", activePage + 1, pages
    );

    rebuildActivePageRectangle();
  }

  public void moveTo (Rect box) {
    _box = box;

    var prevBtnBox = new Rect(
      box.left(),
      box.top(),
      box.left() + NAVBAR_BUTTON_SIZE,
      box.top() + NAVBAR_BUTTON_SIZE
    );

    var nextBtnBox = new Rect(
      box.right() - NAVBAR_BUTTON_SIZE,
      box.top(),
      box.right(),
      box.top() + NAVBAR_BUTTON_SIZE
    );

    _pageBar = new Rect(
      prevBtnBox.right() + 2,
      box.bottom() - 2,
      nextBtnBox.left() - 2,
      box.bottom()
    );

    _pageTextBox = new Rect(
      _pageBar.left(),
      box.top(),
      _pageBar.right(),
      _pageBar.top() - 2
    );

    rebuildActivePageRectangle();

    _prevBtn.setX(prevBtnBox.left());
    _prevBtn.setY(prevBtnBox.top());
    _prevBtn.setWidth(prevBtnBox.width());
    _prevBtn.setHeight(prevBtnBox.height());
    _nextBtn.setX(nextBtnBox.left());
    _nextBtn.setY(nextBtnBox.top());
    _nextBtn.setWidth(nextBtnBox.width());
    _nextBtn.setHeight(nextBtnBox.height());
  }

  private void rebuildActivePageRectangle () {
    int barLength = _pageBar.right() - _pageBar.left();

    int left = _pageBar.left()
      + (int)((double) barLength * _activePageIdx / _pages);
    int right = _pageBar.left()
      + (int)((double) barLength * (_activePageIdx + 1) / _pages);

    _activePageBar = new Rect(
      left, _pageBar.top(), right, _pageBar.bottom()
    );
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    var font = Minecraft.getInstance().font;

    _prevBtn.render(g, mouseX, mouseY, partialTick);
    _nextBtn.render(g, mouseX, mouseY, partialTick);

    // We don't render the bars when there's only one page.
    if (_pages > 1) {
      GuiDraw.fill(g, _pageBar, 0x20ffffff);
      GuiDraw.fill(g, _activePageBar, 0xffffffff);
    }

    g.drawCenteredString(
      font,
      _pageText,
      _pageTextBox.centerX(),
      _pageTextBox.textVerticalCenter(font) + 2,
      0xffffffff
    );
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return List.of(
      _prevBtn,
      _nextBtn
    );
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return _box.contains((int)x, (int)y);
  }
}
