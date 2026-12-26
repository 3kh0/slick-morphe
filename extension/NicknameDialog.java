package slick.android;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputFilter;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

final class NicknameDialog {
  private final Context context;
  private final float density;

  static void show(Context context, String key, MenuItem item) {
    new NicknameDialog(context).open(key, item);
  }

  private NicknameDialog(Context context) {
    this.context = context;
    density = context.getResources().getDisplayMetrics().density;
  }

  private int dp(int value) {
    return Math.round(value * density);
  }

  private GradientDrawable rounded(int color, int radius, int border) {
    GradientDrawable background = new GradientDrawable();
    background.setColor(color);
    background.setCornerRadius(dp(radius));
    if (border != 0) background.setStroke(dp(1), border);
    return background;
  }

  private Button button(
      int id, String label, int foreground, int background, View.OnClickListener action) {
    Button b = new Button(context);
    b.setId(id);
    b.setText(label);
    b.setAllCaps(false);
    b.setTextSize(15);
    b.setTypeface(Typeface.DEFAULT_BOLD);
    b.setTextColor(foreground);
    b.setMinWidth(0);
    b.setMinimumWidth(0);
    b.setPadding(dp(12), 0, dp(12), 0);
    b.setStateListAnimator(null);
    b.setBackground(
        new RippleDrawable(
            ColorStateList.valueOf(0x33999999), rounded(background, 10, 0), rounded(-1, 10, 0)));
    b.setOnClickListener(action);
    return b;
  }

  private void open(String key, MenuItem item) {
    boolean dark = Appearance.night(context);
    boolean black = dark && Settings.enabled("amoled");
    int text = dark ? 0xfff5f5f5 : 0xff1d1c1d;
    int muted = dark ? 0xffb5b5b7 : 0xff616061;
    int accent = dark ? 0xff39c7a1 : 0xff007a5a;
    String alias = Settings.preferences.getString(key, "");
    Dialog dialog = new Dialog(context);
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    LinearLayout panel = new LinearLayout(context);
    panel.setOrientation(LinearLayout.VERTICAL);
    panel.setPadding(dp(20), dp(20), dp(20), dp(16));
    panel.setBackground(
        rounded(black ? 0xff000000 : dark ? 0xff1b1d21 : 0xffffffff, 20, dark ? 0xff393b40 : 0));
    TextView title = new TextView(context);
    title.setText(item.getTitle());
    title.setTypeface(Typeface.DEFAULT_BOLD);
    title.setTextSize(21);
    title.setTextColor(text);
    title.setAccessibilityHeading(true);
    panel.addView(title);
    TextView note = new TextView(context);
    note.setText("Only visible to you in this workspace.");
    note.setTextSize(14);
    note.setTextColor(muted);
    note.setPadding(0, dp(4), 0, dp(16));
    panel.addView(note);
    EditText input = new EditText(context);
    input.setSingleLine();
    input.setTextSize(17);
    input.setHint("Nickname");
    input.setTextColor(text);
    input.setHintTextColor(muted);
    input.setBackground(rounded(black ? 0xff101010 : dark ? 0xff121417 : 0xfffafafa, 10, accent));
    input.setPadding(dp(14), dp(12), dp(14), dp(12));
    input.setFilters(new InputFilter[] {new InputFilter.LengthFilter(32)});
    input.setText(alias);
    input.setImeOptions(EditorInfo.IME_ACTION_DONE);
    panel.addView(input, -1, -2);
    LinearLayout actions = new LinearLayout(context);
    actions.setPadding(0, dp(16), 0, 0);
    if (!alias.isEmpty())
      actions.addView(
          button(
              android.R.id.button3,
              "Remove",
              dark ? 0xffff8097 : 0xffb42046,
              0,
              v -> {
                MessageActions.save(key, item, "");
                dialog.dismiss();
              }),
          -2,
          dp(48));
    actions.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1));
    actions.addView(
        button(android.R.id.button2, "Cancel", text, 0, v -> dialog.dismiss()), -2, dp(48));
    Button save =
        button(
            android.R.id.button1,
            "Save",
            -1,
            0xff007a5a,
            v -> {
              MessageActions.save(key, item, input.getText().toString().trim());
              dialog.dismiss();
            });
    actions.addView(save, dp(84), dp(48));
    input.setOnEditorActionListener(
        (v, id, event) -> id == EditorInfo.IME_ACTION_DONE && save.performClick());
    panel.addView(actions, -1, -2);
    dialog.setContentView(panel);
    Window window = dialog.getWindow();
    window.setBackgroundDrawable(new ColorDrawable(0));
    window.setLayout(
        dp(Math.min(400, context.getResources().getConfiguration().screenWidthDp - 32)), -2);
    window.setSoftInputMode(
        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
            | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    input.requestFocus();
    input.selectAll();
    dialog.show();
  }
}
