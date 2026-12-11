package com.example.voiceassistantai;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewChat;
    private EditText etMessage;
    private Button btnSend, btnSpeak;
    private TextToSpeech tts;
    private List<ChatMessage> messageList;
    private ChatAdapter chatAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerViewChat = findViewById(R.id.recyclerViewChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnSpeak = findViewById(R.id.btnSpeak);

        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerViewChat.setLayoutManager(layoutManager);
        recyclerViewChat.setAdapter(chatAdapter);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.US);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Toast.makeText(this, "TTS Language not supported", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Initial welcome message from AI
        addAiMessage("Hello! I am your AI Mobile Assistant. I can control apps, settings, alarms, camera, and answer questions. How can I help you?");

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (!text.isEmpty()) {
                addUserMessage(text);
                etMessage.setText("");
                processCommand(text.toLowerCase());
            }
        });

        btnSpeak.setOnClickListener(v -> listen());
    }

    private void addUserMessage(String message) {
        messageList.add(new ChatMessage(message, true));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        recyclerViewChat.scrollToPosition(messageList.size() - 1);
    }

    private void addAiMessage(String message) {
        messageList.add(new ChatMessage(message, false));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        recyclerViewChat.scrollToPosition(messageList.size() - 1);
        speak(message);
    }

    private void listen() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Give a command or ask something...");
        try {
            startActivityForResult(intent, 100);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition not supported on this device", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String command = result.get(0);
                addUserMessage(command);
                processCommand(command.toLowerCase());
            } else {
                addAiMessage("I didn't catch that. Please try again.");
            }
        }
    }

    private void processCommand(String command) {
        if (command.contains("hello") || command.contains("hi")) {
            addAiMessage("Hello! How can I assist you with your device today?");
        } else if (command.contains("time")) {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR);
            int minute = calendar.get(Calendar.MINUTE);
            String amPm = calendar.get(Calendar.AM_PM) == Calendar.AM ? "AM" : "PM";
            if (hour == 0) hour = 12;
            addAiMessage("Current time is " + hour + " " + (minute == 0 ? "o 'clock" : minute) + " " + amPm);
        } else if (command.contains("open whatsapp")) {
            Intent launch = getPackageManager().getLaunchIntentForPackage("com.whatsapp");
            if (launch != null) {
                addAiMessage("Opening WhatsApp...");
                startActivity(launch);
            } else {
                addAiMessage("WhatsApp is not installed on this device.");
            }
        } else if (command.contains("open youtube")) {
            Intent launch = getPackageManager().getLaunchIntentForPackage("com.google.android.youtube");
            if (launch != null) {
                addAiMessage("Opening YouTube...");
                startActivity(launch);
            } else {
                addAiMessage("YouTube is not installed on this device.");
            }
        } else if (command.contains("open camera") || command.contains("take photo")) {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (intent.resolveActivity(getPackageManager()) != null) {
                addAiMessage("Opening Camera...");
                startActivity(intent);
            } else {
                addAiMessage("Camera application not available.");
            }
        } else if (command.contains("wifi settings") || command.contains("open wifi")) {
            addAiMessage("Opening Wi-Fi settings...");
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        } else if (command.contains("bluetooth settings") || command.contains("open bluetooth")) {
            addAiMessage("Opening Bluetooth settings...");
            startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
        } else if (command.contains("device settings") || command.contains("open settings")) {
            addAiMessage("Opening Device Settings...");
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        } else if (command.contains("set alarm")) {
            Intent intent = new Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_MESSAGE, "Voice Assistant Alarm")
                    .putExtra(AlarmClock.EXTRA_HOUR, 8)
                    .putExtra(AlarmClock.EXTRA_MINUTES, 0);
            if (intent.resolveActivity(getPackageManager()) != null) {
                addAiMessage("Setting alarm for 8 AM...");
                startActivity(intent);
            } else {
                addAiMessage("Clock app not found.");
            }
        } else if (command.contains("search") || command.contains("google")) {
            String query = command.replace("search", "").replace("google", "").trim();
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)));
            addAiMessage("Searching Google for " + (query.isEmpty() ? "anything" : query) + "...");
            startActivity(intent);
        } else if (command.contains("call")) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            addAiMessage("Opening Dialer...");
            startActivity(intent);
        } else if (command.contains("who are you") || command.contains("what can you do")) {
            addAiMessage("I am your mobile control AI assistant! I can open apps like WhatsApp or YouTube, adjust settings (Wi-Fi, Bluetooth), take photos, set alarms, make calls, search Google, and chat with you.");
        } else {
            addAiMessage("I understand: \"" + command + "\". You can ask me to open apps, change settings, set alarms, or search the web!");
        }
    }

    private void speak(String message) {
        if (tts != null) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, null);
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
