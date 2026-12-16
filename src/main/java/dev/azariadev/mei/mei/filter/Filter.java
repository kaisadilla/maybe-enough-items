package dev.azariadev.mei.mei.filter;

import dev.azariadev.mei.api.exceptions.UnreachableError;
import dev.azariadev.mei.mei.atlas.AtlasEntry;
import dev.azariadev.mei.mei.atlas.AtlasItem;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Filter {
  private List<Query> _queries;

  public Filter (String raw) {
    var tokens = tokenize(raw);
    _queries = parse(tokens);
  }

  public List<Query> queries () {
    return _queries;
  }

  /**
   * Returns true if the item given matches this filter.
   * @param item The item to match.
   */
  public boolean match (AtlasItem item) {
    for (var query : _queries) {
      var content = query.content().toLowerCase(Locale.ROOT);

      var matches = switch (query.kind()) {
        case TEXT -> {
          var name = item.getStack().getHoverName().getString()
            .toLowerCase(Locale.ROOT);

          yield name.contains(content);
        }
        case NAMESPACE -> {
          var ns = item.getId().getNamespace();

          yield ns.contains(content);
        }
        case TAG -> {
          var stack = item.getStack();

          var matchesItemTag = stack.getTags()
            .map(TagKey::location)
            .anyMatch(id -> id.toString().contains(content));

          if (matchesItemTag) yield true;

          // Yields true if the block this item represents has the tag given.
          yield stack.getItem() instanceof BlockItem block
            && block.getBlock().defaultBlockState().getTags()
            .map(TagKey::location)
            .anyMatch(id -> id.toString().contains(content));
        }
        case TOOLTIP -> {
          Minecraft mc = Minecraft.getInstance();
          yield item.getStack()
            .getTooltipLines(mc.player, TooltipFlag.NORMAL)
            .stream()
            .skip(1) // Skip the first line, which we expect to be the one that contains the item's name.
            .map(Component::getString)
            .anyMatch(str -> str.toLowerCase(Locale.ROOT).contains(content));
        }
        case COLOR -> {
          yield false;
        }
        case ID -> {
          yield item.getId().toString().toLowerCase(Locale.ROOT).contains(content);
        }
      };

      if (query.isNegated() ? matches : !matches) return false;
    }

    return true;
  }

  /**
   * Returns true if at least one entry in the list given matches this filter.
   */
  public boolean anyMatch (List<AtlasEntry> entries) {
    for (var entry : entries) {
      if (entry instanceof AtlasEntry.Item it) {
        if (match(it.item())) return true;
      }
      else if (entry instanceof AtlasEntry.Group group) {
        for (var it : group.group().items()) {
          if (match(it)) return true;
        }
      }
      else throw new UnreachableError(AtlasEntry.class);
    }

    return false;
  }

  public boolean anyMatchIt (List<AtlasItem> items) {
    for (var it : items) {
      if (match(it)) return true;
    }

    return false;
  }

  /**
   * Given a list of tokens, transforms it into a list of queries.
   */
  private static List<Query> parse (List<Token> tokens) {
    if (tokens.isEmpty()) return List.of();

    List<Query> queries = new ArrayList<>();

    for (var tok : tokens) {
      boolean isNegated = false;
      String body = tok.content();

      if (body.startsWith("-") && body.length() > 1) {
        isNegated = true;
        body = body.substring(1);
      }

      Query.Kind kind = switch (body.charAt(0)) {
        case '@' -> Query.Kind.NAMESPACE;
        case '#' -> Query.Kind.TAG;
        case '$' -> Query.Kind.TOOLTIP;
        case '^' -> Query.Kind.COLOR;
        case '&' -> Query.Kind.ID;
        default -> Query.Kind.TEXT;
      };

      if (kind != Query.Kind.TEXT) {
        body = body.substring(1);
      }

      // Remove the quotes surrounding the query. If the query is just " or "",
      // ignore it.
      if (body.equals("\"") || body.equals("\"\"")) continue;
      // We strip the opening and closing quotes. We strip the opening quote
      // even if it's not paired.
      if (body.startsWith("\"")) {
        body = body.substring(1);
      }
      if (body.endsWith("\"") && body.charAt(body.length() - 2) != '\\') {
        body = body.substring(0, body.length() - 1);
      }

      // Remove '\' used to escape characters.
      body = unescapeString(body);

      if (body.isEmpty()) continue;

      queries.add(new Query(kind, body, isNegated, tok.start(), tok.end()));
    }

    System.out.println("Queries:");
    System.out.println(queries);
    return List.copyOf(queries);
  }

  // TODO: Actually the tokenizer should be the one unescaping characters.
  // We don't even need a parser as what we call "Query" are just tokens.
  /**
   * Given a content as a raw string, divides it into tokens.
   */
  private static List<Token> tokenize (String raw) {
    List<Token> tokens = new ArrayList<>();

    StringBuilder current = new StringBuilder();
    boolean inQuotes = false;

    int start = 0;
    for (int i = 0; i < raw.length(); i++) {
      var c = raw.charAt(i);

      // If we get a \, consider it escaping the next character.
      if (c == '\\' && i + 1 < raw.length()) {
        i += 1;
        current.append(raw.charAt(i));
        continue;
      }

      // " opens or closes a quote area.
      if (c == '"') {
        inQuotes = !inQuotes;
        current.append(c);
        continue;
      }

      // If we aren't in a quote area, a whitespace ends the token.
      if (Character.isWhitespace(c) && !inQuotes) {
        if (!current.isEmpty()) {
          tokens.add(new Token(current.toString(), start, i));
          current.setLength(0);
        }
        start = i + 1;

        continue;
      }

      current.append(c);
    }

    if (!current.isEmpty()) {
      tokens.add(new Token(current.toString(), start, raw.length()));
    }

    return tokens;
  }

  private static String unescapeString (String input) {
    StringBuilder out = new StringBuilder(input.length());

    for (int i = 0; i < input.length(); i++) {
      char c = input.charAt(i);

      if (c == '\\' && i + 1 < input.length()) {
        i += 1;
        out.append(input.charAt(i));
      }
      else {
        out.append(c);
      }
    }

    return out.toString();
  }
}
