# Jarvis - Advanced AI Mobile Voice Assistant (Android)

Jarvis is a cutting-edge, enterprise-grade AI voice assistant for Android built with Java, Kotlin, and Jetpack components. Designed to rival top-tier virtual assistants, Jarvis operates seamlessly in the background, handles multi-step chained commands, supports robust Tanglish and regional accent pronunciation correction, features advanced telecom call management, application navigation, accessibility gesture control, a 10-second silence timeout speech engine, and utilizes a centralized modular `ActionRegistry` for executing system and app automation tasks without disrupting foreground applications.

---

## Key Bug Fixes & Architectural Enhancements

1. **Fix Bug 1 (Black Screen / UI Switching)**:
   - Configured `VoiceActionActivity` with `@android:style/Theme.Translucent.NoTitleBar`, `android:excludeFromRecents="true"`, and `android:taskAffinity=""`.
   - Ensures voice recognition and assistant triggers operate non-disruptively without flashing a blank/black screen or forcing navigation away from the user's currently active foreground app (WhatsApp, YouTube, Instagram, etc.).

2. **Fix Bug 2 (10-Second Silence Timeout)**:
   - Configured `SpeechRecognizer` and `RecognizerIntent` in both `MainActivity` and `VoiceActionActivity` with extended silence threshold extras (`EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS`, `EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS`, `EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS`) set to `10000L` (10 seconds), preventing premature microphone cutoffs.

3. **Fix Bug 3 (Advanced Command Understanding & Multilingual/Tanglish)**:
   - Expanded `NormalizationUtils` and `ActionRegistry` to handle universal app control, phonetic correction for mispronounced words (`"what's up"`, `"you tube"`, `"instagaram"`), Tanglish/regional slang (`"open chey"`, `"pampinchu"`, `"penchu"`, `"apram"`, `"call lift chey"`, `"call end chey"`, `"app close chey"`), and multi-step command chaining (`and`, `,`, `then`, `apram`, `pinbe`).

4. **New Advanced Features (Telecom & Accessibility)**:
   - **Incoming Call Management & Conference Calls**: Answering ringing calls (`TelecomManager.acceptRingingCall()`), ending/hanging up active calls (`TelecomManager.endCall()`), speakerphone control (`AudioManager.setSpeakerphoneOn`), microphone muting (`AudioManager.setMicrophoneMute`), and conference/merge call screen launching (`TelecomManager.showInCallScreen`).
   - **Application Management & Navigation**: System-wide accessibility navigation (`GLOBAL_ACTION_HOME`, `GLOBAL_ACTION_BACK`, `GLOBAL_ACTION_RECENTS`), automated clearing of recent apps, and app closing without interrupting foreground tasks.

5. **Gradle Build Verification**:
   - Cleanly compiles with zero errors using Gradle build (`app:assembleDebug`).

---

## Complete Table of Contents (45 Master Points)

