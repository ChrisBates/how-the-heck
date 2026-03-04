# 🤔 How The Heck?

> An in-game AI assistant for Minecraft — ask it anything about your modpack, get recipes, and plan big builds!

Built for **ATM10 Skyblock** (Minecraft 1.21.1 + NeoForge), but works in any NeoForge modpack.

---

## 🎮 What Does It Do?

Ever been stuck in a modpack and had no idea what to do next? That's what **How The Heck** is for!

Press **H** in-game (or type `/hth`) to open the assistant. It's got two modes:

### 💬 Chat Mode
Ask it anything! For example:
- *"How do I get started in skyblock?"*
- *"What does Mekanism do?"*
- *"How do I make an energy cube?"*

It gives short, easy-to-understand answers — no reading a massive wiki page!

If you mention an item name, it will **automatically look up the real recipe from JEI** and use that to give you accurate info for your specific modpack.

### 📋 Projects Mode
Got a big goal like "build an automatic farm" or "set up Mekanism"? Hit **"Plan with AI"** and it will break your goal down into a step-by-step to-do list automatically. Tick things off as you go!

You can have multiple projects running at the same time. Your lists save automatically and come back when you rejoin the world.

---

## ✨ Features

- 💬 **Chat with AI** — ask questions, get simple answers
- 📋 **Project planning** — AI breaks down big goals into todo steps
- 🔍 **JEI recipe lookup** — automatically finds real recipes from your modpack
- ⚙️ **Easy setup screen** — configure everything inside the game, no file editing needed
- 🤖 **Works with ChatGPT, Claude, Gemini, or local AI** (Ollama)
- 💾 **Saves your projects per world**
- ⌨️ Press **H** or type `/hth` to open

---

## 📋 Requirements

You need two things before you can use this mod:

1. **Java 21** — the version of Java that Minecraft 1.21 needs
2. **ATM10 (or any NeoForge 1.21.1 modpack)** — already installed and working
3. **An AI API key** — a free or paid account with one of the supported AI services

### ☕ Do I already have Java 21?

Open a terminal (search for "Command Prompt" on Windows, or "Terminal" on Mac) and type:

```
java -version
```

If you see a number starting with **21**, you're good! Skip to the [Installation](#-installation) section.

If you see a different number, or get an error, follow the steps below for your computer.

---

<details>
<summary>🪟 <strong>Install Java 21 on Windows 11</strong> — click to expand</summary>

<br>

Java 21 is the version you need for Minecraft 1.21. We'll install it from **Adoptium** — it's free, safe, and the one most Minecraft modders use.

**Step 1 — Download the installer**

👉 Go to: **https://adoptium.net/temurin/releases/?version=21**

