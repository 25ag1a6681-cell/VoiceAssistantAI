package com.example.voiceassistantai;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class VoiceActionActivity extends AppCompatActivity {

    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(android.R.style.Theme_Translucent_NoTitleBar);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                speak("Yes Master, how can I help you?");
                new android.os.Handler(getMainLooper()).postDelayed(this::startVoiceRecognition, 1200);
            } else {
                startVoiceRecognition();
            }
        });
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Aira is listening...");
        try {
            startActivityForResult(intent, 200);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition not supported", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 200 && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String command = result.get(0).toLowerCase();
                processCommand(command);
                return;
            }
        }
        finish();
    }

    private void processCommand(String command) {
        // Normalize pronunciation, Tanglish, and slang
        command = command.replace("what's up", "whatsapp")
                .replace("whtsup", "whatsapp")
                .replace("whats up", "whatsapp")
                .replace("you tube", "youtube")
                .replace("youtub", "youtube")
                .replace("instagaram", "instagram")
                .replace("insta", "instagram")
                .replace("chey", "open")
                .replace("pampinchu", "send")
                .replace("chupinchu", "open")
                .replace("penchu", "increase");

        // Handle multi-step commands
        if (command.contains(" and ") || command.contains(",")) {
            String[] steps = command.split(" and |,");
            for (String step : steps) {
                String subCmd = step.trim();
                if (!subCmd.isEmpty()) {
                    executeSingleCommand(subCmd);
                }
            }
            return;
        }

        executeSingleCommand(command);
    }

    private void executeSingleCommand(String command) {
        if (command.contains("hello") || command.contains("hi") || command.contains("hey")) {
            speakAndFinish("Hello Master! Task executed.");
        } else if (command.contains("time") || command.contains("clock")) {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR);
            int minute = calendar.get(Calendar.MINUTE);
            String amPm = calendar.get(Calendar.AM_PM) == Calendar.AM ? "AM" : "PM";
            if (hour == 0) hour = 12;
            speakAndFinish("Current time is " + hour + " " + (minute == 0 ? "o 'clock" : minute) + " " + amPm);
        } else if (command.contains("instagram")) {
            handleInstagramCommand(command);
        } else if (command.contains("shorts") || command.contains("youtube shorts")) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/shorts"));
            speakAndFinish("Opening YouTube Shorts...");
            startActivity(intent);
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
                speakAndFinish("Opening Camera...");
                startActivity(intent);
            } else {
                speakAndFinish("Camera application not available.");
            }
        } else if (command.contains("wifi")) {
            speakAndFinish("Opening Wi-Fi settings...");
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        } else if (command.contains("bluetooth")) {
            speakAndFinish("Opening Bluetooth settings...");
            startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
        } else if (command.contains("setting")) {
            speakAndFinish("Opening Device Settings...");
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        } else if (command.contains("alarm") || command.contains("wake me up")) {
            Intent intent = new Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_MESSAGE, "Aira Assistant Alarm")
                    .putExtra(AlarmClock.EXTRA_HOUR, 8)
                    .putExtra(AlarmClock.EXTRA_MINUTES, 0);
            if (intent.resolveActivity(getPackageManager()) != null) {
                speakAndFinish("Setting alarm for 8 AM...");
                startActivity(intent);
            } else {
                speakAndFinish("Clock app not found.");
            }
        } else if (command.contains("search") || command.contains("google") || command.contains("find")) {
            String query = command.replace("search", "").replace("google", "").replace("find", "").trim();
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)));
            speakAndFinish("Searching Google for " + (query.isEmpty() ? "anything" : query) + "...");
            startActivity(intent);
        } else {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(command)));
            speakAndFinish("Searching the web for: \"" + command + "\"...");
            startActivity(intent);
        }
    }

    private void handleInstagramCommand(String command) {
        if (command.contains("reel") || command.contains("reels")) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("instagram://reels"));
            intent.setPackage("com.instagram.android");
            if (intent.resolveActivity(getPackageManager()) != null) {
                speakAndFinish("Opening Instagram Reels...");
                startActivity(intent);
            } else {
                openAppByName("instagram");
            }
        } else if (command.contains("story") || command.contains("stories")) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("instagram://story-camera"));
            intent.setPackage("com.instagram.android");
            if (intent.resolveActivity(getPackageManager()) != null) {
                speakAndFinish("Opening Instagram Stories...");
                startActivity(intent);
            } else {
                openAppByName("instagram");
            }
        } else if (command.contains("chat") || command.contains("message")) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("instagram://direct-inbox"));
            intent.setPackage("com.instagram.android");
            if (intent.resolveActivity(getPackageManager()) != null) {
                speakAndFinish("Opening Instagram Chats...");
                startActivity(intent);
            } else {
                openAppByName("instagram");
            }
        } else {
            openAppByName("instagram");
        }
    }

    private void searchYouTube(String command) {
        String query = command.replace("youtube", "").replace("play", "").replace("search", "").replace("for", "").replace("on", "").trim();
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(query)));
        speakAndFinish("Searching YouTube for " + (query.isEmpty() ? "videos" : query) + "...");
        startActivity(intent);
    }

    private void openAppByName(String command) {
        String appName = command.replace("open", "").replace("launch", "").replace("start", "").trim();
        if (appName.isEmpty()) {
            speakAndFinish("Which app would you like me to open?");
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
                    speakAndFinish("Opening " + pm.getApplicationLabel(packageInfo) + "...");
                    startActivity(launchIntent);
                    found = true;
                    break;
                }
            }
        }

        if (!found) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(command)));
            speakAndFinish("App not found. Searching web for: \"" + command + "\"...");
            startActivity(intent);
        }
    }

    private void makeCall(String command) {
        String target = command.replace("call", "").replace("dial", "").replace("phone", "").trim();
        if (target.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            speakAndFinish("Opening Dialer...");
            startActivity(intent);
            return;
        }

        if (target.matches(".*\\d+.*")) {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + target));
            speakAndFinish("Calling " + target + "...");
            startActivity(intent);
        } else {
            String phoneNumber = getPhoneNumberByName(target);
            if (phoneNumber != null && !phoneNumber.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber));
                speakAndFinish("Calling " + target + "...");
                startActivity(intent);
            } else {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                speakAndFinish("Opening dialer for " + target + "...");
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
            speakAndFinish("Sending WhatsApp message to " + (name.isEmpty() ? "contact" : name) + "...");
            startActivity(intent);
        } else {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?text=" + Uri.encode(messageText)));
            intent.setPackage("com.whatsapp");
            speakAndFinish("Opening WhatsApp with message...");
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
            speakAndFinish("Sending SMS to " + (name.isEmpty() ? "contact" : name) + "...");
            startActivity(intent);
        } else {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("sms:" + (name.matches(".*\\d+.*") ? name : "")));
            speakAndFinish("Opening SMS app...");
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

    private void speakAndFinish(String message) {
        if (tts != null) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, null);
            new android.os.Handler(getMainLooper()).postDelayed(this::finish, 2000);
        } else {
            finish();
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
