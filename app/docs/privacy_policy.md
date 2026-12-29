# Privacy Policy — Cuisine (Draft)

> **Status:** Draft generated from the current Android codebase (`com.aistudio.cuisine.kmpzqt`, v2.4.0). Review and confirm every item marked **[CONFIRM]** before publishing or linking this document on Google Play.

**Effective Date:** **[CONFIRM: YYYY-MM-DD]**  
**Developer / Publisher:** **[CONFIRM: Legal Name or Company Name]**  
**Contact Email:** **[CONFIRM: Support / Privacy Email]**  
**Governing Jurisdiction:** **[CONFIRM: Country / Region]**

---

## 1. Overview

Cuisine is a cooking and recipe companion app that works primarily offline in **Guest Mode**. You do not need to create an account or sign in to browse recipes, manage your pantry, track cooked meals, or save favorites.

There are **no third-party advertising SDKs** and **no custom analytics SDKs** built into Cuisine.

## 2. Permissions

Cuisine requests only one Android permission:

- **`INTERNET`** — used only when you choose to send a message to **Chef AI** or ask the app to **Generate AI Recipe** from your pantry ingredients.

Cuisine does **not** request access to your camera, microphone, location, contacts, or external storage/photos.

## 3. Data Stored Locally on Your Device

The following information is stored locally inside the app's private storage on your device:

- **Room database (`cuisine_offline.db`):**
  - Bundled recipe catalog (29 recipes) and which recipes you mark as saved/favorite (`isSaved`).
  - Pantry ingredient names you add and when they were added.
  - Cooking history entries (recipe ID, title, image key, cook time, estimated calories, timestamp).
  - Chef AI chat history (stays on this phone): saved chat sessions and messages (titles derived from your first question, your messages, AI replies, timestamps, and suggested recipe metadata).
- **Preferences DataStore (`cuisine_prefs`):**
  - Optional profile name and bio you enter in Settings.
  - Optional cooking skill level, favorite cuisines, and dietary preferences/nutrition goals chosen during onboarding or in Settings.
  - Local progress stats (streak days, XP, cooked count) and onboarding completion flag.
  - Note: an unused `user_email` preference key exists in the schema, though Guest Mode does not collect or require an email address.

### Android Auto Backup **[CONFIRM]**

`AndroidManifest.xml` currently sets `android:allowBackup="true"`. On Android devices with Google backup enabled, the operating system may automatically back up the app's local database and preferences to the user's personal Google Drive backup. Confirm whether you want to keep Auto Backup enabled or disable it / configure `dataExtractionRules` before release.

## 4. Data Sent Off Your Device (Only When You Use AI Features)

If you never open Chef AI chat or tap **Generate AI Recipe**, Cuisine does not transmit your recipes, pantry, or profile data to any server.

When you actively use AI features, Cuisine sends requests over HTTPS via **Firebase AI Logic** to **Google Gemini** (`gemini-3.5-flash-lite` primary with `gemini-4-hydrogen` fallback for Chef AI chat; `gemini-4-hydrogen` primary with `gemini-3.5-flash-lite` fallback for Generate AI Recipe):

1. **Chef AI Chat**
   - The message you type.
   - Up to the last 6 non-error messages from the **currently open chat session only** (other saved chats stay on your phone and are not sent).
   - The title of the recipe you are currently viewing (if you opened Chef AI from a recipe).
   - Your active strict dietary filters (Halal, Vegetarian, Vegan, Gluten-Free) and nutrition goals (Low Carb, High Protein).
2. **Generate AI Recipe (from Pantry)**
   - Your current pantry ingredient list.
   - Your active dietary filters and nutrition goals.
   - Your favorite cuisines and cooking skill level (if set).

Do **not** enter sensitive personal, medical, or payment information into Chef AI chat or your pantry list.

### Firebase App Check

Cuisine includes **Firebase App Check** (reCAPTCHA provider in release builds; debug provider in debug builds) to verify that AI requests originate from the genuine app. App Check may process technical device and app-attestation signals as described in Google's Privacy Policy and Firebase documentation. **[CONFIRM: Review Google Play Data Safety declarations for Firebase AI Logic and App Check diagnostics/device identifiers.]**

### Google / Firebase Data Handling **[CONFIRM]**

Confirm how Google processes and retains Gemini / Firebase AI Logic prompts under your specific Firebase billing tier (free vs. paid Vertex/Gemini terms), and link to the applicable Google/Firebase privacy terms here:

- Google Privacy Policy: `https://policies.google.com/privacy`
- Firebase Privacy & Security: `https://firebase.google.com/support/privacy`

## 5. How to Delete Your Data

Because Cuisine stores user data locally on your device without an account system:

- You can delete a single chat or all chats inside **Chef AI → Chat history** (with confirmation). Your chat history stays on your phone.
- You can remove pantry ingredients inside **Pantry** (individually or with **Clear**).
- You can edit or clear your profile name, bio, and dietary preferences in **Settings**.
- To delete all local app data completely, clear Cuisine's storage in **Android Settings → Apps → Cuisine → Storage → Clear storage**, or uninstall the app.

If you enabled Android Auto Backup, you can also delete app backup data in your Google Account / device backup settings. **[CONFIRM]**

## 6. Dietary & Allergen Disclaimer **[CONFIRM]**

Recipes, nutrition values, and AI-generated suggestions are provided for general cooking inspiration only. Nutrition figures are **estimates**. AI-generated recipes are **not** verified or guaranteed safe for allergies, medical diets, religious observance, or cross-contamination risks. Always verify ingredient labels and consult a qualified professional when you have severe allergies or medical dietary needs. **[CONFIRM exact legal wording with counsel if needed.]**

## 7. Children's Privacy **[CONFIRM]**

State your minimum intended audience age (for example, 13+ or 16+ depending on your target countries and Play Console target audience settings). If the app is not directed at children under 13, confirm you do not knowingly collect personal data from children.

## 8. Changes to This Policy

We may update this Privacy Policy when app features or legal requirements change. Any updated version will be published with a new effective date.

## 9. Items You Must Confirm Before Publishing

- [ ] Legal developer/company name and public support/privacy email.
- [ ] Effective date and governing country/jurisdiction.
- [ ] Keep `android:allowBackup="true"` or disable/restrict backups in `AndroidManifest.xml`.
- [ ] Confirm Firebase billing tier and Gemini/Firebase AI Logic data retention & model-training terms.
- [ ] Confirm Google Play **Data Safety** disclosures (AI prompts, App Check attestation/device signals, encryption in transit, deletion path).
- [ ] Confirm allergen/nutrition disclaimer wording.
- [ ] Confirm target age group (13+ / 16+) matching Google Play Console settings.
- [ ] Host this finalized policy at a public HTTPS URL and paste that URL into Google Play Console.
