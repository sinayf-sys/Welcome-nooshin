package com.nooshin.welcome;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private boolean dismissed = false;
    private static final String GREETING =
            "سلام، خوش آمدید. امیدوارم روزی زیبا و پر از آرامش داشته باشید.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        FrameLayout root = new FrameLayout(this);
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(226, 202, 248), Color.rgb(255, 239, 232),
                          Color.rgb(244, 215, 247)});
        root.setBackground(background);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(22), dp(28), dp(22), dp(28));

        TextView topFlowers = new TextView(this);
        topFlowers.setText("🌸  🌺  🌷  🌸");
        topFlowers.setTextSize(34);
        topFlowers.setGravity(Gravity.CENTER);
        content.addView(topFlowers, matchWrap());

        TextView title = new TextView(this);
        title.setText("خوش آمدید");
        title.setTextColor(Color.rgb(105, 28, 115));
        title.setTextSize(38);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(30), 0, dp(14));
        content.addView(title, matchWrap());

        TextView divider = new TextView(this);
        divider.setText("✿  ❀  ✿");
        divider.setTextColor(Color.rgb(174, 76, 166));
        divider.setTextSize(26);
        divider.setGravity(Gravity.CENTER);
        content.addView(divider, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("به جمع ما خوش آمدید");
        subtitle.setTextColor(Color.rgb(105, 28, 115));
        subtitle.setTextSize(24);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(18), 0, dp(38));
        content.addView(subtitle, matchWrap());

        TextView roses = new TextView(this);
        roses.setText("🌹   🌸   🌷");
        roses.setTextSize(48);
        roses.setGravity(Gravity.CENTER);
        content.addView(roses, matchWrap());

        Button close = new Button(this);
        close.setText("بستن");
        close.setTextSize(18);
        close.setTextColor(Color.WHITE);
        GradientDrawable buttonBg = new GradientDrawable();
        buttonBg.setColor(Color.rgb(139, 55, 151));
        buttonBg.setCornerRadius(dp(28));
        close.setBackground(buttonBg);
        close.setAllCaps(false);
        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(dp(190), dp(54));
        buttonParams.topMargin = dp(38);
        content.addView(close, buttonParams);

        TextView bottomFlowers = new TextView(this);
        bottomFlowers.setText("🌸  🌿  🌺  🌿  🌸");
        bottomFlowers.setTextSize(28);
        bottomFlowers.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flowerParams = matchWrap();
        flowerParams.topMargin = dp(28);
        content.addView(bottomFlowers, flowerParams);

        root.addView(content, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);

        close.setOnClickListener(v -> dismissWelcome());
        root.setOnClickListener(v -> { /* The close button is the only dismissal action. */ });

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && !dismissed) {
                int languageResult = tts.setLanguage(new Locale("fa", "IR"));
                if (languageResult != TextToSpeech.LANG_MISSING_DATA &&
                    languageResult != TextToSpeech.LANG_NOT_SUPPORTED) {
                    selectPersianFemaleVoiceIfAvailable();
                    tts.speak(GREETING, TextToSpeech.QUEUE_FLUSH, null, "nooshin_greeting");
                }
            }
        });
    }

    private void selectPersianFemaleVoiceIfAvailable() {
        if (android.os.Build.VERSION.SDK_INT < 21) return;
        try {
            Set<Voice> voices = tts.getVoices();
            if (voices == null) return;
            for (Voice voice : voices) {
                Locale locale = voice.getLocale();
                String name = voice.getName().toLowerCase(Locale.ROOT);
                if ("fa".equals(locale.getLanguage()) &&
                    (name.contains("female") || name.contains("woman") ||
                     name.contains("feminine"))) {
                    tts.setVoice(voice);
                    return;
                }
            }
        } catch (Exception ignored) {
            // Keep the device's default Persian voice if no female voice is installed.
        }
    }

    private void dismissWelcome() {
        dismissed = true;
        if (tts != null) tts.stop();
        finish();
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
        super.onDestroy();
    }
}