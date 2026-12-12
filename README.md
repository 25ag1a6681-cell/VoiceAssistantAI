# Aira - AI Mobile Voice Assistant (Android)

Aira is a personal iPhone Siri-like AI voice assistant for Android built with Java. It features wake-word voice activation (**"Hey Aira"**), chat bubble conversation history, Text-to-Speech voice feedback ("Yes Master, how can I help you?"), lock-screen wakeup support, and full hands-free phone control.

## Features
- **Wake Word Activation ("Hey Aira")**: Say "Hey Aira" to wake up your assistant hands-free (like Siri).
- **Voice Greeting**: Responds immediately with *"Yes Master, how can I help you?"*.
- **Lock Screen & Background Support**: Works even when your phone is locked or running in the background via a persistent foreground service.
- **Full Phone Control by Voice**:
  - **Open Any App**: Say *"Open WhatsApp"*, *"Open Instagram"*, *"Open Spotify"*, or any installed app by name.
  - **Send WhatsApp Messages**: Say *"Send WhatsApp message..."* to compose messages.
  - **Make Calls**: Say *"Call [Name or Number]"* to open the dialer or place calls.
  - **Device Controls**: Adjust Wi-Fi, Bluetooth, device settings, take photos, set alarms, or search Google.
- **ChatGPT-Style Chat UI**: Displays conversation history in clean chat bubbles.

## Getting Started
1. Clone the repository:
   ```bash
   git clone https://github.com/25ag1a6681-cell/VoiceAssistantAI.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle and run the app on an Android device or emulator with microphone support.

## Permissions
- `android.permission.RECORD_AUDIO`: Voice speech recognition.
- `android.permission.READ_CONTACTS`: Contact access for calling.
- `android.permission.CALL_PHONE`: Phone call execution.
- `android.permission.FOREGROUND_SERVICE`: Background listening service.
