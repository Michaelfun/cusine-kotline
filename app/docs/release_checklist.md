# Cuisine — Manual Device Test & Release Checklist

## Part 1: Manual Device Test Checklist

Run these checks on at least one **small phone** (e.g., 360dp width, compact height) and one **standard/large phone** (plus a tablet/foldable if available).

### A. Fresh Install & Onboarding
- [ ] App launches cleanly with the warm light theme (`#F5EDE4` / `#FBF7EE` / `#EFE6DA` / `#C2461F`) and custom launcher icon.
- [ ] **Welcome → Skill Level → Favorite Cuisines → Dietary Preferences → Offline AI Demo** flow completes smoothly.
- [ ] Skipping every step leaves **no** default selections saved (check Settings → Dietary Preferences shows `None selected`).
- [ ] Dietary Preferences step clearly explains that Halal, Vegetarian, Vegan, and Gluten-Free are strict filters that hide unmarked recipes.
- [ ] Offline AI Demo works with **Airplane Mode ON**.
- [ ] Killing and relaunching the app skips onboarding once completed.
- [ ] Settings → **Replay Setup** re-opens onboarding without erasing saved recipes, pantry, or cooking history.

### B. Database Upgrade (v4 → v5)
- [ ] Install the previous v4 build, save at least 2 recipes (e.g., `Chapati`, `Ugali & Nyama Choma`), add pantry items, log 1 cooked meal, and send/keep a chat message.
- [ ] Install the new v5 build **over** v4 (do not uninstall).
- [ ] Verify all saved recipes, pantry items, cooking history, and chat history are preserved.
- [ ] Verify **no** recipe shows a star rating (`rating` reset to `0` across all 29 recipes).

### C. Recipes, Ratings, Calories & WebP Photos
- [ ] All 29 recipes load and open without missing/broken images.
- [ ] Visually inspect the 9 newly converted WebP photos (`Quinoa Bowl`, `Beef Pilau`, `Mediterranean Chickpea Salad`, `Githeri`, `Tomato & Egg Stir-Fry`, `Sukuma Wiki & Ugali`, `Shorbat Adas`, `Maharagwe ya Nazi`, `Mandazi`) and 8 Batch 2 WebP photos for crispness and absence of compression banding/artifacts.
- [ ] Verify **no** star ratings appear on any card or detail screen.
- [ ] Verify **no** calories appear on Home, Recipes, or Pantry cards — only on the recipe detail screen labeled as **estimated**.
- [ ] Check cuisine filters (`African`, `Chinese`, `Indian`, `Italian`, `Mediterranean`, `Mexican`, `Middle Eastern`, etc.) include reclassified dishes (`Coconut Pilau Rice` under `African`, `Smoky Shakshuka` under `Middle Eastern`).

### D. Strict Dietary Filters, Pantry & AI
- [ ] Enable **Vegan** → confirm no recipe with dairy, eggs, honey, meat, or seafood appears on Home, Recipes, or Pantry matches.
- [ ] Enable **Halal**, **Vegetarian**, and **Gluten-Free** together → confirm Home shows the honest **No matching recipes** empty state (no infinite skeleton loader) with a working **Open Recipes** button.
- [ ] In Pantry, add ingredients that match nothing → tap **Generate AI Recipe**:
  - [ ] Online: structured recipe appears, labeled **AI-generated** with an allergen reminder, never claimed "verified" or "guaranteed safe".
  - [ ] Close the AI sheet while generating → confirm the late response does **not** reopen the sheet or overwrite a newer request.
  - [ ] Airplane Mode / offline: shows a friendly offline error with Retry.
- [ ] Chef AI chat works online, persists messages across restarts, and fails gracefully offline.
- [ ] Settings → **Plan** dialog mentions that Chef AI and Pantry AI recipe requests are sent to Google Gemini via Firebase AI Logic.

