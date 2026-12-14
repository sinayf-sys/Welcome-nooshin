package com.nooshin.welcome;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity {

    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView text = new TextView(this);
        text.setText("سلام، خوش آمدید. امیدوارم روز خوبی داشته باشید.");
        text.setTextSize(22);
        text.setPadding(30, 50, 30, 30);
        setContentView(text);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("fa", "IR"));
                tts.speak(
                    "سلام، خوش آمدید. امیدوارم روز خوبی داشته باشید.",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "welcome"
                );
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
