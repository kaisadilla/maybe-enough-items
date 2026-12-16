package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.components.Box;
import dev.azariadev.mei.api.gui.components.Button;
import dev.azariadev.mei.api.gui.components.CenteredString;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.types.Rect;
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
  private final PageNavbarLine _pageLine;

  public PageNavbar () {
    _prevBtn = new Button(
      Component.literal("<"),
      btn -> {
        if (_onPrev != null) _onPrev.run();
      }
    );
    _prevBtn.active = false;

    _nextBtn = new Button(
      Component.literal(">"),
      btn -> {
        if (_onNext != null) _onNext.run();
      }
    );
    _nextBtn.active = false;

    _pageText = new CenteredString(
      Component.translatable("mei.item_atlas.page", 0, 0), 0xffffffff
    );
    _pageText.setCenterVertical(true);

    _pageLine = new PageNavbarLine();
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

    _pageLine.update(pages, activePage);
  }

  public void moveTo (Rect box) {
    super.moveTo(box);

    var prevBtnBounds = new Rect(
      0, 0, ItemAtlas.NAVBAR_BUTTON_SIZE, ItemAtlas.NAVBAR_BUTTON_SIZE
    );

    var nextBtnBounds = new Rect(
      box.width() - ItemAtlas.NAVBAR_BUTTON_SIZE,
      0,
      box.width(),
      ItemAtlas.NAVBAR_BUTTON_SIZE
    );

    var pageLineBounds = new Rect(
      prevBtnBounds.right() + 2,
      box.height() - 2,
      nextBtnBounds.left() - 2,
      box.height()
    );

    _prevBtn.moveTo(prevBtnBounds);
    _nextBtn.moveTo(nextBtnBounds);

    _pageText.moveTo(new Rect(
      pageLineBounds.left(),
      0,
      pageLineBounds.right(),
      box.height()
    ));

    _pageLine.moveTo(pageLineBounds);
  }

  @Override
  public List<? extends Renderable> renderables () {
    return List.of(_prevBtn, _nextBtn, _pageText, _pageLine);
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return List.of(_prevBtn, _nextBtn);
  }
}
