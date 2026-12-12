package com.example.voiceassistantai;

import android.Manifest;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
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

    private final ActivityResultLauncher<String[]> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> startAssistantService()
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Allow app to show over lock screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }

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

        requestAppPermissions();

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.US);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Toast.makeText(this, "TTS Language not supported", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Initial welcome message from AI
        addAiMessage("Hello! I am Aira, your AI Mobile Assistant. Speak any command naturally—send WhatsApp messages, text, search YouTube, open apps, or make calls in any phrasing!");

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (!text.isEmpty()) {
                addUserMessage(text);
                etMessage.setText("");
                processCommand(text.toLowerCase());
            }
        });

        btnSpeak.setOnClickListener(v -> listen());

        // Check if triggered by shortcut voice command or wake word
        if (getIntent().hasExtra("VOICE_COMMAND")) {
            String cmd = getIntent().getStringExtra("VOICE_COMMAND");
            addUserMessage(cmd);
            processCommand(cmd);
        } else if (getIntent().getBooleanExtra("AUTO_LISTEN", false)) {
            listen();
        }
    }

    private void requestAppPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.RECORD_AUDIO);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_CONTACTS);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CALL_PHONE);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }

        if (!permissionsNeeded.isEmpty()) {
            permissionLauncher.launch(permissionsNeeded.toArray(new String[0]));
        } else {
            startAssistantService();
        }
    }

    private void startAssistantService() {
        Intent serviceIntent = new Intent(this, VoiceAssistantService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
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
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Aira is listening...");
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
        if (command.contains("hello") || command.contains("hi") || command.contains("hey")) {
            addAiMessage("Hello Master! How can I assist you today?");
        } else if (command.contains("time") || command.contains("clock")) {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR);
            int minute = calendar.get(Calendar.MINUTE);
            String amPm = calendar.get(Calendar.AM_PM) == Calendar.AM ? "AM" : "PM";
            if (hour == 0) hour = 12;
            addAiMessage("Current time is " + hour + " " + (minute == 0 ? "o 'clock" : minute) + " " + amPm);
        } else if (command.contains("whatsapp") && (command.contains("message") || command.contains("send") || command.contains("chat") || command.contains("ping") || command.contains("tell"))) {
            sendWhatsAppMessage(command);
        } else if (command.contains("sms") || command.contains("text")) {
            sendSmsMessage(command);
        } else if (command.contains("youtube") || (command.contains("play") && !command.contains("call"))) {
            searchYouTube(command);
        } else if (command.contains("call") || command.contains("dial")) {
            makeCall(command);
        } else if (command.contains("open") || command.contains("launch") || command.contains("start")) {
            openAppByName(command);
        } else if (command.contains("camera") || command.contains("photo") || command.contains("picture")) {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (intent.resolveActivity(getPackageManager()) != null) {
                addAiMessage("Opening Camera...");
                startActivity(intent);
            } else {
                addAiMessage("Camera application not available.");
            }
        } else if (command.contains("wifi")) {
            addAiMessage("Opening Wi-Fi settings...");
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        } else if (command.contains("bluetooth")) {
            addAiMessage("Opening Bluetooth settings...");
            startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
        } else if (command.contains("setting")) {
            addAiMessage("Opening Device Settings...");
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        } else if (command.contains("alarm") || command.contains("wake me up")) {
            Intent intent = new Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_MESSAGE, "Aira Assistant Alarm")
                    .putExtra(AlarmClock.EXTRA_HOUR, 8)
                    .putExtra(AlarmClock.EXTRA_MINUTES, 0);
            if (intent.resolveActivity(getPackageManager()) != null) {
                addAiMessage("Setting alarm for 8 AM...");
                startActivity(intent);
            } else {
                addAiMessage("Clock app not found.");
            }
        } else if (command.contains("search") || command.contains("google") || command.contains("find")) {
            String query = command.replace("search", "").replace("google", "").replace("find", "").trim();
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)));
            addAiMessage("Searching Google for " + (query.isEmpty() ? "anything" : query) + "...");
            startActivity(intent);
        } else {
            // Intelligent fallback: Smart Google Search for any unrecognized query or mistake
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(command)));
            addAiMessage("Searching the web for: \"" + command + "\"...");
            startActivity(intent);
        }
    }

    private void searchYouTube(String command) {
        String query = command.replace("youtube", "").replace("play", "").replace("search", "").replace("for", "").replace("on", "").trim();
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(query)));
        addAiMessage("Searching YouTube for " + (query.isEmpty() ? "videos" : query) + "...");
        startActivity(intent);
    }

    private void openAppByName(String command) {
        String appName = command.replace("open", "").replace("launch", "").replace("start", "").trim();
        if (appName.isEmpty()) {
            addAiMessage("Which app would you like me to open?");
            return;
        }

        PackageManager pm = getPackageManager();
        List<ApplicationInfo> packages = pm.getInstalledApplications(0);
        boolean found = false;

        for (ApplicationInfo packageInfo : packages) {
            String label = pm.getApplicationLabel(packageInfo).toString().toLowerCase();
            if (label.contains(appName) || appName.contains(label)) {
                Intent launchIntent = pm.getLaunchIntentForPackage(packageInfo.packageName);
                if (launchIntent != null) {
                    addAiMessage("Opening " + pm.getApplicationLabel(packageInfo) + "...");
                    startActivity(launchIntent);
                    found = true;
                    break;
                }
            }
        }

        if (!found) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(command)));
            addAiMessage("App not found. Searching web for: \"" + command + "\"...");
            startActivity(intent);
        }
    }

    private void makeCall(String command) {
        String target = command.replace("call", "").replace("dial", "").replace("phone", "").trim();
        if (target.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            addAiMessage("Opening Dialer...");
            startActivity(intent);
            return;
        }

        if (target.matches(".*\\d+.*")) {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + target));
            addAiMessage("Calling " + target + "...");
            startActivity(intent);
        } else {
            String phoneNumber = getPhoneNumberByName(target);
            if (phoneNumber != null && !phoneNumber.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber));
                addAiMessage("Calling " + target + "...");
                startActivity(intent);
            } else {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                addAiMessage("Opening dialer for " + target + "...");
                startActivity(intent);
            }
        }
    }

    private void sendWhatsAppMessage(String command) {
        String cleaned = command.replace("send", "")
                .replace("whatsapp", "")
                .replace("message", "")
                .replace("chat", "")
                .replace("ping", "")
                .replace("tell", "")
                .replace("text", "")
                .replace("to", "")
                .trim();

        String name = "";
        String messageText = "";

        if (cleaned.contains("saying")) {
            String[] parts = cleaned.split("saying");
            if (parts.length > 1) {
                messageText = parts[1].trim();
                name = parts[0].trim();
            }
        } else {
            String[] words = cleaned.split(" ", 2);
            if (words.length > 1) {
                name = words[0].trim();
                messageText = words[1].trim();
            } else {
                messageText = words[0].trim();
            }
        }

        String phoneNumber = getPhoneNumberByName(name);
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            phoneNumber = phoneNumber.replaceAll("[^\\d+]", "");
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + Uri.encode(messageText)));
            addAiMessage("Sending WhatsApp message to " + (name.isEmpty() ? "contact" : name) + "...");
            startActivity(intent);
        } else {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?text=" + Uri.encode(messageText)));
            intent.setPackage("com.whatsapp");
            addAiMessage("Opening WhatsApp with message...");
            startActivity(intent);
        }
    }

    private void sendSmsMessage(String command) {
        String cleaned = command.replace("send", "")
                .replace("sms", "")
                .replace("text", "")
                .replace("message", "")
                .replace("to", "")
                .trim();

        String name = "";
        String messageText = "";

        if (cleaned.contains("saying")) {
            String[] parts = cleaned.split("saying");
            if (parts.length > 1) {
                messageText = parts[1].trim();
                name = parts[0].trim();
            }
        } else {
            String[] words = cleaned.split(" ", 2);
            if (words.length > 1) {
                name = words[0].trim();
                messageText = words[1].trim();
            } else {
                messageText = words[0].trim();
            }
        }

        String phoneNumber = getPhoneNumberByName(name);
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            phoneNumber = phoneNumber.replaceAll("[^\\d+]", "");
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phoneNumber));
            intent.putExtra("sms_body", messageText);
            addAiMessage("Sending SMS to " + (name.isEmpty() ? "contact" : name) + "...");
            startActivity(intent);
        } else {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("sms:" + (name.matches(".*\\d+.*") ? name : "")));
            addAiMessage("Opening SMS app...");
            startActivity(intent);
        }
    }

    private String getPhoneNumberByName(String contactName) {
        if (contactName == null || contactName.isEmpty()) return null;
        String phoneNumber = null;
        try {
            Cursor cursor = getContentResolver().query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    null,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " LIKE ?",
                    new String[]{"%" + contactName + "%"},
                    null
            );
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    int numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                    if (numberIndex != -1) {
                        phoneNumber = cursor.getString(numberIndex);
                    }
                }
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return phoneNumber;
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
