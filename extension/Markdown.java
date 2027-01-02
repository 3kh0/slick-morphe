package slick.android;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns Slack's raw message markup (mrkdwn) into Markdown. */
final class Markdown {
  private static final Pattern FENCE = Pattern.compile("```(.*?)```", Pattern.DOTALL);
  private static final Pattern CODE = Pattern.compile("`[^`\n]+`");
  private static final Pattern TOKEN = Pattern.compile("<([^<>\n]+)>");
  private static final Pattern EMOJI = Pattern.compile(":[a-z0-9_+'-]+:");
  private static final Pattern BOLD = pair("\\*", "\\*");
  private static final Pattern ITALIC = pair("_", "_");
  private static final Pattern STRIKE = pair("~", "~");
  private static final Pattern BULLET = Pattern.compile("(?m)^([ \t]*)[•◦▪] ?");
  private static final Pattern QUOTE = Pattern.compile("(?m)^&gt; ?");

  // One marker on each side of text that starts and ends with a non-space, outside words.
  private static Pattern pair(String mark, String inner) {
    String edge = "[\\p{L}\\p{N}" + inner + "]";
    return Pattern.compile(
        "(?<!"
            + edge
            + ")"
            + mark
            + "(?=\\S)([^"
            + inner
            + "\n]+)(?<=\\S)"
            + mark
            + "(?!"
            + edge
            + ")");
  }

  static String from(String slack) {
    // Code and links are set aside so the formatting rules can't touch what is inside them.
    List<String> kept = new ArrayList<>();
    String text = keep(slack.replace("\u0000", ""), FENCE, kept, m -> fence(m.group(1)));
    text = keep(text, CODE, kept, Matcher::group);
    text = keep(text, TOKEN, kept, m -> token(m.group(1)));
    text = keep(text, EMOJI, kept, Matcher::group);
    text = BOLD.matcher(text).replaceAll("**$1**");
    text = ITALIC.matcher(text).replaceAll("*$1*");
    text = STRIKE.matcher(text).replaceAll("~~$1~~");
    text = BULLET.matcher(text).replaceAll("$1- ");
    int rest = text.startsWith("&gt;&gt;&gt;") ? 0 : text.indexOf("\n&gt;&gt;&gt;");
    if (rest >= 0) {
      int start = rest == 0 ? 0 : rest + 1;
      String quoted = text.substring(start + "&gt;&gt;&gt;".length()).trim();
      text = text.substring(0, start) + "> " + quoted.replace("\n", "\n> ");
    }
    text = QUOTE.matcher(text).replaceAll("> ");
    // Newest first: a link label may hold an earlier placeholder.
    for (int i = kept.size() - 1; i >= 0; i--)
      text = text.replace("\u0000" + i + "\u0000", kept.get(i));
    return text.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
  }

  private static String keep(
      String text, Pattern pattern, List<String> kept, Function<Matcher, String> as) {
    Matcher m = pattern.matcher(text);
    StringBuffer out = new StringBuffer();
    while (m.find()) {
      kept.add(as.apply(m));
      m.appendReplacement(out, "\u0000" + (kept.size() - 1) + "\u0000");
    }
    m.appendTail(out);
    return out.toString();
  }

  private static String fence(String body) {
    if (!body.startsWith("\n")) body = "\n" + body;
    if (!body.endsWith("\n")) body += "\n";
    return "```" + body + "```";
  }

  private static String token(String body) {
    int bar = body.indexOf('|');
    String target = bar < 0 ? body : body.substring(0, bar);
    String label = bar < 0 ? "" : body.substring(bar + 1);
    if (target.startsWith("@")) return "@" + strip(label.isEmpty() ? target : label, '@');
    if (target.startsWith("#")) return "#" + strip(label.isEmpty() ? target : label, '#');
    if (target.startsWith("!")) {
      if (!label.isEmpty()) return target.startsWith("!date") ? label : "@" + strip(label, '@');
      return "@" + target.substring(1);
    }
    if (!target.matches("(?i)(https?|mailto|tel|slack):.*")) return "<" + body + ">";
    if (label.isEmpty() || label.equals(target)) return target;
    return "["
        + label.replace("[", "\\[").replace("]", "\\]")
        + "]("
        + target.replace(")", "%29")
        + ")";
  }

  private static String strip(String s, char lead) {
    return !s.isEmpty() && s.charAt(0) == lead ? s.substring(1) : s;
  }
}