1. [Project Overview & Introduction](#1-project-overview--introduction)
2. [Architecture & Design Principles](#2-architecture--design-principles)
3. [Prerequisites & System Requirements](#3-prerequisites--system-requirements)
4. [Cloning & Importing Project into Android Studio](#4-cloning--importing-project-into-android-studio)
5. [Gradle Sync & Build Configuration](#5-gradle-sync--build-configuration)
6. [Application Namespace & Package ID](#6-application-namespace--package-id)
7. [Manifest Permissions Configuration](#7-manifest-permissions-configuration)
8. [Foreground Service Implementation](#8-foreground-service-implementation)
9. [Accessibility Service Setup](#9-accessibility-service-setup)
10. [Accessibility Configuration XML](#10-accessibility-configuration-xml)
11. [Wake-Word Integration & Shortcuts](#11-wake-word-integration--shortcuts)
12. [Background Uninterrupted Operation & Black Screen Fix](#12-background-uninterrupted-operation--black-screen-fix)
13. [10-Second Silence Timeout & Speech Engine](#13-10-second-silence-timeout--speech-engine)
14. [Multilingual & Pronunciation Normalization](#14-multilingual--pronunciation-normalization)
15. [Mispronounced App Name Normalization](#15-mispronounced-app-name-normalization)
16. [Tanglish & Slang Support](#16-tanglish--slang-support)
17. [Multi-Step Chained Command Execution](#17-multi-step-chained-command-execution)
18. [Centralized ActionRegistry Architecture](#18-centralized-actionregistry-architecture)
19. [Incoming Call Management & Telecom Integration](#19-incoming-call-management--telecom-integration)
20. [Conference Calls & In-Call Management](#20-conference-calls--in-call-management)
21. [Speakerphone & Microphone Mute Controls](#21-speakerphone--microphone-mute-controls)
22. [App Navigation, Home, Back & Recents](#22-app-navigation-home-back--recents)
23. [Clearing Recent Apps via Accessibility](#23-clearing-recent-apps-via-accessibility)
24. [WhatsApp Automation & Contact Resolution](#24-whatsapp-automation--contact-resolution)
25. [Instagram Automation (Reels & Stories)](#25-instagram-automation-reels--stories)
26. [YouTube Search & Shorts Integration](#26-youtube-search--shorts-integration)
27. [Phone Call Automation](#27-phone-call-automation)
28. [SMS Text Messaging Execution](#28-sms-text-messaging-execution)
29. [System Settings Control (Wi-Fi & Bluetooth)](#29-system-settings-control-wi-fi--bluetooth)
30. [Alarm Clock Management](#30-alarm-clock-management)
31. [Camera Integration](#31-camera-integration)
32. [Google Search & Web Fallback Engine](#32-google-search--web-fallback-engine)
33. [Text-to-Speech (TTS) Voice Feedback](#33-text-to-speech-tts-voice-feedback)
34. [Chat UI & Conversation History](#34-chat-ui--conversation-history)
35. [Lock Screen Wakeup Support](#35-lock-screen-wakeup-support)
36. [Testing Setup & Test Harnesses](#36-testing-setup--test-harnesses)
37. [Debugging & Logcat Monitoring](#37-debugging--logcat-monitoring)
38. [Troubleshooting Common Issues](#38-troubleshooting-common-issues)
39. [Capabilities Matrix & Command Examples](#39-capabilities-matrix--command-examples)
40. [Security & Privacy Considerations](#40-security--privacy-considerations)
41. [Battery Optimization & Foreground Services](#41-battery-optimization--foreground-services)
42. [Extending Jarvis with Custom Actions](#42-extending-jarvis-with-custom-actions)
43. [CI/CD & Gradle Build Verification](#43-cicd--gradle-build-verification)
44. [Contributing Guidelines](#44-contributing-guidelines)
45. [License & Open Source Attribution](#45-license--open-source-attribution)

---

### 1. Project Overview & Introduction
Jarvis is an advanced personal voice assistant built for the Android platform. It provides hands-free operation across native apps, telecom call handling, accessibility navigation, system settings, web searching, messaging, and media playback using natural speech recognition and Text-to-Speech synthesis.

### 2. Architecture & Design Principles
Jarvis is engineered with modular architecture principles:
- **Centralized ActionRegistry**: Decouples command parsing and execution logic from UI activities.
- **Normalization Layer**: Standardizes erratic speech, slang, and multilingual inputs.
- **Background Execution Engine**: Performs tasks without forcing foreground activity switching or displaying blank/black screens.

### 3. Prerequisites & System Requirements
- Android Studio Ladybug or newer.
- JDK 11 or higher.
- Android SDK 37 (Compile/Target) with MinSDK 24 (Android 7.0+).
- Physical Android device or Emulator with Google Play Services and Microphone support.

### 4. Cloning & Importing Project into Android Studio
1. Clone repository: `git clone https://github.com/25ag1a6681-cell/VoiceAssistantAI.git`
2. Open Android Studio, select **Open**, and choose the `VoiceAssistantAI` root folder.

### 5. Gradle Sync & Build Configuration
Ensure Gradle wrapper (`gradlew`) is configured with JDK 11. Run Gradle Sync in Android Studio to fetch dependencies (`appcompat`, `material`, `junit`, `espresso`).

### 6. Application Namespace & Package ID
- Namespace: `com.example.voiceassistantai`
- ApplicationId: `com.example.voiceassistantai`

### 7. Manifest Permissions Configuration
The `AndroidManifest.xml` declares critical permissions:
- `RECORD_AUDIO`: Voice speech recognition.
- `READ_CONTACTS`: Resolving contact names to phone numbers.
- `CALL_PHONE`: Initiating direct phone calls.
- `ANSWER_PHONE_CALLS`: Answering incoming telecom phone calls.
- `MODIFY_AUDIO_SETTINGS`: Adjusting speakerphone and microphone mute states.
- `READ_PHONE_STATE`: Monitoring call state.
- `MANAGE_OWN_CALLS`: Managing telecom call connections.
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MICROPHONE`: Background listening.
- `POST_NOTIFICATIONS`: Persistent notification channel.
- `WAKE_LOCK` & `DISABLE_KEYGUARD`: Lock-screen interaction.

### 8. Foreground Service Implementation
`VoiceAssistantService` runs as an active foreground service with microphone foreground service type, displaying a persistent low-importance notification channel to prevent system termination.

### 9. Accessibility Service Setup
`AiraAccessibilityService` extends `AccessibilityService` to inspect active window nodes, perform global accessibility actions (`GLOBAL_ACTION_HOME`, `GLOBAL_ACTION_BACK`, `GLOBAL_ACTION_RECENTS`), and automatically click send buttons in messaging apps or clear recent apps.

### 10. Accessibility Configuration XML
Located at `res/xml/accessibility_service_config.xml`, configuring accessibility flags (`canPerformGestures`, `canRetrieveWindowContent`).

### 11. Power-Button Limitation & Assistant Activation Methods
- **Why Direct Power Button Interception is Restricted**: Android OS strictly reserves physical power button long-press events for core system security and emergency features (System Power Menu, Restart, Emergency SOS, and System Assistant Dispatcher). Third-party Android apps are prohibited from directly hooking or intercepting physical hardware key down events for the power button due to Android security sandbox restrictions.
- **Supported Assistant Activation Methods**:
  1. **System Assistant Role (`ACTION_ASSIST`)**: Setting Jarvis as the default device assistant (`Settings -> Apps -> Default apps -> Digital assistant app`). When the user invokes the system assistant trigger (long-pressing the power button or home button), Android dispatches `ACTION_ASSIST` to `VoiceActionActivity`.
  2. **Zero Foreground Intrusion & Translucent Overlay**: `VoiceActionActivity` runs with `@android:style/Theme.Translucent.NoTitleBar`, `android:excludeFromRecents="true"`, and `android:taskAffinity=""`, ensuring that speech recognition and command execution happen seamlessly as a transparent overlay while keeping the user's current foreground app (WhatsApp, YouTube, Instagram, Chrome) 100% visible and active without turning off the display, locking the phone, or displaying a black screen.
  3. **App Shortcuts & Launcher**: Accessing Jarvis via home screen shortcuts or launching the main interface.

### 12. Background Uninterrupted Operation & Black Screen Fix
`VoiceActionActivity` utilizes `@android:style/Theme.Translucent.NoTitleBar`, `android:excludeFromRecents="true"`, and `android:taskAffinity=""` to execute background commands and return results via TTS without launching opaque windows or forcing navigation away from the user's currently open app.

### 13. 10-Second Silence Timeout & Speech Engine
Speech recognition (`SpeechRecognizer`) is configured with extended silence thresholds:
- `EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS = 10000L`
- `EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS = 10000L`
- `EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS = 10000L`

### 14. Multilingual & Pronunciation Normalization
`NormalizationUtils` normalizes regional Indian accents, broken English phrasing, and phonetically misspoken words.

### 15. Mispronounced App Name Normalization
Automatically corrects app name phonetics:
- `"what's up"`, `"whtsup"`, `"whats up"`, `"whatspp"`, `"whatsaap"` -> `"whatsapp"`
- `"you tube"`, `"youtub"`, `"yootube"` -> `"youtube"`
- `"instagaram"`, `"insta"`, `"instgram"` -> `"instagram"`

### 16. Tanglish & Slang Support
Translates colloquial Tanglish and regional terms:
- `"chey"` / `"cheya"` / `"chupinchu"` / `"tira"` -> `"open"`
- `"pampinchu"` / `"pampu"` / `"anupinchu"` -> `"send"`
- `"penchu"` / `"koottu"` -> `"increase"`
- `"apram"` / `"pinbe"` -> `"then"`
- `"call lift chey"` / `"lift call"` / `"pick up"` -> `"answer call"`
- `"call end chey"` / `"cut call"` / `"hang up"` -> `"end call"`
- `"app close chey"` -> `"close app"`

### 17. Multi-Step Chained Command Execution
Parses compound commands separated by `" and "`, `","`, `" then "`, `" apram "`, or `" pinbe "` to execute multiple actions in sequence (e.g., *"Open WhatsApp and send message to John saying hi then open YouTube"*).

### 18. Centralized ActionRegistry Architecture
`ActionRegistry.executeAction()` maps normalized intents to `ActionResult` objects containing success status, response messages, and executable `Intent` objects.

### 19. Incoming Call Management & Telecom Integration
Leverages Android Telecom APIs (`TelecomManager`) to handle incoming calls:
- Answering ringing calls via `TelecomManager.acceptRingingCall()` (requires `ANSWER_PHONE_CALLS`).
- Ending active calls via `TelecomManager.endCall()` (requires SDK 28+).

### 20. Conference Calls & In-Call Management
- Launching the in-call screen for managing conference calls and merging lines using `TelecomManager.showInCallScreen(false)`.

### 21. Speakerphone & Microphone Mute Controls
- Toggling speakerphone using `AudioManager.setSpeakerphoneOn(true/false)`.
- Muting and unmuting microphone using `AudioManager.setMicrophoneMute(true/false)`.

### 22. App Navigation, Home, Back & Recents
- Performing system navigation gestures through `AiraAccessibilityService`:
  - `performHome()` (`GLOBAL_ACTION_HOME`)
  - `performBack()` (`GLOBAL_ACTION_BACK`)
  - `performRecents()` (`GLOBAL_ACTION_RECENTS`)

### 23. Clearing Recent Apps via Accessibility
- Automatically opening the recent apps screen (`GLOBAL_ACTION_RECENTS`) and intelligently traversing accessibility node trees to locate and click `"Clear All"`, `"Close All"`, or `"Clear"` buttons.

### 24. WhatsApp Automation & Contact Resolution
Queries device contacts (`ContactsContract`) to resolve names to phone numbers and constructs WhatsApp deep link URIs (`api.whatsapp.com/send`).

### 25. Instagram Automation (Reels & Stories)
Launches Instagram deep links (`instagram://reels`, `instagram://story-camera`, `instagram://direct-inbox`) or opens the application.

### 26. YouTube Search & Shorts Integration
Searches YouTube videos (`https://www.youtube.com/results?search_query=...`) and opens YouTube Shorts (`https://www.youtube.com/shorts`).

### 27. Phone Call Automation
Resolves contact names or dials direct phone number strings using `Intent.ACTION_DIAL`.

### 28. SMS Text Messaging Execution
Constructs SMS intents (`Intent.ACTION_SENDTO`) with pre-populated message bodies.

### 29. System Settings Control
Opens native settings panels for Wi-Fi (`Settings.ACTION_WIFI_SETTINGS`), Bluetooth (`Settings.ACTION_BLUETOOTH_SETTINGS`), and Device Settings (`Settings.ACTION_SETTINGS`).

### 30. Alarm Clock Management
Sets alarms using `AlarmClock.ACTION_SET_ALARM` with configurable hours and messages.

### 31. Camera Integration
Launches camera capture intents (`MediaStore.ACTION_IMAGE_CAPTURE`).

### 32. Google Search & Web Fallback Engine
Performs Google web searches (`https://www.google.com/search?q=...`) for any unrecognized commands.

### 33. Text-to-Speech (TTS) Voice Feedback
Synthesizes spoken responses using Android's built-in `TextToSpeech` engine.

### 34. Chat UI & Conversation History
Maintains chat history in a `RecyclerView` with custom chat bubble adapters (`ChatAdapter`, `ChatMessage`).

### 35. Lock Screen Wakeup Support
Applies `setShowWhenLocked(true)` and `setTurnScreenOn(true)` flags for secure lock-screen operation.

### 36. Testing Setup
Includes unit tests (`ExampleUnitTest`) and instrumentation tests (`ExampleInstrumentedTest`).

### 37. Debugging & Logcat Monitoring
Filter Logcat by `VoiceAssistantService`, `VoiceActionActivity`, or `ActionRegistry` for runtime diagnostics.

### 38. Troubleshooting Common Issues
- *Microphone Permission Denied*: Grant RECORD_AUDIO in device settings.
- *Accessibility Service Disabled*: Enable Jarvis in device Accessibility settings.
- *TTS Not Speaking*: Ensure speech synthesis data is installed.
- *Call Permissions*: Ensure `ANSWER_PHONE_CALLS` and `READ_PHONE_STATE` permissions are granted.

### 39. Capabilities Matrix & Command Examples
| Category | Example Voice Command | Action Executed |
| :--- | :--- | :--- |
| **Call Management** | *"Answer the call"* / *"Call lift chey"* | Answers ringing phone call |
| **Call Management** | *"Hang up"* / *"Call end chey"* | Ends active call |
| **Audio Control** | *"Turn on speaker"* / *"Mute call"* | Adjusts speaker/mic settings |
| **Conference** | *"Merge calls"* / *"Add call"* | Opens in-call conference screen |
| **App Navigation** | *"Clear recent apps"* | Opens recents and clicks Clear All |
| **App Navigation** | *"Go home"* / *"Go back"* | Triggers global accessibility actions |
| **WhatsApp** | *"Send WhatsApp to John saying hello"* | Resolves contact & opens WhatsApp chat |
| **YouTube** | *"Open YouTube and search Python tutorials"* | Opens YouTube search query |
| **Instagram** | *"Open Instagram reels"* | Opens Instagram Reels intent |
| **Calls** | *"Call Mom"* | Resolves contact & opens dialer |
| **System** | *"Open Wi-Fi settings"* | Opens Wi-Fi configuration |
| **Search** | *"Search quantum physics"* | Opens Google Search |

### 40. Security & Privacy Considerations
All speech recognition and processing occur locally on device or through standard system speech recognizer APIs without external cloud data storage.

### 41. Battery Optimization & Foreground Services
Foreground service maintains persistent readiness without aggressive battery drain.

### 42. Extending Jarvis with Custom Actions
New commands can be added easily by extending `ActionRegistry.java`.

### 43. CI/CD & Gradle Build Verification
Compiled and verified clean using Gradle build task (`app:assembleDebug`).

### 44. Contributing Guidelines
Fork the repository, create feature branches, test thoroughly, and submit Pull Requests.

### 45. License & Open Source Attribution
Distributed under the MIT License. See LICENSE for details.

### 46. Enabling AIRA as Default Digital Assistant App
To set AIRA as your device's default digital assistant (Google Assistant style):
1. Open Android **Settings** -> **Apps** -> **Default apps** -> **Digital assistant app** (or Default digital assistant app).
2. Select **VoiceAssistantAI (AIRA)** from the list of available assistant applications.
3. Once selected, saying your wake word or triggering the assistant (via long-press home or assistant gesture) will instantly invoke AIRA's voice interaction session (`JarvisVoiceInteractionService`).

### 47. Using the "Hey AIRA" Wake Word & Voice Interaction
- **Wake Word Phrasing**: AIRA listens for **"Hey AIRA"**, **"Hey Ayra"**, and **"Hi AIRA"**.
- **Audio Feedback & 10-Second Silence Timeout**: Upon detecting the wake word, AIRA provides voice feedback (*"Yes Master, I'm listening"*) and listens for commands with a robust 10-second silence timeout (`EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS = 10000L`).
- **Seamless Operation**: Commands are processed via `JarvisCommandProcessor` and `ActionRegistry` while keeping the current foreground application (WhatsApp, YouTube, Instagram, etc.) running without interruption or unwanted screen switching.
- **Settings & Testing**: Tap the **⚙️ Settings** button on the main dashboard to configure wake-word sensitivity, voice responses, background listening status, and test wake-word detection.
