package com.example.quranarabic;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private LinearLayout content;
    private TextView status;
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(18,18,18,18);
        TextView title = new TextView(this); title.setText("القرآن الكريم"); title.setTextSize(26); title.setGravity(Gravity.CENTER); title.setTypeface(null, Typeface.BOLD); root.addView(title);
        status = new TextView(this); status.setText("جارٍ تحميل السور..."); status.setGravity(Gravity.CENTER); root.addView(status);
        ScrollView scroll = new ScrollView(this); content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); scroll.addView(content); root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root); loadSurahs();
    }
    private void loadSurahs() {
        new Thread(() -> { try {
            HttpURLConnection c=(HttpURLConnection)new URL("https://api.alquran.cloud/v1/surah").openConnection(); c.setConnectTimeout(15000); c.setReadTimeout(15000);
            BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8")); StringBuilder b=new StringBuilder(); String line; while((line=r.readLine())!=null)b.append(line); c.disconnect();
            JSONArray data=new JSONObject(b.toString()).getJSONArray("data"); runOnUiThread(() -> { status.setText("اختر السورة"); for(int i=0;i<data.length();i++){ JSONObject s=data.optJSONObject(i); Button btn=new Button(this); btn.setText(s.optString("name")); btn.setTextSize(19); btn.setOnClickListener(v -> loadSurah(s.optInt("number"),s.optString("name"))); content.addView(btn); } });
        } catch(Exception e){ runOnUiThread(() -> status.setText("تعذر التحميل. تحقق من اتصال الإنترنت ثم أعد فتح التطبيق.")); } }).start();
    }
    private void loadSurah(int number,String name) {
        status.setText("جارٍ تحميل "+name);
        new Thread(() -> { try {
            HttpURLConnection c=(HttpURLConnection)new URL("https://api.alquran.cloud/v1/surah/"+number+"/quran-uthmani").openConnection(); c.setConnectTimeout(15000); c.setReadTimeout(15000);
            BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8")); StringBuilder b=new StringBuilder(); String line; while((line=r.readLine())!=null)b.append(line); c.disconnect();
            JSONArray ayahs=new JSONObject(b.toString()).getJSONObject("data").getJSONArray("ayahs"); runOnUiThread(() -> { content.removeAllViews(); TextView back=new TextView(this); back.setText("‹ قائمة السور"); back.setTextSize(18); back.setPadding(8,16,8,16); back.setOnClickListener(v -> loadSurahs()); content.addView(back); TextView heading=new TextView(this); heading.setText(name); heading.setTextSize(25); heading.setGravity(Gravity.CENTER); content.addView(heading); TextView text=new TextView(this); StringBuilder verses=new StringBuilder(); for(int i=0;i<ayahs.length();i++){ JSONObject a=ayahs.optJSONObject(i); verses.append(a.optString("text")).append(" ۞ "); } text.setText(verses.toString()); text.setTextSize(25); text.setLineSpacing(14,1.2f); text.setGravity(Gravity.RIGHT); text.setTextDirection(View.TEXT_DIRECTION_RTL); text.setPadding(8,20,8,30); content.addView(text); status.setText(""); });
        } catch(Exception e){ runOnUiThread(() -> status.setText("تعذر تحميل السورة. تحقق من الإنترنت.")); } }).start();
    }
}
