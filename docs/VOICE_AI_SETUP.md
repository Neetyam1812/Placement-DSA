# REAL-TIME VOICE AI INTEGRATION & CONFIGURATION GUIDE
**Component:** Voice-to-Voice Conversational AI  
**Project:** Placement DSA Daily Problem with Guidance Hint  

---

## 1. Voice Architecture Overview

The platform uses a resilient **Dual-Layer Voice Architecture**:

1. **Client-Side High-Speed Real-Time Speech (Default Zero-Cost Native Engine):**
   - **Speech Recognition (STT):** Implemented via browser-native Web Speech API (`window.SpeechRecognition` / `window.webkitSpeechRecognition`).
     - Real-time continuous transcription.
     - Live interim transcript rendering.
     - Zero latency; runs directly on the candidate's browser without uploading raw audio files to third-party servers.
   - **Text-to-Speech (TTS):** Implemented via `window.speechSynthesis` (`SpeechSynthesisUtterance`).
     - Configured with natural conversational cadence (rate: `0.92`, pitch: `1.0`).
     - Automatic selection of high-fidelity system voices (Google US English / Natural voices).
     - Event-driven visual synchronization: triggers the pulsing avatar ring and audio visualizer wave during playback.

2. **Backend Server-Side GenAI Speech Processing:**
   - Text transcript received by backend `/api/interview/{id}/chat`.
   - Processed by `AIService` (`GeminiProvider` or `OpenAIProvider` or `IntelligentFallbackAIProvider`).
   - Returns structured follow-up, evaluation, and question progression.

3. **Fallback Mode (Text Mode):**
   - When microphone permissions are denied or unsupported by older browsers, the interface automatically detects the limitation and switches to **Text Interview Mode** with full keyboard input.

---

## 2. Environment Variables & Credentials Setup

To enable external cloud GenAI models (Google Gemini or OpenAI):

```bash
# Set your preferred provider: 'gemini' or 'openai' or 'demo'
export AI_PROVIDER=gemini

# If using Google Gemini (Recommended - Fast & Cost Effective)
export GEMINI_API_KEY=your_gemini_api_key_here
export AI_API_KEY=your_gemini_api_key_here

# If using OpenAI (e.g. gpt-4o-mini)
export AI_PROVIDER=openai
export OPENAI_API_KEY=your_openai_api_key_here
```

### Windows PowerShell:
```powershell
$env:AI_PROVIDER="gemini"
$env:GEMINI_API_KEY="AIzaSy..."
$env:AI_API_KEY="AIzaSy..."
```

---

## 3. Browser Permissions & Security

1. **Microphone Access:**
   - Chrome, Edge, and Safari require HTTPS or `localhost` to access the microphone. Since the application runs on `http://localhost:8081`, microphone access is fully permitted.
2. **Audio Autoplay Policy:**
   - Modern browsers block unprompted audio autoplay. Speech begins only after the candidate clicks **"Start Interview"** or activates the microphone button.
3. **API Key Security:**
   - **Zero Secret Exposure:** No API keys are ever passed to Thymeleaf templates, JavaScript variables, or client HTTP headers. All generative AI calls are securely proxied through the Spring Boot backend.

