package com.example.voiceassistantai;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.voiceassistantai.voice.JarvisAudioEngine;
import com.example.voiceassistantai.voice.JarvisCommandProcessor;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

public class VoiceAssistantService extends Service {

    private static final String CHANNEL_ID = "AiraAssistantChannel";
    private JarvisAudioEngine audioEngine;
    private JarvisCommandProcessor commandProcessor;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isRunning = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();

        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("AIRA Voice Assistant")
                .setContentText("AIRA is actively listening in the background.")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
        } else {
            startForeground(1, notification);
        }

        commandProcessor = new JarvisCommandProcessor(this);
        audioEngine = new JarvisAudioEngine(this, new Function1<String, Unit>() {
            @Override
            public Unit invoke(String command) {
                if (command != null && !command.trim().isEmpty()) {
                    commandProcessor.processCommand(command, new Function1<String, Unit>() {
                        @Override
                        public Unit invoke(String response) {
                            audioEngine.speak(response, new Function0<Unit>() {
                                @Override
                                public Unit invoke() {
                                    startBackgroundListening();
                                    return Unit.INSTANCE;
                                }
                            });
                            return Unit.INSTANCE;
                        }
                    });
                } else {
                    handler.postDelayed(() -> startBackgroundListening(), 1000);
                }
                return Unit.INSTANCE;
            }
        });

        isRunning = true;
        startBackgroundListening();
    }

    private void startBackgroundListening() {
        if (!isRunning) return;
        SharedPreferences prefs = getSharedPreferences("aira_prefs", Context.MODE_PRIVATE);
        boolean backgroundListening = prefs.getBoolean("key_background_listening", true);
        boolean heyAiraEnabled = prefs.getBoolean("key_hey_aira_enabled", true);

        if (backgroundListening && heyAiraEnabled) {
            handler.postDelayed(() -> {
                if (isRunning && audioEngine != null) {
                    audioEngine.startListening();
                }
            }, 500);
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
        isRunning = false;
        if (audioEngine != null) {
            audioEngine.destroy();
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
