package com.matejashi.igrica;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;

import java.util.Locale;

public class MainActivity extends Activity {

    private TextToSpeech tts;
    private boolean ttsReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        int size = dp(220);
        Button button = new Button(this);
        button.setText("SIUUU");
        button.setTextColor(Color.WHITE);
        button.setTextSize(34);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setAllCaps(false);
        button.setBackground(makeButtonBackground());
        button.setStateListAnimator(null);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
        lp.gravity = Gravity.CENTER;
        root.addView(button, lp);
        setContentView(root);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(new Locale("sr", "RS"));
                if (result == TextToSpeech.LANG_MISSING_DATA
                        || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }
                tts.setPitch(1.1f);
                tts.setSpeechRate(0.9f);
                ttsReady = true;
            }
        });

        button.setOnClickListener(v -> {
            v.animate().cancel();
            v.setScaleX(1f);
            v.setScaleY(1f);
            v.animate().scaleX(1.25f).scaleY(1.25f).setDuration(150)
                    .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(250).start())
                    .start();

            if (ttsReady) {
                tts.speak("Idemoo! Siuuuuu!", TextToSpeech.QUEUE_FLUSH, null, "siuuu");
            }
        });
    }

    private StateListDrawable makeButtonBackground() {
        GradientDrawable normal = new GradientDrawable();
        normal.setShape(GradientDrawable.OVAL);
        normal.setColor(Color.parseColor("#E10600"));

        GradientDrawable pressed = new GradientDrawable();
        pressed.setShape(GradientDrawable.OVAL);
        pressed.setColor(Color.parseColor("#9E0400"));

        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);
        return states;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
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
