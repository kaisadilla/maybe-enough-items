package dev.azariadev.mei.screen;

import dev.azariadev.mei.graphics.GuiDrawer;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.Helpers;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public class PageNavbarOrig {
  public enum Button {
    PREVIOUS,
    NEXT,
  }

  private static final int NAVBAR_BUTTON_SIZE = 20;

  private static final ResourceLocation TEX_BUTTONS =
    ResourceLocation.fromNamespaceAndPath("mei", "textures/gui/buttons.png");

  private Rect _prevButton = Rect.EMPTY;
  private Rect _nextButton = Rect.EMPTY;
  private Rect _pageBar = Rect.EMPTY;
  private Rect _activePageBar = Rect.EMPTY;
  private Rect _pageTextBox = Rect.EMPTY;

  private String _pageText = "Page 1 of 1";

  /**
   * True when the navbar only has one page.
   */
  private boolean _isSinglePage = false;

  public PageNavbarOrig () {
  }

  public void update (Rect box, int pageCount, int activePage) {
    _prevButton = new Rect(
      box.left(),
      box.top(),
      box.left() + NAVBAR_BUTTON_SIZE,
      box.top() + NAVBAR_BUTTON_SIZE
    );
    _nextButton = new Rect(
      box.right() - NAVBAR_BUTTON_SIZE,
      box.top(),
      box.right(),
      box.top() + NAVBAR_BUTTON_SIZE
    );
    _pageBar = new Rect(
      _prevButton.right() + 2,
      box.bottom() - 2,
      _nextButton.left() - 2,
      box.bottom()
    );
    _pageTextBox = new Rect(
      _pageBar.left(),
      box.top(),
      _pageBar.right(),
      _pageBar.top() - 2
    );

    int barLength = _pageBar.right() - _pageBar.left();

    int left = _pageBar.left()
      + (int)((double) barLength * activePage / pageCount);
    int right = _pageBar.left()
      + (int)((double) barLength * (activePage + 1) / pageCount);

    _activePageBar = new Rect(
      left, _pageBar.top(), right, _pageBar.bottom()
    );

    _isSinglePage = pageCount <= 1;

    _pageText = "Page " + (activePage + 1) + " of " + pageCount;

    if (pageCount < 2) {
      _pageBar = Rect.EMPTY;
      _activePageBar = Rect.EMPTY;
    }
  }

  public void draw (GuiDrawer g, int mouseX, int mouseY) {
    var font = Minecraft.getInstance().font;

    int prevPx = _isSinglePage ? 40
      : _prevButton.contains(mouseX, mouseY) ? 20
      : 0;

    int nextPx = _isSinglePage ? 40
      : _nextButton.contains(mouseX, mouseY) ? 20
      : 0;

    g.enableBlend();
    g.blit(
      TEX_BUTTONS,
      _prevButton.left(), _prevButton.top(),
      _prevButton.width(), _prevButton.height(),
      prevPx, 0,
      20, 20,
      256, 256
    );
    g.blit(
      TEX_BUTTONS,
      _nextButton.left(), _nextButton.top(),
      _nextButton.width(), _nextButton.height(),
      nextPx, 0,
      20, 20,
      256, 256
    );
    g.drawString(
      font, "<", _prevButton.left() + 7, _prevButton.top() + 6, 0xffffffff
    );
    g.drawString(
      font, ">", _nextButton.left() + 8, _nextButton.top() + 6, 0xffffffff
    );

    g.fill(_pageBar, 0x20ffffff);
    g.fill(_activePageBar, 0xffffffff);

    g.drawCenteredString(
      font,
      _pageText,
      _pageTextBox.centerX(),
      _pageTextBox.textVerticalCenter(font) + 2,
      0xffffffff
    );
  }

  public Optional<Button> leftClick (int px, int py) {
    if (_isSinglePage) return Optional.empty();

    if (_prevButton.contains(px, py)) {
      Helpers.playClickSound();
      return Optional.of(Button.PREVIOUS);
    }
    if (_nextButton.contains(px, py)) {
      Helpers.playClickSound();
      return Optional.of(Button.NEXT);
    }

    return Optional.empty();
  }
}
