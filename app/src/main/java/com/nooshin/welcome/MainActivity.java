package com.nooshin.welcome;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private BackgroundMusic backgroundMusic;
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

        root.addView(new FlowerRainView());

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

        backgroundMusic = new BackgroundMusic();
        backgroundMusic.start();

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


    // Original, softly synthesized instrumental loop; no external music or permissions needed.
    private class BackgroundMusic {
        private static final int SAMPLE_RATE = 22050;
        private static final int BLOCK = 1024;
        private volatile boolean running = false;
        private AudioTrack track;
        private Thread worker;

        private final double[] melody = {
            523.25, 659.25, 783.99, 1046.50, 987.77, 783.99, 659.25, 587.33,
            493.88, 587.33, 659.25, 783.99, 880.00, 783.99, 659.25, 587.33
        };
        private final double[][] chords = {
            {130.81, 164.81, 196.00}, {146.83, 174.61, 220.00},
            {123.47, 155.56, 185.00}, {130.81, 164.81, 196.00}
        };

        void start() {
            if (running) return;
            running = true;
            worker = new Thread(() -> {
                try {
                    int min = AudioTrack.getMinBufferSize(SAMPLE_RATE,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
                    int bufferBytes = Math.max(min, BLOCK * 4);
                    track = new AudioTrack.Builder()
                            .setAudioAttributes(new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                    .build())
                            .setAudioFormat(new AudioFormat.Builder()
                                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                    .setSampleRate(SAMPLE_RATE)
                                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                    .build())
                            .setBufferSizeInBytes(bufferBytes)
                            .setTransferMode(AudioTrack.MODE_STREAM)
                            .build();
                    track.setVolume(0.16f);
                    track.play();
                    short[] buffer = new short[BLOCK];
                    long frame = 0;
                    while (running) {
                        for (int i = 0; i < BLOCK; i++, frame++) {
                            double time = frame / (double) SAMPLE_RATE;
                            double loopTime = time % 8.0;
                            int noteIndex = (int)(loopTime / 0.5);
                            double noteTime = loopTime - noteIndex * 0.5;
                            double attack = Math.min(1.0, noteTime / 0.025);
                            double noteEnv = attack * Math.exp(-3.2 * noteTime);
                            double f = melody[noteIndex];
                            double tone = Math.sin(2.0 * Math.PI * f * time)
                                    + 0.25 * Math.sin(2.0 * Math.PI * f * 2.0 * time);
                            int chordIndex = ((int)(loopTime / 2.0)) % 4;
                            double pad = 0;
                            for (int j = 0; j < 3; j++) {
                                pad += Math.sin(2.0 * Math.PI * chords[chordIndex][j] * time);
                            }
                            double fade = Math.min(1.0, Math.min(loopTime / 0.35,
                                    (8.0 - loopTime) / 0.35));
                            double sample = (0.105 * tone * noteEnv + 0.012 * pad) * fade;
                            sample = Math.max(-0.9, Math.min(0.9, sample));
                            buffer[i] = (short)(sample * 32767);
                        }
                        if (track.write(buffer, 0, buffer.length, AudioTrack.WRITE_BLOCKING) < 0) break;
                    }
                } catch (Exception ignored) {
                    // The welcome screen remains usable if audio is unavailable.
                } finally {
                    if (track != null) {
                        try { track.pause(); track.flush(); track.stop(); } catch (Exception ignored) {}
                        track.release();
                        track = null;
                    }
                }
            }, "Nooshin-Background-Music");
            worker.start();
        }

        void stop() {
            running = false;
            if (track != null) {
                try { track.pause(); track.flush(); } catch (Exception ignored) {}
            }
            if (worker != null) worker.interrupt();
        }
    }

    // Lightweight animated flower/petal overlay, drawn natively for smooth performance.
    private class FlowerRainView extends View {
        private static final int COUNT = 34;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[] x = new float[COUNT];
        private final float[] y = new float[COUNT];
        private final float[] speed = new float[COUNT];
        private final float[] size = new float[COUNT];
        private final float[] drift = new float[COUNT];
        private final float[] angle = new float[COUNT];
        private final float[] spin = new float[COUNT];
        private final int[] colors = new int[COUNT];
        private final long start = android.os.SystemClock.uptimeMillis();
        private final int[] palette = {0xffff8fbd, 0xffffc1d8, 0xffd8a1ef, 0xfff4a6c8, 0xffffffff, 0xffc7a2e8};

        FlowerRainView() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_HARDWARE, null);
            setClickable(false);
            setFocusable(false);
            java.util.Random random = new java.util.Random(27);
            for (int i = 0; i < COUNT; i++) {
                x[i] = random.nextFloat();
                y[i] = random.nextFloat();
                speed[i] = 38f + random.nextFloat() * 76f;
                size[i] = 4f + random.nextFloat() * 6f;
                drift[i] = 10f + random.nextFloat() * 24f;
                angle[i] = random.nextFloat() * 360f;
                spin[i] = -55f + random.nextFloat() * 110f;
                colors[i] = palette[random.nextInt(palette.length)];
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            float elapsed = (android.os.SystemClock.uptimeMillis() - start) / 1000f;
            for (int i = 0; i < COUNT; i++) {
                float px = x[i] * w + (float)Math.sin(elapsed * 0.9f + i) * drift[i];
                float py = ((y[i] * h + elapsed * speed[i]) % (h + 36f)) - 18f;
                float a = angle[i] + elapsed * spin[i];
                canvas.save();
                canvas.translate(px, py);
                canvas.rotate(a);
                paint.setColor(colors[i]);
                paint.setStyle(Paint.Style.FILL);
                if (i % 5 == 0) {
                    float r = size[i] * 0.48f;
                    for (int p = 0; p < 5; p++) {
                        canvas.save();
                        canvas.rotate(p * 72f);
                        canvas.drawOval(-r * 0.45f, -r * 1.65f, r * 0.45f, -r * 0.25f, paint);
                        canvas.restore();
                    }
                    paint.setColor(0xffffd66b);
                    canvas.drawCircle(0, 0, r * 0.38f, paint);
                } else {
                    canvas.drawOval(-size[i] * 0.48f, -size[i], size[i] * 0.48f, size[i], paint);
                }
                canvas.restore();
            }
            postInvalidateDelayed(16);
        }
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
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic = null;
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
        super.onDestroy();
    }
}