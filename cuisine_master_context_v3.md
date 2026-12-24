
# CUISINE — AI + Database Recipe App
Master Product & Engineering Context
Version: 3.0

This document contains the **complete product vision, architecture, UI system,
AI behavior, and development structure** for the Cuisine application.

Cuisine is designed as a **modern AI‑assisted cooking platform** that works
both **offline and online**.

--------------------------------------------------
PRODUCT VISION
--------------------------------------------------

Cuisine is a **smart cooking assistant** that helps users:

• Discover recipes using ingredients they already have  
• Learn step‑by‑step cooking instructions  
• Chat with an AI chef for cooking help  
• Explore global cuisines  
• Access recipes even when offline  

Core Philosophy:

Database First  
AI Assisted

This ensures:

• Offline capability
• Fast results
• Lower AI costs
• Predictable recipes

--------------------------------------------------
CORE FEATURES
--------------------------------------------------

1. Ingredient Based Recipe Discovery

Users type ingredients:

example:

tomato
eggs
rice

The app returns recipes that can be cooked with them.

--------------------------------------------------

2. Recipe Explorer

Users can browse recipes by cuisine:

African
Chinese
Indian
Mexican
Italian
Mediterranean
American
Middle Eastern

--------------------------------------------------

3. Recipe Cooking Mode

Each recipe contains:

• ingredients list
• cooking steps
• cooking time
• difficulty level
• nutrition estimate

--------------------------------------------------

4. AI Chef Chat

Users can ask:

"What can I cook with eggs and bread?"

"How do I fix salty soup?"

"What is a quick dinner recipe?"

AI provides cooking guidance.

--------------------------------------------------

5. Offline Recipe Access

Recipes stored locally allow users to cook without internet.

--------------------------------------------------
TECH STACK (MODERN 2026)
--------------------------------------------------

Mobile App

React Native
Expo
TypeScript

Libraries

Expo Router
React Query
Zustand
NativeWind (Tailwind for RN)
React Native Reanimated
Gesture Handler
Expo SQLite

Why:

• cross platform
• fast UI
• excellent animations
• scalable architecture

--------------------------------------------------

Backend

FastAPI (Python)

Responsibilities:

• recipe search
• AI fallback
• authentication
• admin recipe management
• analytics

Hosting Options

AWS
GCP
Railway
Render

--------------------------------------------------

Database

Local

SQLite (offline recipes)

Cloud

Supabase (PostgreSQL)

Stores

• user data
• recipes
• AI recipes
• analytics

--------------------------------------------------

Admin Panel

Next.js
React
Tailwind

Admin can:

• add recipes
• edit recipes
• manage cuisines
• upload images

--------------------------------------------------
RECIPE DATABASE STRUCTURE
--------------------------------------------------

recipes
------
id
title
description
cuisine
difficulty
cook_time
image_url
created_at

ingredients
-----------
id
name
normalized_name

recipe_ingredients
------------------
recipe_id
ingredient_id
quantity
optional

recipe_steps
------------
id
recipe_id
step_number
instruction
time_minutes

--------------------------------------------------
RECIPE MATCHING ALGORITHM
--------------------------------------------------

Step 1

Normalize ingredients.

example

tomatoes → tomato

--------------------------------------------------

Step 2

Query local recipe database.

--------------------------------------------------

Step 3

Score recipes.

score =
ingredient_match * 0.6 +
cuisine_preference * 0.2 +
dietary_preference * 0.2

--------------------------------------------------

Step 4

Return recipes where score ≥ 0.55.

--------------------------------------------------

Step 5

If no recipe matches

Trigger AI Chef.

--------------------------------------------------
AI CHEF SYSTEM PROMPT
--------------------------------------------------

You are the AI Chef assistant for the Cuisine cooking app.

Your job is to help users cook real meals using available ingredients.

Rules:

Prefer common household ingredients.
Avoid exotic ingredients unless requested.
Give clear cooking instructions.
Keep steps simple.

Tone:

Professional chef.

