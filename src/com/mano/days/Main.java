package com.mano.days;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#150B05"), CARD = Color.parseColor("#2B1A0E"), YL = Color.parseColor("#FDE047"), TXT = Color.parseColor("#FFF6E5"), SUB = Color.parseColor("#BFA58A"), GRN = Color.parseColor("#4ADE80"), SK = Color.parseColor("#7DD3FC"), RED = Color.parseColor("#F87171");
    SharedPreferences sp; JSONArray ev; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    void save() { sp.edit().putString("e", ev.toString()).apply(); render(); }
    long today() { Calendar c = Calendar.getInstance(); return (c.getTimeInMillis() + c.getTimeZone().getOffset(c.getTimeInMillis())) / 86400000L; }
    long dayOf(int y, int m, int d) { Calendar c = Calendar.getInstance(); c.clear(); c.set(y, m, d, 12, 0, 0); return (c.getTimeInMillis() + c.getTimeZone().getOffset(c.getTimeInMillis())) / 86400000L; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { ev = new JSONArray(sp.getString("e", "[]")); } catch (Exception e) { ev = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); body.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(body); setContentView(sv); render();
    }

    String span(long n) { n = Math.abs(n); if (n < 14) return n + " يوم"; if (n < 60) return (n / 7) + " أسبوع و" + (n % 7) + " يوم"; if (n < 730) return (n / 30) + " شهر و" + (n % 30) + " يوم"; return (n / 365) + " سنة و" + ((n % 365) / 30) + " شهر"; }

    void render() {
        body.removeAllViews(); body.addView(tv("📆 أيامي", 30, YL, true)); body.addView(tv("عدّ تنازلي لأحداثك القادمة، وعدّاد لأيام إنجازاتك", 14, SUB, false));
        long now = today(); List<JSONObject> l = new ArrayList<>(); for (int i = 0; i < ev.length(); i++) l.add(ev.optJSONObject(i));
        Collections.sort(l, (a, b) -> { long x = a.optLong("d") - now, y = b.optLong("d") - now; boolean fx = x >= 0, fy = y >= 0; if (fx != fy) return fx ? -1 : 1; return Long.compare(Math.abs(x), Math.abs(y)); });
        if (l.isEmpty()) { TextView e = tv("🗓️\nأضف امتحان، سفر، موعد تسليم،\nأو يوم بدأت فيه عادة جديدة.", 15, SUB, false); e.setGravity(Gravity.CENTER); body.addView(e, lp(40)); }
        for (final JSONObject o : l) {
            final int k = idx(o); long diff = o.optLong("d") - now; boolean fut = diff > 0, tod = diff == 0;
            LinearLayout c = new LinearLayout(this); c.setPadding(dp(16), dp(14), dp(16), dp(14)); c.setBackground(bg(CARD, 18)); c.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout nm = new LinearLayout(this); nm.setOrientation(LinearLayout.VERTICAL); nm.addView(tv(o.optString("n"), 17, TXT, true)); nm.addView(tv(tod ? "النهاردة!" : (fut ? "بعد " : "من ") + span(diff), 13, SUB, false), lp(2));
            c.addView(nm, new LinearLayout.LayoutParams(0, -2, 1));
            LinearLayout nb = new LinearLayout(this); nb.setOrientation(LinearLayout.VERTICAL); nb.setGravity(Gravity.CENTER); nb.setPadding(dp(14), dp(6), dp(14), dp(6)); nb.setBackground(bg(Color.parseColor("#1A0F07"), 14));
            TextView n = tv(String.valueOf(Math.abs(diff)), 28, tod ? YL : fut ? (diff <= 7 ? RED : SK) : GRN, true); n.setGravity(Gravity.CENTER); nb.addView(n); TextView u = tv(tod ? "اليوم" : "يوم", 11, SUB, false); u.setGravity(Gravity.CENTER); nb.addView(u); c.addView(nb);
            c.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setMessage("حذف " + o.optString("n") + "؟").setPositiveButton("حذف", (d, w) -> { ev.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(c, lp(10));
        }
        TextView add = tv("＋ حدث جديد", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(16), dp(14), dp(16), dp(14)); add.setBackground(bg(YL, 18)); add.setOnClickListener(v -> add()); body.addView(add, lp(14));
        body.addView(tv("🟦 قادم   🟥 خلال أسبوع   🟩 مضى (عدّاد الإنجاز). ضغطة طويلة للحذف.", 12, SUB, false), lp(10));
    }
    int idx(JSONObject o) { for (int i = 0; i < ev.length(); i++) if (ev.optJSONObject(i) == o) return i; return -1; }

    void add() {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText n = new EditText(this); n.setHint("اسم الحدث (مثال: امتحان الشبكات)"); n.setSingleLine(true); final DatePicker dp = new DatePicker(this); dp.setCalendarViewShown(false); dp.setSpinnersShown(true); f.addView(n); f.addView(dp);
        ScrollView sv = new ScrollView(this); sv.addView(f);
        new AlertDialog.Builder(this).setTitle("حدث جديد").setView(sv).setPositiveButton("حفظ", (d, w) -> { if (n.getText().toString().trim().isEmpty()) return;
            try { JSONObject o = new JSONObject(); o.put("n", n.getText().toString().trim()); o.put("d", dayOf(dp.getYear(), dp.getMonth(), dp.getDayOfMonth())); ev.put(o); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }
}
