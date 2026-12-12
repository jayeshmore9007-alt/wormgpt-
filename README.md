# WormAI Studio

Native Android starter project using Kotlin, Jetpack Compose, a Node.js backend, and Google's Gemini API.

## Included
- Dark red/black Android UI
- Chat and coding-agent prompt modes
- Engine and workspace placeholder screens
- Retrofit client calling a backend
- Express API using the official `@google/genai` SDK
- Rate limiting, Helmet security headers, request size limits
- Render deployment Blueprint
- GitHub Actions debug APK workflow

## 1. Create a Gemini API key
Create a key in Google AI Studio: https://aistudio.google.com/apikey

Never put the key in Android source, `BuildConfig`, GitHub, or the APK.

## 2. Deploy backend on Render
1. Push this project to a GitHub repository.
2. In Render, create a Blueprint from the repository using `render.yaml`.
3. Add `GEMINI_API_KEY` as a secret environment variable.
4. Deploy and verify `https://YOUR-BACKEND.onrender.com/health`.

## 3. Point Android app to backend
In `app/build.gradle.kts`, replace `https://YOUR-BACKEND.onrender.com/` in `BACKEND_URL` with your deployed HTTPS backend URL. Keep the trailing slash.
Commit and push the change.

## 4. Build APK
- GitHub: Actions -> Android APK -> Run workflow.
- Download the `WormAI-Studio-debug-apk` artifact.
- Or open in Android Studio and run `gradle assembleDebug`.

The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## 5. Local backend test
```bash
cd backend
npm install
GEMINI_API_KEY="your-key" npm start
```
Then POST JSON `{"prompt":"Say hello"}` to `http://localhost:3000/api/chat`.

## Important limitations
This is a runnable starter project, not a finished clone of every proprietary WormGPT feature. The Code and Engine tabs currently provide workspace guidance; project file generation, terminal execution, GitHub OAuth/push, authentication, persistent chat history, and streaming responses require additional implementation. Do not expose an unrestricted shell or arbitrary command execution to untrusted prompts. Add authentication, per-user quotas, audit logging, and App Check or equivalent abuse protection before public release.
