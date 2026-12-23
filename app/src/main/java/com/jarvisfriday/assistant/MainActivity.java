
package com.jarvisfriday.assistant;

import android.app.*;
import android.os.*;
import android.content.*;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    private TextToSpeech tts;
    private String assistant = "JARVIS";
    private TextView conversation;
    private TextView status;

    private final int BLUE = Color.rgb(35, 145, 255);
    private final int RED = Color.rgb(255, 75, 100);
    private final int BG = Color.rgb(9, 13, 23);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
            }
        });

        showDashboard();
    }

    private TextView text(String value, int size, int color) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        return v;
    }

    private Button makeButton(String label, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(color)
        );
        return b;
    }

    private void showDashboard() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(24, 35, 24, 24);
        root.setBackgroundColor(BG);

        TextView title = text("JARVIS × FRIDAY", 28, Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        root.addView(text(
            "YOUR PERSONAL AI SYSTEM", 12, Color.LTGRAY
        ));

        root.addView(text(" ", 15, Color.WHITE));

        Button jarvis = makeButton("JARVIS  |  MALE AI", BLUE);
        root.addView(jarvis);

        Button friday = makeButton("FRIDAY  |  FEMALE AI", RED);
        root.addView(friday);

        status = text("SELECT YOUR ASSISTANT", 15, Color.WHITE);
        root.addView(status);

        conversation = text(
            "Welcome. Your assistants are ready.",
            16, Color.WHITE
        );
        conversation.setGravity(Gravity.CENTER_VERTICAL);
        conversation.setPadding(15, 20, 15, 20);
        root.addView(conversation,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            )
        );

        Button talk = makeButton("🎙 TALK TO " + assistant, BLUE);
        root.addView(talk);

        jarvis.setOnClickListener(v -> {
            assistant = "JARVIS";
            status.setText("JARVIS ACTIVATED");
            talk.setText("🎙 TALK TO JARVIS");
            talk.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(BLUE)
            );
        });

        friday.setOnClickListener(v -> {
            assistant = "FRIDAY";
            status.setText("FRIDAY ACTIVATED");
            talk.setText("🎙 TALK TO FRIDAY");
            talk.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(RED)
            );
        });

        talk.setOnClickListener(v -> startListening());

        setContentView(root);
    }

    private void startListening() {
        Intent intent = new Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            Locale.US
        );

        try {
            startActivityForResult(intent, 100);
        } catch (Exception e) {
            conversation.setText(
                "Speech recognition is unavailable on this phone."
            );
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 &&
            resultCode == RESULT_OK && data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

            if (results != null && !results.isEmpty()) {
                respond(results.get(0));
            }
        }
    }

    private void respond(String question) {
        String reply;

        String q = question.toLowerCase(Locale.US);

        if (q.contains("hello") || q.contains("hi")) {
            reply = assistant.equals("JARVIS")
                ? "Hello. JARVIS is ready to assist you."
                : "Hello! FRIDAY is happy to help you.";
        } else if (q.contains("your name")) {
            reply = "I am " + assistant +
                ", your personal AI assistant.";
        } else if (q.contains("time")) {
            reply = "The current time is " +
                new java.text.SimpleDateFormat(
                    "h:mm a", Locale.US
                ).format(new Date());
        } else {
            reply = assistant.equals("JARVIS")
                ? "I received your instruction: " + question +
                  ". Advanced AI connection will be added next."
                : "I heard you say: " + question +
                  ". I'll be ready to help with advanced AI features.";
        }

        conversation.setText(
            "YOU: " + question + "\n\n" +
            assistant + ": " + reply
        );

        if (tts != null) {
            tts.speak(
                reply,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "assistant_response"
            );
        }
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
