package com.matejashi.igrica;

import android.app.Activity;
import android.graphics.drawable.StateListDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private MediaPlayer fallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);

        ImageView leather = new ImageView(this);
        leather.setImageResource(R.drawable.leather);
        leather.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(leather, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        StateListDrawable gemStates = new StateListDrawable();
        gemStates.addState(new int[]{android.R.attr.state_pressed},
                getResources().getDrawable(R.drawable.diamond_pressed, getTheme()));
        gemStates.addState(new int[]{}, getResources().getDrawable(R.drawable.diamond, getTheme()));

        ImageView gem = new ImageView(this);
        gem.setImageDrawable(gemStates);
        gem.setScaleType(ImageView.ScaleType.FIT_CENTER);
        gem.setClickable(true);
        gem.setContentDescription("Dijamant dugme");

        int size = Math.round(getResources().getDisplayMetrics().widthPixels * 0.8f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
        lp.gravity = Gravity.CENTER;
        root.addView(gem, lp);
        setContentView(root);

        fallback = MediaPlayer.create(this, R.raw.fallback);

        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS) return;
            int r = tts.setLanguage(Locale.GERMANY);
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) return;
            pickFemaleGermanVoice();
            tts.setSpeechRate(0.95f);
            ttsReady = true;
        });

        gem.setOnClickListener(v -> {
            v.animate().cancel();
            v.setScaleX(1f);
            v.setScaleY(1f);
            v.setRotation(0f);
            v.animate().scaleX(1.12f).scaleY(1.12f).rotation(8f).setDuration(140)
                    .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).rotation(0f).setDuration(260).start())
                    .start();
            speak();
        });
    }

    private void speak() {
        if (ttsReady) {
            tts.speak("Stefan, komm zu dir! Stefan!", TextToSpeech.QUEUE_FLUSH, null, "a");
            tts.playSilentUtterance(1300, TextToSpeech.QUEUE_ADD, "pause");
            tts.speak("Du bist ein Tier, Stefan!", TextToSpeech.QUEUE_ADD, null, "b");
        } else if (fallback != null) {
            fallback.seekTo(0);
            fallback.start();
        }
    }

    /** Choose a female, offline German voice where the phone offers one. Engines don't
     *  expose gender directly, so we look for known name hints (Samsung "SMTf", Google). */
    private void pickFemaleGermanVoice() {
        try {
            Set<Voice> voices = tts.getVoices();
            if (voices == null) return;
            String[] hints = {"female", "smtf", "-x-nfh", "-x-dea", "-x-deb", "-x-dec", "-x-ded", "anna", "petra"};
            Voice best = null;
            int bestScore = -1;
            for (Voice v : voices) {
                Locale l = v.getLocale();
                if (l == null || !"de".equals(l.getLanguage())) continue;
                String name = v.getName().toLowerCase(Locale.ROOT);
                if (name.contains("male") && !name.contains("female")) continue;
                int score = 0;
                for (String h : hints) if (name.contains(h)) score += 10;
                if (!v.isNetworkConnectionRequired()) score += 5;
                if ("DE".equals(l.getCountry())) score += 2;
                score += v.getQuality() / 100;
                if (score > bestScore) { bestScore = score; best = v; }
            }
            if (best != null) tts.setVoice(best);
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (fallback != null) {
            fallback.release();
            fallback = null;
        }
        super.onDestroy();
    }
}
