# Cuisine — Native Android (Kotlin + Jetpack Compose)

A native Android rewrite of **Cuisine**, an artisanal AI-assisted cooking app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, and **Firebase AI Logic (Gemini)**.

## Features
- **Terracotta Clay Design System**: Warm Oatmeal & Stone White surfaces, Burnt Orange primary accents, Espresso typography (`Poppins` & `Inter`), dual-layer soft clay elevation, and fluid spring animations throughout.
- **Onboarding & Kitchen Setup**: Full-screen Welcome hero with slow Ken Burns motion, Cooking Skill Level selector (`Beginner`, `Home Cook`, `Advanced`, `Chef`), and local Login / Signup / Continue to Kitchen flow.
- **Dynamic Home Dashboard**: Time-of-day greeting icon, animated cooking streak banner, inset fridge search bar, animated circular cuisine tokens, dark editorial featured banner, airy 2-column popular dishes grid, Under 20 Min, African Picks, Trending Today, and Recommended for You sections.
- **Recipe Explorer**: Live search, animated category pills, toggle between 2-column grid and editorial cards, and filter bottom sheet (max cook time & difficulty).
- **Offline Pantry Search**: Room-backed pantry chip manager, Quick Add category grid, weighted recipe matching algorithm (`ingredient_match * 0.6 + cuisine_preference * 0.2 + dietary_preference * 0.2`), and results modal with direct handoff to Chef AI.
- **Interactive Recipe Detail & Cooking Mode**: Parallax hero image, nutrition summary, checkable ingredient list, active step highlight with live countdown timer, Ask Chef AI context handoff, and Mark as Cooked (+50 XP streak progress).
- **Streaming Gemini AI Chef**: Powered by **Firebase AI Logic** (`gemini-4-hydrogen` with automatic `gemini-3.5-flash-lite` failover) with real-time streaming responses, animated typing indicator, quick reply chips, recipe preview cards, and persistent conversation history.
- **Profile & Settings**: Animated XP streak progress bar, dietary/cuisine tags, Saved Recipes & Cooked History tabs, shareable chef profile, editable profile/dietary preferences, and Sign Out.
