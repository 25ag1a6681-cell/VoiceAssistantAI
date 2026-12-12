package com.example.voiceassistantai;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class VoiceActionActivity extends AppCompatActivity {

    private TextToSpeech tts;
    private SpeechRecognizer speechRecognizer;
    private boolean isListening = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(android.R.style.Theme_Translucent_NoTitleBar);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                speak("Yes Master, how can I help you?");
                new Handler(Looper.getMainLooper()).postDelayed(this::startVoiceRecognition, 1200);
            } else {
                startVoiceRecognition();
            }
        });
    }

    private void startVoiceRecognition() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {
                    isListening = true;
                }

                @Override
                public void onBeginningOfSpeech() {}

                @Override
                public void onRmsChanged(float rmsdB) {}

                @Override
                public void onBufferReceived(byte[] buffer) {}

                @Override
                public void onEndOfSpeech() {}

                @Override
                public void onError(int error) {
                    isListening = false;
                    speakAndFinish("I didn't catch that. Please try again.");
                }

                @Override
                public void onResults(Bundle results) {
                    isListening = false;
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        String command = matches.get(0);
                        processCommand(command);
                    } else {
                        speakAndFinish("I didn't catch that.");
                    }
                }

                @Override
                public void onPartialResults(Bundle partialResults) {}

                @Override
                public void onEvent(int eventType, Bundle params) {}
            });

            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Jarvis is listening...");
            // 10-Second Silence Timeout & Robust Speech Handling
            intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 10000L);
            intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 10000L);
            intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 10000L);

            speechRecognizer.startListening(intent);
        } else {
            Toast.makeText(this, "Speech recognition not available", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void processCommand(String rawCommand) {
        String normalized = NormalizationUtils.normalizeCommand(rawCommand);

        // Multi-Step Command Execution (separated by "and", ",", "then", "apram", "pinbe")
        if (normalized.contains(" and ") || normalized.contains(",") || normalized.contains(" then ") || normalized.contains(" apram ") || normalized.contains(" pinbe ")) {
            String[] steps = normalized.split(" and |, | then | apram | pinbe ");
            for (String step : steps) {
                String subCmd = step.trim();
                if (!subCmd.isEmpty()) {
                    ActionResult result = ActionRegistry.executeAction(this, subCmd);
                    if (result.getIntent() != null) {
                        try {
                            startActivity(result.getIntent());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
            speakAndFinish("All actions executed successfully.");
        } else {
            ActionResult result = ActionRegistry.executeAction(this, normalized);
            if (result.getIntent() != null) {
                try {
                    startActivity(result.getIntent());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            speakAndFinish(result.getMessage());
        }
    }

    private void speakAndFinish(String message) {
        if (tts != null) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, null);
            new Handler(Looper.getMainLooper()).postDelayed(this::finish, 2500);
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
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
