package com.example.voiceassistantai;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView txtResult;
    Button btnSpeak;
    TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtResult = findViewById(R.id.txtResult);
        btnSpeak = findViewById(R.id.btnSpeak);

        tts = new TextToSpeech(this, status -> {
            if(status == TextToSpeech.SUCCESS){
                tts.setLanguage(Locale.US);
            }
        });

        btnSpeak.setOnClickListener(v -> listen());
    }

    private void listen() {

        Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        startActivityForResult(intent,100);
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(
                requestCode,
                resultCode,
                data);

        if(requestCode == 100 && data != null){

            ArrayList<String> result =
                    data.getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS);

            String command = result.get(0).toLowerCase();

            txtResult.setText(command);

            processCommand(command);
        }
    }

    private void processCommand(String command){

        if(command.contains("hello")){

            speak("Hello, how can I help you");

        }else if(command.contains("time")){

            Calendar calendar =
                    Calendar.getInstance();

            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            speak("Current time is "
                    + hour + " " + minute);

        }else if(command.contains("open whatsapp")){

            Intent launch =
                    getPackageManager()
                            .getLaunchIntentForPackage(
                                    "com.whatsapp");

            if(launch != null){
                startActivity(launch);
                speak("Opening WhatsApp");
            }

        }else{

            speak("Sorry I did not understand");
        }
    }

    private void speak(String message){

        tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                null);
    }
}