On the page, make sure these filters are set:
- **Version:** 21 - LTS
- **Operating System:** Windows
- **Architecture:** x64 *(most computers — if you're not sure, pick this one)*
- **Package Type:** JDK
- **File Type:** .msi

Then click the big **Download** button.

> 💡 If you have a new laptop with an "ARM" processor (pretty rare on Windows), pick **aarch64** instead of x64.

---

**Step 2 — Run the installer**

1. Open your **Downloads** folder
2. Double-click the file that ends in `.msi` (something like `OpenJDK21U-jdk_x64_windows_hotspot_21...msi`)
3. Click **Yes** if Windows asks *"Do you want to allow this app to make changes?"*
4. Click **Next** on the welcome screen
5. On the **Custom Setup** screen, leave everything as it is (the checkboxes for "Add to PATH" and "Set JAVA_HOME" should already be ticked ✅)
6. Click **Next**, then **Install**
7. Click **Finish** when it's done

---

**Step 3 — Check it worked**

1. Press **Win + R** on your keyboard, type `cmd`, and press Enter
2. In the black window that opens, type:
   ```
   java -version
   ```
3. You should see something like:
   ```
   openjdk version "21.0.10" ...
   OpenJDK Runtime Environment Temurin-21.0.10...
   ```
   The important bit is that it says **21** at the start. ✅

> 🔧 If it says `java is not recognised`, try **closing and reopening** the Command Prompt window and trying again. If it still doesn't work, restart your computer.

</details>

---

<details>
<summary>🍎 <strong>Install Java 21 on macOS</strong> — click to expand</summary>

<br>

Java 21 is the version you need for Minecraft 1.21. We'll install it from **Adoptium** — it's free, safe, and the one most Minecraft modders use.

**Step 1 — Figure out your Mac type**

Click the 🍎 Apple menu in the top-left corner of your screen → **About This Mac**.

- If it says **Apple M1**, **M2**, **M3**, or **M4** → you have an **Apple Silicon** Mac
- If it says **Intel** → you have an **Intel** Mac

You'll need to know this for the download.

---

**Step 2 — Download the installer**

👉 Go to: **https://adoptium.net/temurin/releases/?version=21**

On the page, set these filters:
- **Version:** 21 - LTS
- **Operating System:** macOS
- **Architecture:** `aarch64` *(Apple Silicon — M1/M2/M3/M4)* **or** `x64` *(Intel Mac)*
- **Package Type:** JDK
- **File Type:** .pkg

Then click the big **Download** button.

> 💡 Adoptium will try to detect your Mac type automatically — if you visit the page and it pre-selects something, it's probably right!

---

**Step 3 — Run the installer**

1. Open your **Downloads** folder (the stack icon in your dock)
2. Double-click the `.pkg` file
3. Click **Continue** through the screens
4. Click **Install**
5. Enter your Mac password if asked
6. Click **Close** when it's done

---

**Step 4 — Check it worked**

1. Press **Cmd + Space**, type `Terminal`, and press Enter
2. In the window that opens, type:
   ```
   java -version
   ```
3. You should see something like:
   ```
   openjdk version "21.0.10" ...
   OpenJDK Runtime Environment Temurin-21.0.10...
   ```
   The important bit is that it says **21** at the start. ✅

> 🔧 If it says `command not found`, try closing and reopening Terminal and trying again. If it still doesn't work, restart your Mac.

</details>

---

## 🚀 Installation

**Step 1 — Download the mod**

👉 Grab the latest `howtheheck-X.X.X.jar` from the [Releases page](https://github.com/ChrisBates/how-the-heck/releases).

**Step 2 — Put it in your mods folder**

If you use **CurseForge**:
1. Open the CurseForge app
2. Find your ATM10 Skyblock profile
3. Click the **three dots (⋯)** next to the Play button
4. Click **Open Folder**
5. Open the **`mods`** folder inside
6. Drop the `.jar` file in there

If you play with a manual install, the mods folder is at:
- **Windows:** `%appdata%\.minecraft\mods`
- **Mac:** `~/Library/Application Support/minecraft/mods`

**Step 3 — Launch Minecraft and set up your AI**

1. Start your modpack as normal
2. Load into a world
3. Press **H** to open How The Heck
4. Click the **⚙ gear button** in the top right corner
5. Follow the setup instructions below 👇

---

## 🤖 Setting Up Your AI

You need an AI "API key" — think of it like a password that lets the mod talk to an AI service on your behalf. Most services have a free tier you can start with.

Click the gear ⚙ in the top-right of the How The Heck screen to open Settings.

---

### Which AI should I pick?

| AI | Cost | Speed | Sign up at |
|---|---|---|---|
| **Google Gemini** ⭐ | Free tier available | Fast | [aistudio.google.com](https://aistudio.google.com) |
| **OpenAI (ChatGPT)** | Pay as you go | Fast | [platform.openai.com](https://platform.openai.com) |
| **Anthropic (Claude)** | Pay as you go | Fast | [console.anthropic.com](https://console.anthropic.com) |
| **Ollama** (local) | Free | Depends on your PC | [ollama.com](https://ollama.com) |

> 💡 **Gemini is the easiest to start with** — it has a free tier and you can get a key in about 2 minutes.

---

<details>
<summary>🔑 <strong>Get a Gemini API key (free)</strong> — click to expand</summary>

<br>

1. Go to **https://aistudio.google.com/apikey**
2. Sign in with your Google account
3. Click **Create API key**
4. Copy the key (it starts with `AIza...`)
5. In the How The Heck settings screen:
   - Set **Provider** to `Google Gemini`
   - Paste your key into **API Key**
   - The **Model** and **Endpoint** will fill in automatically
6. Click **Save**

That's it! 🎉

</details>

---

<details>
<summary>🔑 <strong>Get an OpenAI (ChatGPT) API key</strong> — click to expand</summary>

<br>

1. Go to **https://platform.openai.com/api-keys**
2. Sign in (or create an account)
3. Click **+ Create new secret key**
4. Give it a name like "minecraft" and click **Create**
5. **Copy the key immediately** — you won't be able to see it again! (It starts with `sk-...`)
6. In the How The Heck settings screen:
   - Set **Provider** to `OpenAI / Compatible`
   - Paste your key into **API Key**
   - Pick a **Model** (gpt-5.2 is the best, gpt-4.1-mini is cheaper)
7. Click **Save**

> 💡 You'll need to add a small amount of credit to your OpenAI account to use the API. A few dollars goes a long way.

</details>

---

<details>
<summary>🔑 <strong>Get an Anthropic (Claude) API key</strong> — click to expand</summary>

<br>

1. Go to **https://console.anthropic.com**
2. Sign in (or create an account)
3. Click **API Keys** in the left menu
4. Click **+ Create Key**
5. Copy the key (it starts with `sk-ant-...`)
6. In the How The Heck settings screen:
   - Set **Provider** to `Anthropic (Claude)`
   - Paste your key into **API Key**
   - Pick a **Model** (claude-sonnet is the best all-rounder)
7. Click **Save**

</details>

---

<details>
<summary>🖥️ <strong>Use Ollama (free, runs on your computer)</strong> — click to expand</summary>

<br>

Ollama lets you run AI models for free, right on your own computer — no API key needed! The catch is your computer needs to be reasonably powerful (8GB+ RAM recommended).

1. Go to **https://ollama.com** and download Ollama for your OS
2. Install it and open a terminal
3. Run a model — for example:
   ```
   ollama pull llama3.1
   ```
4. Ollama runs a local server at `http://localhost:11434`
5. In the How The Heck settings screen:
   - Set **Provider** to `OpenAI / Compatible`
   - Leave **API Key** empty
   - Set **Endpoint** to `http://localhost:11434/v1/chat/completions`
   - Set **Model** to `Custom` and type `llama3.1` (or whatever model you downloaded)
6. Click **Save**

</details>

---

## 🕹️ How to Use It

| Action | How |
|---|---|
| Open the assistant | Press **H** in-game, or type `/hth` |
| Ask a question | Type in the box at the bottom and press **Enter** or click **Ask** |
| Open settings | Click the **⚙** button (top right of the screen) |
| Switch to Projects | Click the **Projects** tab at the top |
| Create a new project | Click **New Project** in the Projects tab |
| AI-plan a project | Click **Plan with AI** and describe your goal |
| Tick off a step | Click the checkbox ☐ next to any step |
| Close the screen | Press **Escape** |

---

## 🙋 FAQ

**Q: The mod opened but my messages aren't sending / I get an error**
→ Check your API key in the ⚙ settings. Make sure you've got the right provider selected and the key is pasted in correctly.

**Q: Can my friend use this too?**
→ Yes! They just need to install the mod and set up their own API key. Projects are saved locally on each player's computer.

**Q: Will it work in other modpacks?**
→ Yes, as long as the modpack uses **NeoForge 1.21.1**. It also works without JEI — you just won't get automatic recipe lookups.

**Q: Is my API key safe?**
→ Your API key is stored in the config file on your own computer. It's only ever sent directly to the AI provider you chose (Google, OpenAI, etc.) — we don't store it anywhere.

**Q: How do I change the keybind from H to something else?**
→ Go to **Options → Controls → Key Binds** in Minecraft and search for "How The Heck".

---

## 🏗️ Building From Source

Want to tweak the mod yourself? You'll need **Java 21** and **Git**.

```bash
git clone https://github.com/ChrisBates/how-the-heck.git
cd how-the-heck
./gradlew build
```

The built mod will be at `build/libs/howtheheck-X.X.X.jar`.

To test it in a dev Minecraft instance:
```bash
./gradlew runClient
```

---

## 📜 Licence

All Rights Reserved © Chris Bates. Feel free to use this in your own modpacks!
