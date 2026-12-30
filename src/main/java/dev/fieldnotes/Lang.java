package dev.fieldnotes;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Display-only translation. Files live in /i18n/&lt;language&gt;/ and anything missing stays
 * English, so saved IDs and the generated catalog are never affected.
 */
public final class Lang {
  private Lang() {}

  private record Table(
      Map<String, String> ui,
      Map<String, String> templates,
      Map<String, List<String[]>> names,
      Map<String, String[]> jokes) {}

  private static final Map<String, Table> TABLES = new ConcurrentHashMap<>();

  public static String code() {
    var mc = Minecraft.getInstance();
    return mc == null || mc.getLanguageManager() == null
        ? "en_us"
        : mc.getLanguageManager().getSelected();
  }

  private static List<String[]> rows(String code, String file, int columns) {
    var out = new ArrayList<String[]>();
    var stream = Lang.class.getResourceAsStream("/i18n/" + code + "/" + file);
    if (stream == null) return out;
    try (var in = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
      for (String line; (line = in.readLine()) != null; ) {
        String[] p = line.split("\t", columns);
        if (p.length == columns) out.add(p);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return out;
  }

  private static Table table() {
    return TABLES.computeIfAbsent(
        code(),
        code -> {
          var ui = new HashMap<String, String>();
          for (var p : rows(code, "ui.tsv", 2)) ui.put(p[0], p[1]);
          var templates = new HashMap<String, String>();
          for (var p : rows(code, "templates.tsv", 2)) templates.put(p[0], p[1]);
          // Grouped by first character, longest first.
          var names = new HashMap<String, List<String[]>>();
          if (!ui.isEmpty() || !templates.isEmpty()) {
            for (var p : rows(code, "names.tsv", 2))
              names.computeIfAbsent(p[0].substring(0, 1), k -> new ArrayList<>()).add(p);
            for (var list : names.values()) list.sort((a, b) -> b[0].length() - a[0].length());
          }
          var jokes = new HashMap<String, String[]>();
          for (var p : rows(code, "jokes.tsv", 3)) jokes.put(p[0], p);
          return new Table(ui, templates, names, jokes);
        });
  }

  /** A fixed string, with {0}, {1}, ... filled in. */
  public static String ui(String english, Object... args) {
    return fill(table().ui.getOrDefault(english, english), args);
  }

  /** {English title, translated title, translated joke}, or null when not translated yet. */
  public static String[] joke(String title) {
    return table().jokes.get(title);
  }

  /** An item, block or mob name in the game's own translation. */
  public static String name(String english) {
    var list = table().names.get(english.isEmpty() ? "" : english.substring(0, 1));
    if (list != null)
      for (var p : list) if (p[0].equals(english)) return Component.translatable(p[1]).getString();
    return english;
  }

  /** Generated catalog text: translate it line by line and sentence by sentence. */
  public static String text(String english) {
    var t = table();
    if (t.templates.isEmpty()) return english;
    var out = new StringBuilder();
    for (String line : english.split("\n", -1)) {
      if (!out.isEmpty()) out.append('\n');
      String previous = null;
      boolean translated = false;
      for (String sentence : line.split("(?<=[.!?])\\s+")) {
        String result = sentence(t, sentence);
        boolean hit = !result.equals(sentence);
        if (previous != null && !(hit && translated)) out.append(' ');
        out.append(result);
        previous = result;
        translated = hit;
      }
    }
    return out.toString();
  }

  private static String sentence(Table t, String s) {
    String exact = t.templates.get(s);
    if (exact != null && !exact.contains("{0}")) return exact;
    var args = new ArrayList<String>();
    var found = new ArrayList<String>();
    var key = new StringBuilder();
    int n = s.length();
    for (int i = 0; i < n; ) {
      char c = s.charAt(i);
      if (i == 0 || !letter(s.charAt(i - 1))) {
        String match = null;
        var list = t.names.get(s.substring(i, i + 1));
        if (list != null)
          for (var p : list)
            if (s.startsWith(p[0], i)
                && (i + p[0].length() == n || !letter(s.charAt(i + p[0].length())))) {
              match = p[0];
              args.add(Component.translatable(p[1]).getString());
              break;
            }
        if (match == null && digit(c)) {
          int end = i + 1;
          while (end < n && (digit(s.charAt(end)) || s.charAt(end) == ',')) end++;
          if (end + 1 < n && s.charAt(end) == '.' && digit(s.charAt(end + 1))) {
            end += 2;
            while (end < n && digit(s.charAt(end))) end++;
          }
          match = s.substring(i, end);
          // "row 1, column 9": the comma stays part of the key but not of the value.
          args.add(match.replaceAll(",+$", ""));
        }
        if (match != null) {
          found.add(match);
          key.append("{}");
          i += match.length();
          continue;
        }
      }
      key.append(c);
      i++;
    }
    String template = t.templates.get(key.toString());
    return template == null ? s : fill(template, args.toArray());
  }

  private static boolean letter(char c) {
    return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z';
  }

  private static boolean digit(char c) {
    return c >= '0' && c <= '9';
  }

  private static String fill(String s, Object[] args) {
    for (int i = 0; i < args.length; i++) s = s.replace("{" + i + "}", String.valueOf(args[i]));
    return s;
  }
}
