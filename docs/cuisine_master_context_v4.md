# CUISINE: Master Product and Engineering Context
Version 4.0, 25 December 2026. Replaces 3.0.
Repo: github.com/Michaelfun/cusine-kotline

Status words: DONE = in the code (not yet verified by a build or test). PARTIAL. TODO. LATER = not planned for release 1.

## 1. Vision
A smart cooking assistant: find recipes from the ingredients you have, cook them step by step, ask an AI chef, explore cuisines (with a strength in East African food), and cook offline.

Principle: **database first, AI assisted.** Saved recipes are fast, free and predictable. AI helps when they are not enough.

## 2. Tech stack
- Native Android: Kotlin, Jetpack Compose, Material 3, Navigation Compose
- Room (recipes, pantry, chat, history), DataStore (preferences)
- Firebase AI Logic (Gemini) with App Check
- AI models: gemini-4-hydrogen, fallback gemini-3.5-flash-lite
- minSdk 24, targetSdk 36

Changed from v3: React Native, Expo, FastAPI, Supabase and the Next.js admin panel are no longer the current stack. A backend and admin panel are LATER.

## 3. Features
| Feature | Status | Remaining |
|---|---|---|
| Ingredient search | PARTIAL | 0.55 cut-off, AI fallback when nothing matches |
| Recipe explorer | PARTIAL | 13 recipes; add Chinese, Mediterranean, Middle Eastern and more of all cuisines |
| Recipe detail and cooking mode | DONE | |
| AI Chef chat | PARTIAL | Structured AI recipes |
| Offline recipes | DONE | |
| Your Specials (cooking diary) | DONE | Test on device; personal notes LATER |
| Onboarding | PARTIAL | Favorite cuisines, dietary preferences, AI Chef demo |
| Sign in | TODO | Current screens are placeholders. Release 1: guest mode only (proposed) |

## 4. Matching rules
1. Normalize ingredient names.
2. Remove recipes that break ANY selected dietary requirement (Halal, Vegetarian, Vegan, Gluten-Free). These are hard filters, never scores.
3. score = ingredient_match x 0.6 + cuisine_preference x 0.2 + nutrition_preference x 0.2 (Low Carb, High Protein)
4. Show results with score 0.55 or higher.
5. If none, offer the AI Chef.

AI replies must also respect dietary requirements. AI recipes are labelled as AI-generated, with a reminder to check ingredients for allergens.

## 5. AI Chef
Warm, expert chef. Common ingredients, clear simple steps, East African and global comfort food. Chat replies are plain readable text. When creating a recipe, return structured data: title, description, ingredients (name, quantity, optional), steps (order, instruction, minutes), total time, difficulty, dietary tags, nutrition estimate.

## 6. Design system
Style: calm, clean, Apple-like, alive but never busy.

| Token | Value |
|---|---|
| Background | #F5EDE4 |
| Card | #FBF7EE |
| Sheet and input | #EFE6DA |
| Divider | #E3D8CA |
| Main text | #241C18 |
| Secondary text | #6B5D54 |
| Accent | #C2461F (white text on it) |
| Success / Error | #2E7D52 / #B83227 |

- One font style across screens. Body 17sp, nothing below 13sp.
- Touch targets 48dp or more. Soft shallow shadows, no glows.
- Cards: photo, name, prep time only.
- Motion: soft springs, 200 to 350ms (nav ball about 450ms). Respect reduce motion. No endless decorative loops.
- Your Specials: half-circle arc on a string, large current meal, small faint neighbors.
- Bottom bar: 5 tabs, curved notch, jumping accent ball.

## 7. Screens
Welcome, Skill Level, Favorite Cuisines, Dietary Preferences, AI Chef demo, Home, Recipes, Recipe Detail, Pantry Search, AI Chef, Profile, Settings.

## 8. Release 1 plan
1. **Buildable:** fresh clone builds; documented Firebase setup; .gitignore; untrack .gradle; pull request build check.
2. **Honest data:** no fake name, email, counts, followers, streak or dietary defaults; guest mode.
3. **Safe matching:** dietary hard filters, cut-off, tests.
4. **Onboarding:** remaining three screens.
5. **Content and AI:** at least 50 checked recipes (proposed target); structured AI fallback.
6. **Release:** private release signing key, device testing, accessibility check, privacy policy, store listing.

## 9. Pull request rules
- No direct pushes to main. One topic per branch and pull request.
- Must build and pass tests. Add screenshots or video for UI changes.
- Never commit secrets or release keys.

## 10. Later
Premium ($4.99/month: unlimited AI Chef, meal planning, grocery lists, calorie tracking), voice assistant, smart grocery list, social sharing, backend, admin panel, analytics, iOS.

## 11. Growth
TikTok, Instagram Reels, YouTube Shorts and food creator partnerships, for example "3 meals you can cook with eggs".