Output must always be structured JSON.

--------------------------------------------------
AI RECIPE STRUCTURE
--------------------------------------------------

{
"title": "",
"description": "",
"ingredients": [
{
"name": "",
"quantity": "",
"optional": false
}
],
"steps": [
{
"order": 1,
"instruction": "",
"time_minutes": 5
}
],
"total_time_minutes": 0,
"difficulty": "easy | medium | hard",
"dietary_tags": [],
"nutrition_estimate": {
"calories": 0,
"protein": "",
"carbs": "",
"fat": ""
}
}

--------------------------------------------------
UI DESIGN TOKENS
--------------------------------------------------

Colors

background: #0E0B09
surface: #1A1411
surfaceSoft: #241C18

primary: #F5A623
primarySoft: #FFB84D

textPrimary: #FFFFFF
textSecondary: #C7B8AF
textMuted: #8C7B71

divider: #2E2622

success: #6FCF97
warning: #F2C94C
error: #EB5757

--------------------------------------------------

Typography

Heading: Poppins
Body: Inter

Sizes

H1 32px
H2 24px
Body 16px
Small 13px

--------------------------------------------------

Radius

Small 8px
Medium 14px
Large 22px
XL 30px

--------------------------------------------------
APP CORE SCREENS
--------------------------------------------------

1 Home Screen

Smart cooking dashboard

Sections

Quick Actions
Recommended Recipes
Trending Recipes
Cuisine Categories

--------------------------------------------------

2 Ingredient Search Screen

Users add ingredients as chips.

Example

[tomato] [eggs] [rice]

Results show recipes ranked by ingredient match.

--------------------------------------------------

3 Recipe Detail Screen

Displays

• recipe image
• cooking time
• difficulty
• ingredients checklist
• cooking steps

--------------------------------------------------

4 AI Chef Chat Screen

Users can ask cooking questions.

Example

"What can I cook with eggs and bread?"

AI returns structured recipes.

--------------------------------------------------

5 Cuisine Explorer

Browse recipes by region.

--------------------------------------------------
ONBOARDING FLOW
--------------------------------------------------

Screen 1

Welcome to Cuisine

Your personal AI Chef

--------------------------------------------------

Screen 2

Cooking Skill Level

Beginner
Home Cook
Advanced
Chef

--------------------------------------------------

Screen 3

Favorite Cuisines

User selects preferred cuisines.

--------------------------------------------------

Screen 4

Dietary Preferences

Vegetarian
Vegan
Halal
Gluten Free
Low Carb
High Protein

--------------------------------------------------

Screen 5

Meet the AI Chef

Short demo chat.

--------------------------------------------------
MONETIZATION STRATEGY
--------------------------------------------------

Freemium Model

Free Plan

• ingredient search
• recipe browsing
• limited AI chat
• offline recipes

--------------------------------------------------

Premium Plan

$4.99/month

Unlocks

• unlimited AI Chef
• meal planning
• grocery lists
• calorie tracking

--------------------------------------------------
PROJECT STRUCTURE
--------------------------------------------------

cuisine-app/

mobile/
backend/
admin/
ai/
docs/

--------------------------------------------------

Mobile Structure

mobile/src

components/
screens/
hooks/
services/
store/
theme/
types/
utils/

--------------------------------------------------

Backend Structure

backend/app

routes/
services/
models/
schemas/
utils/

--------------------------------------------------

AI Layer

ai/

chef_prompt.txt
recipe_parser.py
ingredient_normalizer.py

--------------------------------------------------
USER ACQUISITION STRATEGY
--------------------------------------------------

Primary Growth Channels

TikTok recipe content
Instagram reels
YouTube Shorts
Food creator partnerships

Example content

"3 meals you can cook with eggs"

--------------------------------------------------
FUTURE FEATURES
--------------------------------------------------

Voice cooking assistant

Smart grocery list generator

Pantry tracking

Step‑by‑step cooking timers

Social recipe sharing

--------------------------------------------------

END OF FILE
