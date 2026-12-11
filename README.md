# ChatGPT Voice Assistant (Android)

A ChatGPT-style conversational Android application built with Java, featuring a chat message history UI (RecyclerView chat bubbles), text input, voice-to-text speech recognition, Text-to-Speech (TTS) voice responses, and smart conversational AI commands.

## Features
- **Conversational Chat UI**: Chat bubbles interface displaying conversation history between User and AI Assistant.
- **Dual Input Modes**:
  - Type messages using the keyboard and Send button.
  - Speak queries using the voice microphone button (Speech-to-Text).
- **Text-to-Speech (TTS)**: AI responses are spoken aloud automatically.
- **Smart AI Commands**:
  - *"Hello / Hi"* -> Friendly AI greeting.
  - *"Time"* -> Announces the current time.
  - *"Open WhatsApp"* -> Launches WhatsApp.
  - General conversational responses.
- **Modern Android Support**: Configured for Android SDK 37 (API 24+ minSdk), Material Components, and AppCompat.

## Getting Started
1. Clone the repository:
   ```bash
   git clone https://github.com/25ag1a6681-cell/VoiceAssistantAI.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle and run the app on an Android device or emulator with microphone support.

## Permissions
- `android.permission.RECORD_AUDIO`: Required for voice speech recognition.
