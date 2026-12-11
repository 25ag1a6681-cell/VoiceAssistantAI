# Voice Assistant AI (Android)

An Android Voice Assistant application built with Java, featuring speech-to-text recognition, text-to-speech feedback, and voice commands (greeting, checking current time, and opening WhatsApp).

## Features
- **Speech Recognition**: Listen to user voice commands using Android's built-in `RecognizerIntent`.
- **Text-to-Speech (TTS)**: Voice responses feedback to user commands.
- **Voice Commands**:
  - *"Hello"* -> Greets the user.
  - *"Time"* -> Speaks the current time.
  - *"Open WhatsApp"* -> Launches WhatsApp (with Android 11+ package visibility query support).
- **Modern Android Support**: Configured for Android SDK 37 (API 24+ minSdk), Material Components, and AppCompat.

## Getting Started
1. Clone the repository:
   ```bash
   git clone https://github.com/25ag1a6681-cell/VoiceAssistantAI.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle and run the app on an Android device or emulator with microphone support and Google App installed (for speech recognition).

## Permissions
- `android.permission.RECORD_AUDIO`: Required to record audio for voice recognition.