### E. Accessibility, Large Fonts & Small Screens
- [ ] Set Android **Font Size** to **Largest (1.5×–2.0×)** and **Display Size** to **Large**:
  - [ ] No text clips vertically inside buttons or input bars (`Welcome`, `Onboarding`, `Home`, `Recipes`, `Pantry`, `AiChef`, `RecipeDetail`, `Settings` sheets).
  - [ ] `Welcome` screen scrolls cleanly so the CTA stays reachable on short screens.
  - [ ] `Settings` → **Edit Profile** and **Dietary Preferences** bottom sheets scroll cleanly with the keyboard open.
  - [ ] `BottomNavBar` labels do not wrap awkwardly or clip.
- [ ] Enable **TalkBack**:
  - [ ] Bottom nav tabs announce once with selected/unselected tab role (no duplicate icon + label speech).
  - [ ] Onboarding progress bar announces `"Step X of 5"`.
  - [ ] `Your Specials` pager dots announce `"Meal X of Y"`.
  - [ ] All icon-only buttons announce clear descriptions (`Go back`, `Add ingredient`, `Remove <item>`, `Send message`, `Reset chat`, `Open profile`, etc.).
- [ ] Enable **Remove animations** (System Accessibility → Color & motion → Reduce motion):
  - [ ] Transitions, staggers, pager effects, and typing indicator dots become instant/static.
- [ ] Check text contrast visually in both bright indoor light and low screen brightness (all terracotta text labels now use `AccentText` `#A33918`).

### F. Offline Use & Empty States
- [ ] Turn on **Airplane Mode** and cold-start the app:
  - [ ] Home, Recipes, Recipe Detail, Pantry matching, Saved, Profile, Cooking Diary, and Settings all work normally.
  - [ ] Empty states appear cleanly for: empty Pantry, empty Cooking Diary (`Your Specials`), no matching Recipes on Home/Recipes, and no Pantry matches.

---

## Part 2: Release Checklist (Before Google Play Upload)

> **Note:** `applicationId` and `signingConfigs` were **not** changed automatically in Phase 6.

- [ ] **Release Signing:** Replace `signingConfig = signingConfigs.getByName("debugConfig")` on the `release` build type with a real production upload keystore stored outside version control (never commit the keystore or passwords).
- [ ] **App ID Verification:** Confirm `applicationId` (`com.aistudio.cuisine.kmpzqt`) is the exact package name you want permanently on Google Play (cannot be changed after first upload).
- [ ] **Versioning:** Set `versionCode` and `versionName` for release (currently `versionCode = 1`, `versionName = "2.4.0"`).
- [ ] **Minification / Shrinking:** Decide whether to enable `isMinifyEnabled = true` and `isShrinkResources = true` for `release`, then test R8/ProGuard rules thoroughly with Room, Kotlinx Serialization, and Firebase AI Logic.
- [ ] **Firebase App Check (Production):**
  - [ ] Confirm `recaptcha_site_key` string resource is configured for release builds (see `AppCheckHelper.kt`).
  - [ ] Move `libs.firebase.appcheck.debug` from `implementation` to `debugImplementation` (or confirm it is excluded from release builds) after testing locally.
  - [ ] Verify App Check enforcement status in Firebase Console with a real release-signed build.
- [ ] **Android Auto Backup:** Decide whether to keep `android:allowBackup="true"` or restrict/disable it in `AndroidManifest.xml` to match your privacy policy.
- [ ] **Privacy Policy:** Resolve every **[CONFIRM]** item in `docs/privacy_policy.md`, host it at a public HTTPS URL, and link it in Google Play Console.
- [ ] **Google Play Data Safety Form:** Declare HTTPS transit, AI prompt transmission to Google Gemini via Firebase AI Logic, any App Check device/app integrity data, no ads, and local data deletion steps.
- [ ] **Allergen & Nutrition Copy:** Final review that all nutrition figures remain labeled **estimated** and no copy describes AI recipes as verified or guaranteed safe.
- [ ] **Build & Smoke Test Signed AAB:** Generate the signed release `.aab`, install via Play Internal Testing track on a physical device, and smoke-test offline browsing, v4→v5 upgrade, and live AI calls.
