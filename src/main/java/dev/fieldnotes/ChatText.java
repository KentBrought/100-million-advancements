package dev.fieldnotes;

import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * Translates advancement announcements and the messages the data pack sends with tellraw. Other chat
 * is returned unchanged.
 */
public final class ChatText {
  private ChatText() {}

  private static final Set<String> STATUS =
      Set.of(
          "Current pair recorded",
          "Current pair still available",
          "Current setup recorded",
          "Current setup still available",
          "Pair chat off",
          "Pair chat on");

  public static Component translate(Component message) {
    if (message.getContents() instanceof TranslatableContents t
        && t.getKey().startsWith("chat.type.advancement.")) return announcement(message, t);
    String all = message.getString();
    boolean summary =
        all.startsWith("Advancements  ") && all.endsWith(" / 60,000,000")
            || all.startsWith("Field stations  ") && all.endsWith(" / 39,680,000");
    boolean count = all.endsWith(" / 1,000,000") || all.endsWith(" / 992,000");
    if (!STATUS.contains(all) && !summary && !count) return message;
    return part(message, count);
  }

  /** "%s has made the advancement %s": only the second argument is the advancement. */
  private static Component announcement(Component message, TranslatableContents contents) {
    Object[] args = contents.getArgs().clone();
    if (args.length < 2 || !(args[1] instanceof Component name)) return message;
    args[1] = literals(name);
    MutableComponent out = Component.translatable(contents.getKey(), args);
    out.setStyle(message.getStyle());
    for (Component sibling : message.getSiblings()) out.append(sibling);
    return out;
  }

  /** Translates every literal inside an advancement name, including its hover text. */
  private static MutableComponent literals(Component source) {
    MutableComponent out;
    if (source.getContents() instanceof PlainTextContents plain) {
      String text = plain.text();
      out = Component.literal(text.isBlank() ? text : Lang.text(text));
    } else if (source.getContents() instanceof TranslatableContents t) {
      Object[] args = t.getArgs().clone();
      for (int i = 0; i < args.length; i++)
        if (args[i] instanceof Component c) args[i] = literals(c);
      out = Component.translatable(t.getKey(), args);
    } else out = source.plainCopy();
    Style style = source.getStyle();
    if (style.getHoverEvent() instanceof HoverEvent.ShowText hover)
      style = style.withHoverEvent(new HoverEvent.ShowText(literals(hover.value())));
    out.setStyle(style);
    for (Component sibling : source.getSiblings()) out.append(literals(sibling));
    return out;
  }

  private static MutableComponent part(Component source, boolean count) {
    MutableComponent out;
    if (source.getContents() instanceof PlainTextContents plain)
      out = Component.literal(local(plain.text(), count));
    else out = source.plainCopy();
    out.setStyle(source.getStyle());
    for (Component sibling : source.getSiblings()) out.append(part(sibling, count));
    return out;
  }

  /** Translates one piece, keeping the spaces that separate it from the numbers around it. */
  private static String local(String text, boolean count) {
    // The second counter's label shares one piece with the first counter's limit.
    if (text.endsWith("    Pairs  ")) return text.replace("Pairs", Lang.ui("Pairs"));
    String core = text.strip();
    if (core.isEmpty() || core.startsWith("/") || Character.isDigit(core.charAt(0))) return text;
    String result = Lang.ui(core);
    // A goal such as "Sneak" or "Craft Piston", shown before its own counter.
    if (result.equals(core) && count) {
      String goal = Lang.text(core + ".");
      if (!goal.equals(core + ".")) result = goal.replaceAll("[。.]$", "");
    }
    return result.equals(core) ? text : text.replace(core, result);
  }
}
