# PU AI — GitHub Android APK Project

A dark, original neon-blue/purple AI-coding-assistant interface with a Model Manager UI.

## Build APK
1. Create a GitHub repository.
2. Upload the contents of this ZIP to the repository root.
3. Open **Actions** and run **Build PU AI APK**, or push to `main`.
4. Download the `PU-AI-debug-apk` artifact from the completed workflow run.
5. Extract the artifact ZIP to get `app-debug.apk`.

## Compatibility
- Minimum Android: Android 11 (API 30)
- JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3
- App name: PU AI

## Important implementation status
This is a UI/build starter, **not yet a working local LLM app**.
- Includes chat-style UI, model manager screen, GGUF document picker, and a generated PU AI logo asset.
- GGUF selection is implemented, but loading/running the model is not.
- `llama.cpp` Android NDK/JNI inference integration, tokenizer/chat-template handling, token streaming, cancellation, and model memory management still need to be implemented and tested.
- The Load button is intentionally a placeholder and does not claim the model is running.
- On a 4 GB RAM phone, 3B models may be too demanding; test memory use carefully. No unlimited capability is promised.

The logo image is stored at `app/src/main/res/drawable-nodpi/pu_ai_logo.png`.
