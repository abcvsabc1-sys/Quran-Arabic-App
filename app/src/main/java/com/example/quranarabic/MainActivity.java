package com.example.quranarabic;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    private WebView webView;
    private ProgressBar progressBar;

    private static final String AL_FATIHA =
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝١\n\n" +
            "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝٢\n\n" +
            "الرَّحْمَٰنِ الرَّحِيمِ ۝٣\n\n" +
            "مَالِكِ يَوْمِ الدِّينِ ۝٤\n\n" +
            "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝٥\n\n" +
            "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ۝٦\n\n" +
            "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ ۝٧";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(248, 246, 240));

        webView = new WebView(this);
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);

        root.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
        FrameLayout.LayoutParams progressParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 6, Gravity.TOP
        );
        root.addView(progressBar, progressParams);

        Button fatihaButton = new Button(this);
        fatihaButton.setText("سورەتی الفاتحە");
        fatihaButton.setTextSize(15);
        fatihaButton.setOnClickListener(v -> showAlFatiha());
        FrameLayout.LayoutParams buttonParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        buttonParams.bottomMargin = (int) (16 * getResources().getDisplayMetrics().density);
        root.addView(fatihaButton, buttonParams);

        setContentView(root);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setDefaultTextEncodingName("UTF-8");
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);

        webView.setBackgroundColor(Color.rgb(248, 246, 240));
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                progressBar.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }
        });

        loadQuranApp();
    }

    private void showAlFatiha() {
        TextView text = new TextView(this);
        text.setText(AL_FATIHA);
        text.setTextSize(25);
        text.setTextColor(Color.rgb(35, 45, 35));
        text.setGravity(Gravity.CENTER);
        text.setTextDirection(View.TEXT_DIRECTION_RTL);
        text.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        text.setPadding(24, 24, 24, 24);
        text.setLineSpacing(12, 1.15f);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(text);
        new AlertDialog.Builder(this)
                .setTitle("سُورَةُ الْفَاتِحَةِ")
                .setView(scroll)
                .setPositiveButton("داخستن", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void loadQuranApp() {
        try (InputStream input = getAssets().open("index.html");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            String html = output.toString("UTF-8");
            webView.loadDataWithBaseURL(
                    "https://quran.local/",
                    html,
                    "text/html",
                    "UTF-8",
                    null
            );
        } catch (Exception error) {
            Toast.makeText(this, "نەتوانرا ئەپی قورئان باربکرێت.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}