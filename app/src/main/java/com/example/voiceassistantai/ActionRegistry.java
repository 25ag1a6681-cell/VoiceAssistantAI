package com.example.voiceassistantai;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.AlarmClock;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.Settings;

import java.util.Calendar;
import java.util.List;

public class ActionRegistry {

    public static ActionResult executeAction(Context context, String rawCommand) {
        String command = NormalizationUtils.normalizeCommand(rawCommand);

        if (command.contains("hello") || command.contains("hi") || command.contains("hey")) {
            return new ActionResult(true, "Hello Master! How can I assist you today?", null);
        } else if (command.contains("time") || command.contains("clock")) {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR);
            int minute = calendar.get(Calendar.MINUTE);
            String amPm = calendar.get(Calendar.AM_PM) == Calendar.AM ? "AM" : "PM";
            if (hour == 0) hour = 12;
            String timeStr = "Current time is " + hour + " " + (minute == 0 ? "o 'clock" : minute) + " " + amPm;
            return new ActionResult(true, timeStr, null);
        } else if (command.contains("instagram")) {
            return handleInstagramCommand(context, command);
        } else if (command.contains("shorts") || command.contains("youtube shorts")) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/shorts"));
            return new ActionResult(true, "Opening YouTube Shorts...", intent);
        } else if (command.contains("whatsapp") && (command.contains("message") || command.contains("send") || command.contains("chat") || command.contains("ping") || command.contains("tell"))) {
            return sendWhatsAppMessage(context, command);
        } else if (command.contains("sms") || command.contains("text")) {
            return sendSmsMessage(context, command);
        } else if (command.contains("youtube") || (command.contains("play") && !command.contains("call"))) {
            return searchYouTube(command);
        } else if (command.contains("call") || command.contains("dial")) {
            return makeCall(context, command);
        } else if (command.contains("open") || command.contains("launch") || command.contains("start")) {
            return openAppByName(context, command);
        } else if (command.contains("camera") || command.contains("photo") || command.contains("picture")) {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                return new ActionResult(true, "Opening Camera...", intent);
            } else {
                return new ActionResult(false, "Camera application not available.", null);
            }
        } else if (command.contains("wifi")) {
            Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
            return new ActionResult(true, "Opening Wi-Fi settings...", intent);
        } else if (command.contains("bluetooth")) {
            Intent intent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
            return new ActionResult(true, "Opening Bluetooth settings...", intent);
        } else if (command.contains("setting")) {
            Intent intent = new Intent(Settings.ACTION_SETTINGS);
            return new ActionResult(true, "Opening Device Settings...", intent);
        } else if (command.contains("alarm") || command.contains("wake me up")) {
            Intent intent = new Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_MESSAGE, "Jarvis Assistant Alarm")
                    .putExtra(AlarmClock.EXTRA_HOUR, 8)
                    .putExtra(AlarmClock.EXTRA_MINUTES, 0);
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                return new ActionResult(true, "Setting alarm for 8 AM...", intent);
            } else {
                return new ActionResult(false, "Clock app not found.", null);
            }
        } else if (command.contains("search") || command.contains("google") || command.contains("find")) {
            String query = command.replace("search", "").replace("google", "").replace("find", "").trim();
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)));
            return new ActionResult(true, "Searching Google for " + (query.isEmpty() ? "anything" : query) + "...", intent);
        } else {
            // Universal Fallback: check if command matches any installed app name before falling back to web search
            ActionResult appResult = openAppByName(context, "open " + command);
            if (appResult.isSuccess() && appResult.getIntent() != null) {
                return appResult;
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(command)));
            return new ActionResult(true, "Searching the web for: \"" + command + "\"...", intent);
        }
    }

    private static ActionResult handleInstagramCommand(Context context, String command) {
        if (command.contains("reel") || command.contains("reels")) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("instagram://reels"));
            intent.setPackage("com.instagram.android");
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                return new ActionResult(true, "Opening Instagram Reels...", intent);
            }
        } else if (command.contains("story") || command.contains("stories")) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("instagram://story-camera"));
            intent.setPackage("com.instagram.android");
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                return new ActionResult(true, "Opening Instagram Stories...", intent);
            }
        } else if (command.contains("chat") || command.contains("message")) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("instagram://direct-inbox"));
            intent.setPackage("com.instagram.android");
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                return new ActionResult(true, "Opening Instagram Chats...", intent);
            }
        }
        return openAppByName(context, "instagram");
    }

    private static ActionResult searchYouTube(String command) {
        String query = command.replace("youtube", "").replace("play", "").replace("search", "").replace("for", "").replace("on", "").trim();
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(query)));
        return new ActionResult(true, "Searching YouTube for " + (query.isEmpty() ? "videos" : query) + "...", intent);
    }

    private static ActionResult openAppByName(Context context, String command) {
        String appName = command.replace("open", "").replace("launch", "").replace("start", "").trim();
        if (appName.isEmpty()) {
            return new ActionResult(false, "Which app would you like me to open?", null);
        }

        PackageManager pm = context.getPackageManager();
        List<ApplicationInfo> packages = pm.getInstalledApplications(0);

        for (ApplicationInfo packageInfo : packages) {
            String label = pm.getApplicationLabel(packageInfo).toString().toLowerCase();
            if (label.contains(appName) || appName.contains(label)) {
                Intent launchIntent = pm.getLaunchIntentForPackage(packageInfo.packageName);
                if (launchIntent != null) {
                    return new ActionResult(true, "Opening " + pm.getApplicationLabel(packageInfo) + "...", launchIntent);
                }
            }
        }

        return new ActionResult(false, "App not found: " + appName, null);
    }

    private static ActionResult makeCall(Context context, String command) {
        String target = command.replace("call", "").replace("dial", "").replace("phone", "").trim();
        if (target.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            return new ActionResult(true, "Opening Dialer...", intent);
        }

        if (target.matches(".*\\d+.*")) {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + target));
            return new ActionResult(true, "Calling " + target + "...", intent);
        } else {
            String phoneNumber = getPhoneNumberByName(context, target);
            if (phoneNumber != null && !phoneNumber.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber));
                return new ActionResult(true, "Calling " + target + "...", intent);
            } else {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                return new ActionResult(false, "Opening dialer for " + target + "...", intent);
            }
        }
    }

    private static ActionResult sendWhatsAppMessage(Context context, String command) {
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

        String phoneNumber = getPhoneNumberByName(context, name);
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            phoneNumber = phoneNumber.replaceAll("[^\\d+]", "");
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + Uri.encode(messageText)));
            return new ActionResult(true, "Sending WhatsApp message to " + (name.isEmpty() ? "contact" : name) + "...", intent);
        } else {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?text=" + Uri.encode(messageText)));
            intent.setPackage("com.whatsapp");
            return new ActionResult(true, "Opening WhatsApp with message...", intent);
        }
    }

    private static ActionResult sendSmsMessage(Context context, String command) {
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

        String phoneNumber = getPhoneNumberByName(context, name);
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            phoneNumber = phoneNumber.replaceAll("[^\\d+]", "");
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phoneNumber));
            intent.putExtra("sms_body", messageText);
            return new ActionResult(true, "Sending SMS to " + (name.isEmpty() ? "contact" : name) + "...", intent);
        } else {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("sms:" + (name.matches(".*\\d+.*") ? name : "")));
            return new ActionResult(true, "Opening SMS app...", intent);
        }
    }

    private static String getPhoneNumberByName(Context context, String contactName) {
        if (contactName == null || contactName.isEmpty()) return null;
        String phoneNumber = null;
        try {
            Cursor cursor = context.getContentResolver().query(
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
}
