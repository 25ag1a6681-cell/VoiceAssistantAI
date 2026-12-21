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
                .setContentTitle("AIRA Voice Assistant (Gemini Live)")
                .setContentText("AIRA is running in Gemini Live real-time conversational mode.")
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

        // Separate Low-Power Standby Wake-Word Detection from Full Command Recognition
        audioEngine = new JarvisAudioEngine(
                this,
                () -> {
                    // Wake Word Detected in Standby
                    handleWakeWordDetected();
                    return Unit.INSTANCE;
                },
                command -> {
                    // Command Result callback
                    return Unit.INSTANCE;
                }
        );

        isRunning = true;
        startStandbyMode();
    }

    private void handleWakeWordDetected() {
        if (!isRunning) return;
        // 1. Standby listener is already paused/released by JarvisAudioEngine on wake word detection.
        // 2. Play short acoustic feedback and enter Gemini Live continuous conversational session loop
        audioEngine.speak("Yes, Master?", () -> {
            startConversationalTurn();
            return Unit.INSTANCE;
        });
    }

    private void startConversationalTurn() {
        if (!isRunning) return;
        // 3. Open full command recognition session with 10-second silence timeout & Barge-In support
        audioEngine.startCommandListening(command -> {
            if (command != null && !command.trim().isEmpty()) {
                commandProcessor.processCommand(command, response -> {
                    // 4. Speak response and automatically continue Gemini Live conversational session loop for follow-ups
                    audioEngine.speak(response, () -> {
                        startConversationalTurn();
                        return Unit.INSTANCE;
                    });
                    return Unit.INSTANCE;
                });
            } else {
                // If silence or no command recognized, gracefully return to low-power standby detection
                audioEngine.speak("I am standing by. Say Hey AIRA whenever you need me.", () -> {
                    startStandbyMode();
                    return Unit.INSTANCE;
                });
            }
            return Unit.INSTANCE;
        });
    }

    private void startStandbyMode() {
        if (!isRunning) return;
        SharedPreferences prefs = getSharedPreferences("aira_prefs", Context.MODE_PRIVATE);
        boolean backgroundListening = prefs.getBoolean("key_background_listening", true);
        boolean heyAiraEnabled = prefs.getBoolean("key_hey_aira_enabled", true);

        if (backgroundListening && heyAiraEnabled) {
            handler.postDelayed(() -> {
                if (isRunning && audioEngine != null) {
                    audioEngine.startStandbyListening();
                }
            }, 500);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "AIRA Gemini Live Voice Assistant Service",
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
