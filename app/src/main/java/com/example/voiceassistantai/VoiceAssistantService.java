package com.example.voiceassistantai;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.voiceassistantai.voice.JarvisAssistantManager;

public class VoiceAssistantService extends Service {

    private static final String CHANNEL_ID = "AiraAssistantChannel";
    private JarvisAssistantManager assistantManager;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();

        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("AIRA Voice Assistant")
                .setContentText("AIRA is ready & listening in background.")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pendingIntent)
                .build();

        startForeground(1, notification);

        assistantManager = new JarvisAssistantManager(this);
        checkAndListen();
    }

    private void checkAndListen() {
        SharedPreferences prefs = getSharedPreferences("aira_prefs", Context.MODE_PRIVATE);
        boolean backgroundListening = prefs.getBoolean("key_background_listening", true);
        boolean heyAiraEnabled = prefs.getBoolean("key_hey_aira_enabled", true);

        if (backgroundListening && heyAiraEnabled) {
            // Background service standby for wake word or hotword activation
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "AIRA Voice Assistant Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    @Override
    public void onDestroy() {
        if (assistantManager != null) {
            assistantManager.destroy();
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
