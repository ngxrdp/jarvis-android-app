package com.jarvis.dost;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private static final int REQ_SPEECH = 101;

    private LinearLayout chat;
    private ScrollView scroll;
    private EditText input;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        chat = (LinearLayout) findViewById(R.id.chat);
        scroll = (ScrollView) findViewById(R.id.scroll);
        input = (EditText) findViewById(R.id.input);
        prefs = getSharedPreferences("jarvis", MODE_PRIVATE);

        tts = new TextToSpeech(this, this);

        Button mic = (Button) findViewById(R.id.mic);
        Button send = (Button) findViewById(R.id.send);
        Button settings = (Button) findViewById(R.id.settings);

        mic.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startVoice(); }
        });
        send.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { sendTyped(); }
        });
        settings.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(MainActivity.this, SettingsActivity.class)); }
        });

        addBubble(Brain.greeting(this) + " Main Jarvis hoon - tumhari dost. Kuch bhi poochho, ya Mic dabake bolo.", false);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true;
            int r = tts.setLanguage(new Locale("hi", "IN"));
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.ENGLISH);
            }
            tts.setPitch(1.15f);
            tts.setSpeechRate(1.0f);
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    private void startVoice() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Bolo...");
        try {
            startActivityForResult(i, REQ_SPEECH);
        } catch (Exception e) {
            addBubble("Phone me voice recognizer nahi mila. Google app install karo, ya type karke baat karo.", false);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                send(results.get(0));
            }
        }
    }

    private void sendTyped() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        input.setText("");
        send(text);
    }

    private void send(final String text) {
        addBubble(text, true);

        final String base = prefs.getString("base", "");
        final String model = prefs.getString("model", "");
        final String key = prefs.getString("key", "");

        if (!base.isEmpty() && !model.isEmpty() && !key.isEmpty()) {
            new Thread(new Runnable() {
                public void run() {
                    final String out = Brain.online(MainActivity.this, base, model, key, text);
                    runOnUiThread(new Runnable() {
                        public void run() {
                            if (out != null && !out.isEmpty()) show(out);
                            else show(Brain.reply(MainActivity.this, tts, text));
                        }
                    });
                }
            }).start();
            return;
        }
        show(Brain.reply(this, tts, text));
    }

    private void show(String reply) {
        if (reply == null || reply.trim().isEmpty()) return;
        addBubble(reply, false);
        speak(reply);
    }

    private void speak(String text) {
        if (!ttsReady) return;
        if (!prefs.getBoolean("voice", true)) return;
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void addBubble(String text, boolean me) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(15f);
        tv.setTextColor(0xFFE8F2FF);
        int pad = dp(12);
        tv.setPadding(pad, pad, pad, pad);
        tv.setBackgroundResource(me ? R.drawable.bubble_me : R.drawable.bubble_her);

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        tv.setMaxWidth((int) (screenWidth * 0.85));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        lp.gravity = me ? Gravity.END : Gravity.START;
        chat.addView(tv, lp);

        scroll.post(new Runnable() {
            public void run() { scroll.fullScroll(View.FOCUS_DOWN); }
        });
    }
}
