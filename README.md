# SecureURL+ ⚡

A modern Android URL shortener with neon-cyberpunk UI, AI malicious link detection, password protection, and analytics.

## 🎨 Features

- **URL Shortening** - Generate short codes with custom aliases (local demo)
- **Password Protection** - Secure links with bcrypt hashing
- **Expiration Timer** - Auto-disable expired links
- **AI Malicious Detection** - Gemini 2.5 API integration for phishing/malware detection
- **Analytics Dashboard** - Click tracking, geo data, browser stats
- **History Management** - View and manage all shortened links
- **Test Link Function** - Simulate URL redirection and open original URLs
- **Neon Cyberpunk UI** - Modern dark theme with glowing effects

## 📝 How It Works

This app uses **Deep Links** to intercept short URLs and redirect automatically!

### 🔗 Deep Link Support

When you create a short URL like `https://surl.app/abc123`, you can:

1. **Click it anywhere** - In messages, notes, browser, etc.
2. **App auto-opens** - Android recognizes the URL and opens SecureURL+
3. **Auto-redirects** - The app looks up the short code and opens the original URL

### 🎯 Two Ways to Use Short URLs

**Method 1: Deep Link (Recommended)**
- Copy the short URL: `https://surl.app/abc123`
- Paste it anywhere (WhatsApp, Notes, Browser)
- Click it - the app opens and redirects automatically!

**Method 2: Test Link Button**
- Click **"TEST LINK"** in the Result screen
- Or click the browser icon in History
- Manually test the redirect

### 🔧 Custom Scheme Alternative

The app also supports: `secureurl://open?code=abc123`
- Works even if surl.app domain is taken
- Always opens in your app

## 🛠️ Tech Stack

- Kotlin
- Jetpack Compose
- Material 3 (Dark + Neon theme)
- MVVM Architecture
- Room Database
- Coroutines & Flow
- Navigation Component
- Retrofit (for Gemini API)
- Lottie Animations
- MPAndroidChart

## 📂 Project Structure

```
app/
├── data/
│   ├── local/
│   │   ├── dao/
│   │   ├── entity/
│   │   └── database/
│   ├── remote/
│   │   └── api/
│   └── repository/
├── domain/
│   └── model/
├── ui/
│   ├── theme/
│   ├── components/
│   ├── screens/
│   └── navigation/
└── utils/
```

## 🚀 Setup

1. Add your Gemini API key in `local.properties`:
   ```
   GEMINI_API_KEY=your_api_key_here
   ```

2. Build and run the app

## 🎨 Neon Color Palette

- Neon Cyan: #00F5FF
- Neon Green: #00FF87
- Neon Pink: #FF007A
- Ultra Violet: #7B2FFF
- Deep Black: #0A0A0A
- Dark Charcoal: #121212
