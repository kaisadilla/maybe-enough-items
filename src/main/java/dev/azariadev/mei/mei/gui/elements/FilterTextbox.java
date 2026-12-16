package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.components.Textbox;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.filter.Filter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class FilterTextbox extends Textbox {
  private Filter _filter = new Filter("");

  private @Nullable Consumer<Filter> _onFilterChange = null;

  public FilterTextbox (Rect box, Font font, Component message) {
    super(box, font, message);

    setFormatter(this::format);
    super.setResponder(this::onTextChanged);
  }

  public void setFilterChangeHandler (
    @Nullable Consumer<Filter> onFilterChange
  ) {
    _onFilterChange = onFilterChange;
  }

  private void onTextChanged (String text) {
    _filter = new Filter(text);
    if (_onFilterChange != null) _onFilterChange.accept(_filter);
  }

  private FormattedCharSequence format (String text, int offset) {
    if (text.isEmpty()) return FormattedCharSequence.EMPTY;

    int lastChar = offset + text.length(); // "text" only contains the visible portion of the text.
    int cursor = offset;

    List<FormattedCharSequence> parts = new ArrayList<>();

    for (var query : _filter.queries()) {
      // If the content isn't visible, ignore it.
      if (query.end() <= cursor) continue;
      if (query.start() >= lastChar) continue;

      int start = Math.max(cursor, query.start());
      int end = Math.min(lastChar, query.end());

      // Draw unformatted text precending this content.
      if (cursor < start) {
        parts.add(FormattedCharSequence.forward(
          text.substring(cursor - offset, start - offset),
          Style.EMPTY
        ));
      }

      // If the content is negated and its first character is visible, paint that
      // first character red.
      if (query.isNegated() && start == query.start()) {
        parts.add(FormattedCharSequence.forward(
          text.substring(start - offset, start + 1 - offset),
          Style.EMPTY.withColor(ChatFormatting.RED)
        ));

        start += 1;
      }

      // Draw the content.
      parts.add(FormattedCharSequence.forward(
        text.substring(start - offset, end - offset),
        switch (query.kind()) {
          case TEXT -> Style.EMPTY;
          case NAMESPACE -> Style.EMPTY.withColor(ChatFormatting.BLUE);
          case TAG -> Style.EMPTY.withColor(ChatFormatting.GOLD);
          case TOOLTIP -> Style.EMPTY
            .withItalic(true)
            .withColor(ChatFormatting.LIGHT_PURPLE);
          case COLOR -> Style.EMPTY.withColor(ChatFormatting.GREEN);
          case ID -> Style.EMPTY.withColor(ChatFormatting.AQUA);
        }
      ));

      cursor = end;
    }

    // Draw any unformatted text that may be after the last content.
    if (cursor < lastChar) {
      parts.add(FormattedCharSequence.forward(
        text.substring(cursor - offset),
        Style.EMPTY
      ));
    }

    return FormattedCharSequence.composite(parts);
  }
}
