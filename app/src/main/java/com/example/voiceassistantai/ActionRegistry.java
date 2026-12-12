package com.example.voiceassistantai;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.provider.AlarmClock;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.telecom.TelecomManager;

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
        } else if (command.contains("answer call") || command.contains("pick up")) {
            return answerCall(context);
        } else if (command.contains("end call") || command.contains("hang up") || command.contains("disconnect")) {
            return endCall(context);
        } else if (command.contains("speaker on")) {
            return setSpeakerphone(context, true);
        } else if (command.contains("speaker off")) {
            return setSpeakerphone(context, false);
        } else if (command.contains("mute call") || command.contains("mute")) {
            return setMicrophoneMute(context, true);
        } else if (command.contains("unmute call") || command.contains("unmute")) {
            return setMicrophoneMute(context, false);
        } else if (command.contains("add call") || command.contains("merge calls") || command.contains("conference")) {
            return manageConferenceCall(context);
        } else if (command.contains("clear recent apps") || command.contains("clear recents")) {
            return clearRecentApps();
        } else if (command.equals("home") || command.contains("go home")) {
            return goHome();
        } else if (command.equals("back") || command.contains("go back")) {
            return goBack();
        } else if (command.contains("recent apps")) {
            return showRecents();
        } else if (command.contains("close ") || command.contains("exit ")) {
            return closeApp(context, command);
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
            ActionResult appResult = openAppByName(context, "open " + command);
            if (appResult.isSuccess() && appResult.getIntent() != null) {
                return appResult;
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(command)));
            return new ActionResult(true, "Searching the web for: \"" + command + "\"...", intent);
        }
    }

    private static ActionResult answerCall(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                TelecomManager tm = (TelecomManager) context.getSystemService(Context.TELECOM_SERVICE);
                if (tm != null) {
                    tm.acceptRingingCall();
                    return new ActionResult(true, "Answering incoming call...", null);
                }
            } catch (SecurityException e) {
                return new ActionResult(false, "Permission missing to answer call.", null);
            }
        }
        return new ActionResult(false, "Call answering requires Android 8.0+", null);
    }

    private static ActionResult endCall(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                TelecomManager tm = (TelecomManager) context.getSystemService(Context.TELECOM_SERVICE);
                if (tm != null) {
                    boolean success = tm.endCall();
                    return new ActionResult(success, success ? "Ending call..." : "No active call to end.", null);
                }
            } catch (SecurityException e) {
                return new ActionResult(false, "Permission missing to end call.", null);
            }
        }
        return new ActionResult(false, "Ending call programmatically requires Android 9.0+", null);
    }

    private static ActionResult setSpeakerphone(Context context, boolean on) {
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.setSpeakerphoneOn(on);
                return new ActionResult(true, "Speakerphone " + (on ? "turned on" : "turned off") + ".", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ActionResult(false, "Failed to adjust speakerphone.", null);
    }

    private static ActionResult setMicrophoneMute(Context context, boolean mute) {
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.setMicrophoneMute(mute);
                return new ActionResult(true, "Microphone " + (mute ? "muted" : "unmuted") + ".", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ActionResult(false, "Failed to adjust microphone mute state.", null);
    }

    private static ActionResult manageConferenceCall(Context context) {
        try {
            TelecomManager tm = (TelecomManager) context.getSystemService(Context.TELECOM_SERVICE);
            if (tm != null) {
                tm.showInCallScreen(false);
                return new ActionResult(true, "Opening In-Call screen for conference management...", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ActionResult(true, "Opening dialer / in-call screen...", new Intent(Intent.ACTION_DIAL));
    }

    private static ActionResult clearRecentApps() {
        if (AiraAccessibilityService.instance != null) {
            AiraAccessibilityService.instance.clearRecentApps();
            return new ActionResult(true, "Clearing recent apps...", null);
        }
        return new ActionResult(false, "Accessibility Service is not enabled. Please enable it in Settings.", null);
    }

    private static ActionResult goHome() {
        if (AiraAccessibilityService.instance != null) {
            AiraAccessibilityService.instance.performHome();
            return new ActionResult(true, "Going home...", null);
        }
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return new ActionResult(true, "Going home...", intent);
    }

    private static ActionResult goBack() {
        if (AiraAccessibilityService.instance != null) {
            AiraAccessibilityService.instance.performBack();
            return new ActionResult(true, "Going back...", null);
        }
        return new ActionResult(false, "Accessibility Service not enabled for back action.", null);
    }

    private static ActionResult showRecents() {
        if (AiraAccessibilityService.instance != null) {
            AiraAccessibilityService.instance.performRecents();
            return new ActionResult(true, "Opening recent apps...", null);
        }
        return new ActionResult(false, "Accessibility Service not enabled for recent apps.", null);
    }

    private static ActionResult closeApp(Context context, String command) {
        String appName = command.replace("close", "").replace("exit", "").replace("app", "").trim();
        if (AiraAccessibilityService.instance != null) {
            AiraAccessibilityService.instance.performHome();
            return new ActionResult(true, "Closed " + (appName.isEmpty() ? "app" : appName) + ".", null);
        }
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return new ActionResult(true, "Closing app...", intent);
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
