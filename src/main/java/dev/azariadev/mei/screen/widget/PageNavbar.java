package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.gui.elements.Box;
import dev.azariadev.mei.gui.elements.CenteredString;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class PageNavbar extends Box {
  private int _pages;
  private int _activePageIdx;

  private @Nullable Runnable _onPrev = null;
  private @Nullable Runnable _onNext = null;

  private final Button _prevBtn;
  private final Button _nextBtn;
  private final CenteredString _pageText;
  private Rect _pageBar = Rect.EMPTY;
  private Rect _activePageBar = Rect.EMPTY;

  public PageNavbar () {
    _prevBtn = Button.builder(
      Component.literal("<"),
      btn -> {
        if (_onPrev != null) _onPrev.run();
      }
    ).build();
    _prevBtn.active = false;

    _nextBtn = Button.builder(
      Component.literal(">"),
      btn -> {
        if (_onNext != null) _onNext.run();
      }
    ).build();
    _nextBtn.active = false;

    _pageText = new CenteredString(
      Component.translatable("mei.item_atlas.page", 0, 0), 0xffffffff
    );
    _pageText.setCenterVertical(true);
  }

  public void setPrevHandler (Runnable onPrev) {
    _onPrev = onPrev;
  }

  public void setNextHandler (Runnable onNext) {
    _onNext = onNext;
  }

  public void update (int pages, int activePage) {
    _pages = pages;
    _activePageIdx = activePage;

    _prevBtn.active = pages > 1;
    _nextBtn.active = pages > 1;

    _pageText.setString(Component.translatable(
      "mei.item_atlas.page", activePage + 1, pages
    ));

    rebuildActivePageRectangle();
  }

  public void moveTo (Rect box) {
    super.moveTo(box);

    var prevBtnBox = new Rect(
      0, 0, ItemAtlas.NAVBAR_BUTTON_SIZE, ItemAtlas.NAVBAR_BUTTON_SIZE
    );

    var nextBtnBox = new Rect(
      box.width() - ItemAtlas.NAVBAR_BUTTON_SIZE,
      0,
      box.width(),
      ItemAtlas.NAVBAR_BUTTON_SIZE
    );

    _pageBar = new Rect(
      prevBtnBox.right() + 2,
      box.height() - 2,
      nextBtnBox.left() - 2,
      box.height()
    );

    _pageText.moveTo(new Rect(
      _pageBar.left(),
      0,
      _pageBar.right(),
      _pageBar.top() - 2
    ));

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
    super.render(g, mouseX, mouseY, partialTick);

    // We don't render the bars when there's only one page.
    if (_pages > 1) {
      renderInside(g, mouseX, mouseY, partialTick, (localX, localY) -> {
        GuiDraw.fill(g, _pageBar, 0x20ffffff);
        GuiDraw.fill(g, _activePageBar, 0xffffffff);
      });
    }
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return List.of(
      _prevBtn,
      _nextBtn
    );
  }

  @Override
  public List<? extends Renderable> renderables () {
    return List.of(
      _prevBtn,
      _nextBtn,
      _pageText
    );
  }
}
