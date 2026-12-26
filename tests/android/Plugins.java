package slick.tests;

import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.util.*;

public final class Plugins extends Instrumentation {
  public static class Row {
    public TextView messageTime, count;
    public boolean isPendingEdit, isHidden, isBotOrSlackBot;
    public String id = "U123",
        userId = id,
        ts = "123.44",
        channelId = "C123",
        threadTs = "",
        messageText = "raw *text*",
        tz = "Pacific/Kiritimati";
    public Object user = this, loggedInTeam = this, viewModel = this;
    public List<Row> reactions = Collections.singletonList(this);
    public List<String> users = Arrays.asList("U1", "U2", "U1");
  }

  @Override
  public void onCreate(Bundle args) {
    start();
  }

  private static void check(boolean b, String what) {
    if (!b) throw new AssertionError(what);
  }

  @Override
  public void onStart() {
    Bundle result = new Bundle();
    try {
      Activity activity =
          startActivitySync(
              new Intent()
                  .setClassName("com.Slack", "slack.features.applanding.AppLandingActivity")
                  .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
      waitForIdleSync();
      profile(activity);

      runOnMainSync(() -> {
        try {
          test(activity);
        } catch (Throwable t) {
          result.putString("failure", android.util.Log.getStackTraceString(t));
        }
      });
    } catch (Throwable t) {
      result.putString("failure", android.util.Log.getStackTraceString(t));
    }
    finish(result.containsKey("failure") ? 0 : Activity.RESULT_OK, result);
  }

  public static class Account {
    public String user = "U0001";
    public Object team;
  }

  private static EditText editor(View view) {
    if (view instanceof EditText) return (EditText) view;
    if (view instanceof android.view.ViewGroup) {
      var group = (android.view.ViewGroup) view;
      for (int i = 0; i < group.getChildCount(); i++) {
        EditText child = editor(group.getChildAt(i));
        if (child != null) return child;
      }
    }
    return null;
  }

  private void profile(Activity activity) throws Exception {
    var prefs = activity.getSharedPreferences("slick_mod_settings", 0);
    Account account = new Account();
    Class<?> team = Class.forName("slack.foundation.identity.TeamId");
    account.team =
        java.lang.reflect.Proxy.newProxyInstance(
            team.getClassLoader(), new Class[] {team}, (p, m, a) -> "T001");
    var profile =
        Class.forName("slick.android.MessageActions")
            .getMethod("profile", View.class, String.class, Object.class);
    Class<?> type = Class.forName("slack.uikit.components.pageheader.SKToolbar");
    String key = "nickname:T001:U002";
    android.view.MenuItem[] item = new android.view.MenuItem[1];
    android.view.Menu[] menu = new android.view.Menu[1];
    try {
      prefs.edit().putBoolean("nicknames", true).apply();
      runOnMainSync(() -> {
        try {
          View toolbar =
              (View)
                  type.getConstructor(Context.class, android.util.AttributeSet.class)
                      .newInstance(activity, null);
          int resource =
              activity.getResources().getIdentifier("user_profile_menu", "menu", "com.Slack");
          type.getMethod("inflateMenu", int.class).invoke(toolbar, resource);
          menu[0] = (android.view.Menu) type.getMethod("getMenu").invoke(toolbar);
          int size = menu[0].size();
          profile.invoke(null, toolbar, "U002", account);
          profile.invoke(null, toolbar, "U002", account);
          check(menu[0].size() == size + 1, "single nickname action");
          for (int i = 0; i < menu[0].size(); i++) {
            var entry = menu[0].getItem(i);
            if ("Set nickname".equals(entry.getTitle())) item[0] = entry;
          }
          check(item[0] != null && item[0].isVisible(), "profile nickname action");
          menu[0].performIdentifierAction(item[0].getItemId(), 0);
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
      });
      waitForIdleSync();
      runOnMainSync(() -> {
        var windows = android.view.inspector.WindowInspector.getGlobalWindowViews();
        View dialog = windows.get(windows.size() - 1);
        editor(dialog).setText("Test name");
        dialog.findViewById(android.R.id.button1).performClick();
      });
      waitForIdleSync();
      check("Test name".equals(prefs.getString(key, null)), "save nickname");
      check("Edit nickname".contentEquals(item[0].getTitle()), "edit nickname menu");
      runOnMainSync(() -> menu[0].performIdentifierAction(item[0].getItemId(), 0));
      waitForIdleSync();
      runOnMainSync(() -> {
        var windows = android.view.inspector.WindowInspector.getGlobalWindowViews();
        windows.get(windows.size() - 1).findViewById(android.R.id.button3).performClick();
      });
      waitForIdleSync();
      check(!prefs.contains(key), "remove nickname");
    } finally {
      prefs.edit().remove("nicknames").remove(key).apply();
    }
  }

  private static void choose(String label) {
    List<View> windows = android.view.inspector.WindowInspector.getGlobalWindowViews();
    ListView list = windows.get(windows.size() - 1).findViewById(android.R.id.list);
    if (list == null) list = findList(windows.get(windows.size() - 1));
    for (int i = 0; i < list.getCount(); i++) {
      if (label.equals(list.getItemAtPosition(i))) {
        list.performItemClick(null, i, i);
        return;
      }
    }
    throw new AssertionError(label);
  }

  private static ListView findList(View view) {
    if (view instanceof ListView) return (ListView) view;
    if (view instanceof android.view.ViewGroup) {
      var group = (android.view.ViewGroup) view;
      for (int i = 0; i < group.getChildCount(); i++) {
        ListView child = findList(group.getChildAt(i));
        if (child != null) return child;
      }
    }
    return null;
  }

  private void test(Activity a) throws Exception {
    SharedPreferences prefs = a.getSharedPreferences("slick_mod_settings", 0);
    String[] flags = {
      "counter", "clear_urls", "local_time", "nicknames", "copy_message", "copy_reacted"
    };
    Map<String, ?> saved = prefs.getAll();
    String alias = "nickname:U123:U123";
    try {
      for (String flag : flags) {
        prefs.edit().putBoolean(flag, true).apply();
        check(
            (boolean)
                Class.forName("slick.android.Settings")
                    .getMethod("enabled", String.class)
                    .invoke(null, flag),
            flag);
      }
      Class<?> composer = Class.forName("slick.android.Composer");
      Class<?> field = Class.forName("slack.services.slacktextview.SlackTextView");
      EditText input =
          (EditText)
              field
                  .getConstructor(Context.class, android.util.AttributeSet.class)
                  .newInstance(a, null);
      a.addContentView(input, new FrameLayout.LayoutParams(-1, -2));
      Class<?> style = Class.forName("androidx.compose.ui.text.TextStyle");
      var apply =
          Class.forName("slack.services.composer.widgets.v2.ComposerUiKt")
              .getMethod("applyStyle", field, style);
      Object defaultStyle = style.getField("Default").get(null);
      apply.invoke(null, input, defaultStyle);
      apply.invoke(null, input, defaultStyle);
      int bottom = input.getCompoundPaddingBottom();
      input.setText("Hi 🌎");
      check(input.getCompoundPaddingBottom() == bottom, "no extra counter row");
      var counter = input.getCompoundDrawablesRelative()[2];
      check(counter != null, "Compose input hook installed");
      var label = counter.getClass().getDeclaredField("label");
      label.setAccessible(true);
      check("4".equals(label.get(counter)), "Unicode count");
      input.measure(
          View.MeasureSpec.makeMeasureSpec(760, View.MeasureSpec.EXACTLY),
          View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
      input.layout(0, 0, input.getMeasuredWidth(), input.getMeasuredHeight());
      var visible =
          android.graphics.Bitmap.createBitmap(
              input.getWidth(), input.getHeight(), android.graphics.Bitmap.Config.ARGB_8888);
      var hidden =
          android.graphics.Bitmap.createBitmap(
              input.getWidth(), input.getHeight(), android.graphics.Bitmap.Config.ARGB_8888);
      input.draw(new android.graphics.Canvas(visible));
      counter.setAlpha(0);
      input.draw(new android.graphics.Canvas(hidden));
      int ink = 0;
      int left =
          input.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL
              ? 0
              : input.getWidth() - input.getCompoundPaddingRight();
      for (int y = 0; y < input.getHeight(); y++) {
        for (int x = left; x < left + counter.getBounds().width() + input.getPaddingEnd(); x++)
          if (visible.getPixel(x, y) != hidden.getPixel(x, y)) ink++;
      }
      check(ink > 30, "counter pixels visible at end of draft: " + ink);
      input.setText("");
      check(input.getCompoundDrawablesRelative()[2] == null, "empty count hidden");
      ClipboardManager clip = a.getSystemService(ClipboardManager.class);
      String raw = "https://example.org/?q=a%20b&utm_source=test#ok";
      clip.setPrimaryClip(ClipData.newPlainText("test", raw));
      input.setSelection(0);
      input.onTextContextMenuItem(android.R.id.paste);
      check(
          input.getText().toString().equals("https://example.org/?q=a%20b#ok"),
          "paste: " + input.getText());
      check(
          clip.getPrimaryClip().getItemAt(0).getText().toString().equals(raw),
          "clipboard unchanged");
      var clean = composer.getDeclaredMethod("clean", String.class);
      clean.setAccessible(true);
      for (String url :
          new String[] {
            "https://example.org/?sig=a&utm_medium=1",
            "https://example.org/?si=a",
            "`" + raw + "`",
            "https://youtube.com/playlist?si=abc"
          }) check(url.equals(clean.invoke(null, url)), "preserve " + url);
      check(
          "https://youtu.be/X?t=13".equals(clean.invoke(null, "https://youtu.be/X?si=abc&t=13")),
          "YouTube");
      Row row = new Row();
      row.messageTime = new TextView(a);
      row.messageTime.setText("10:30");
      prefs.edit().putString(alias, "Test").apply();
      var header =
          Class.forName("slick.android.Features")
              .getMethod("header", Object.class, Object.class, Object.class);
      header.invoke(null, row, row, row);
      header.invoke(null, row, row, row);
      String text = row.messageTime.getText().toString();
      check(text.matches("10:30 · Test · .+"), "nickname and local time: " + text);
      prefs.edit().putBoolean("copy_message", false).apply();
      header.invoke(null, row, row, row);
      check(!row.messageTime.hasOnClickListeners(), "nicknames alone leave timestamps alone");
      prefs.edit().putBoolean("copy_message", true).apply();
      header.invoke(null, row, row, row);
      check(row.messageTime.hasOnClickListeners(), "message actions");
      row.messageTime.performClick();
      choose("Copy raw message");
      check(
          row.messageText.contentEquals(clip.getPrimaryClip().getItemAt(0).getText()),
          "copy raw message");
      row.messageTime.performClick();
      choose("Copy channel ID");
      check(
          row.channelId.contentEquals(clip.getPrimaryClip().getItemAt(0).getText()),
          "copy channel");
      Row otherTeam = new Row();
      otherTeam.id = "T456";
      row.loggedInTeam = otherTeam;
      header.invoke(null, row, row, row);
      check(
          !row.messageTime.getText().toString().contains("Test"), "nickname isolated to workspace");
      row.tz = java.time.ZoneId.systemDefault().getId();
      header.invoke(null, row, row, row);
      check("10:30".contentEquals(row.messageTime.getText()), "same timezone hidden");
      row.isHidden = true;
      header.invoke(null, row, row, row);
      check(
          "10:30".contentEquals(row.messageTime.getText())
              && !row.messageTime.hasOnClickListeners(),
          "recycled header");
      row.count = new TextView(a);
      FrameLayout chip = new FrameLayout(a);
      chip.addView(row.count);
      chip.setOnClickListener(v -> v.setSelected(true));
      var bind = Class.forName("slick.android.Reactors").getMethod("bind", Object.class);
      bind.invoke(null, row);
      check(row.count.isLongClickable(), "copy reacted");
      row.count.performClick();
      check(chip.isSelected(), "reaction tap preserved");
      row.count.performLongClick();
      choose("Copy Slack mentions");
      check(
          "<@U1> <@U2>".contentEquals(clip.getPrimaryClip().getItemAt(0).getText()),
          "copy unique reactors");
      row.reactions = Collections.emptyList();
      bind.invoke(null, row);
      check(!row.count.isClickable() && !row.count.isLongClickable(), "recycled count");
    } finally {
      var edit = prefs.edit();
      for (String flag : flags) {
        if (saved.containsKey(flag)) edit.putBoolean(flag, (boolean) saved.get(flag));
        else edit.remove(flag);
      }
      edit.putString(alias, (String) saved.get(alias)).commit();
    }
  }
}
