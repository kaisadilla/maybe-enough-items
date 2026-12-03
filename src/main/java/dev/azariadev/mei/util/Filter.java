package dev.azariadev.mei.util;

import dev.azariadev.mei.atlas.AtlasEntry;

import java.util.ArrayList;
import java.util.List;

public class Filter {
  private enum QueryKind {
    TEXT, // text
    NAMESPACE, // @regions_unexplored
    TAG, // #minecraft:log
    TOOLTIP, // $grout
    COLOR, // ^red
    ID, // &tconstruct:seared_bricks
  }

  private record Query (
    /**
     * The kind of query this is.
     */
    QueryKind kind,
    /**
     * The contents of the query.
     */
    String query,
    /**
     * If true, it filters out anything that matches it.
     */
    boolean isNegated
  ) {}

  private List<Query> _queries;

  public Filter (String raw) {
    var tokens = tokenize(raw);
    _queries = parse(tokens);
  }

  /**
   * Given a list of atlas entries, returns a new list that contains only
   * entries that pass this filter.
   */
  public List<AtlasEntry> apply (List<AtlasEntry> entries) {
    List<AtlasEntry> filtered = new ArrayList<>();

    for (var entry : entries) {
      for (var query : _queries) {
        //var isMatch = switch (query.kind) {
        //  case TEXT -> {
        //  }
        //  case NAMESPACE -> {
        //  }
        //  case TAG -> {
        //  }
        //  case TOOLTIP -> {
        //  }
        //  case COLOR -> {
        //  }
        //  case ID -> {
        //  }
        //};
      }
    }

    return filtered;
  }

  /**
   * Given a list of tokens, transforms it into a list of queries.
   */
  private static List<Query> parse (List<String> tokens) {
    if (tokens.isEmpty()) return List.of();

    List<Query> queries = new ArrayList<>();

    for (var tok : tokens) {
      boolean isNegated = false;
      String body = tok;

      if (body.startsWith("-") && body.length() > 1) {
        isNegated = true;
        body = body.substring(1);
      }

      QueryKind kind = switch (body.charAt(0)) {
        case '@' -> QueryKind.NAMESPACE;
        case '#' -> QueryKind.TAG;
        case '$' -> QueryKind.TOOLTIP;
        case '^' -> QueryKind.COLOR;
        case '&' -> QueryKind.ID;
        default -> QueryKind.TEXT;
      };

      if (kind != QueryKind.TEXT) {
        body = body.substring(1);
      }

      if (body.isEmpty()) continue;

      queries.add(new Query(kind, body, isNegated));
    }

    return queries;
  }

  /**
   * Given a query as a raw string, divides it into tokens.
   */
  private static List<String> tokenize (String raw) {
    List<String> tokens = new ArrayList<>();

    StringBuilder current = new StringBuilder();
    boolean inQuotes = false;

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
          tokens.add(current.toString());
          current.setLength(0);
        }

        continue;
      }

      current.append(c);
    }

    if (!current.isEmpty()) {
      tokens.add(current.toString());
    }

    return tokens;
  }
}
