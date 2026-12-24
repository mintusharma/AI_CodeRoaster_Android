# AiCodeRoaster

AiCodeRoaster is a Kotlin-based Android application that roasts your code! Built during a 31 Days of Android AI challenge, this application acts as an AI Senior Engineer that analyzes your code and gives you a witty, critical review.

## Setup Instructions

This app uses Firebase AI logic (Firebase Genkit / Gemini) on the backend for generating the roasts. To run this app locally, you need to set up Firebase and provide your own `google-services.json`.

### Step 1: Set up Firebase
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Create a new Firebase project (or use an existing one).
3. Add an Android app to your project with the package name: `com.example.day1_challenge` (or update it in the code to your own).
4. Download the `google-services.json` file.

### Step 2: Add google-services.json
1. Place the downloaded `google-services.json` file in the `app/` directory of this repository:
   `AiCodeRoaster/app/google-services.json`

### Step 3: Enable Firebase AI (Vertex AI in Firebase)
1. In your Firebase Console, navigate to **Build** -> **Vertex AI in Firebase**.
2. Enable the API (this may require you to switch to the Blaze plan).
3. Ensure your app is configured to allow AI logic execution.

### Step 4: Run the App
1. Open the project in Android Studio.
2. Sync the project with Gradle files.
3. Run the app on an emulator or physical device.

Enjoy the roast!
