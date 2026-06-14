<h1 align="center">Listo - AI Powered Notes App (Listo)</h1>
<p align="center">
  <img src="https://skillicons.dev/icons?i=kotlin,androidstudio,sqlite,ktor,materialui" />
</p>

---

## 📌 What is Listo?

**Listo** is a simple Android app for managing notes. It uses Google Gemini AI to help you write notes, set alarms, and search your notes using everyday questions.

<p align="center">
  <img src="https://github.com/user-attachments/assets/86772915-c315-4d4f-b072-b78bf0362746" width="30%" alt="Listo App Screenshot 1" />
  &nbsp;&nbsp;&nbsp;
  <img src="https://github.com/user-attachments/assets/5437898d-f3ef-419e-93db-9c0b98da7713" width="30%" alt="Listo App Screenshot 2" />
  &nbsp;&nbsp;&nbsp;
  <img src="https://github.com/user-attachments/assets/196e923a-7525-4454-890b-902e8942c8f9" width="30%" alt="Listo App Screenshot 3" />
</p>


---

## ✨ Key Features

* 🤖 **AI Assistant**: Chat with the assistant to write notes or ask questions about things you previously saved.
* 🎙️ **Voice Control**: Talk to the assistant through your microphone and listen to its responses out loud.
* ⏰ **Reminders & Alarms**: Tell the assistant to set an alarm or add a calendar event and it will configure it on your phone automatically.
* 🧠 **Context-Based Search**: Search notes by their meaning. The app understands the context of your search instead of just matching exact words.
* 💾 **Offline Storage**: Your notes are saved securely on your device allowing you to access them without an internet connection.
* 🎨 **Adaptive Design**: Note card colors adjust automatically to Light and Dark modes for clear readability.

---

## 🛠️ Tech Stack & Architecture

* **Architecture**: **MVVM + Clean Architecture** (organizes the code into clean, manageable layers by separating UI design from business logic).
* **Dependency Injection**: **Koin** (automatically connects and manages app components).
* **Networking**: **Ktor** (handles lightweight network calls to retrieve text coordinates for search).
* **AI Integration**: **Google Generative AI SDK** (powers the Gemini 2.5 Flash chatbot and search engine).
* **Database**: **Room** (saves your notes locally on your device securely).
* **UI Design**: **Jetpack Compose & Material 3** (creates a modern, clean and responsive user interface).

---

## 🧠 How It Works: Semantic Search

To understand how the app searches notes by their meaning (semantic search) rather than just looking for exact keyword matches, it uses two core concepts: **Text Embeddings** and the **Cosine Similarity** formula.

### 1. What are Text Embeddings?
An **embedding** is a way of translating human language (words, sentences or paragraphs) into a long list of decimal numbers (called as *vector*). 
* **The Concept:** Instead of looking at words as letters, AI models analyze the semantic meaning behind them. The model places these concepts into a multi-dimensional space where similar concepts sit close to each other.
* **Example:** The phrase *"buy milk"* and *"grocery run"* share zero identical words but their mathematical embeddings will contain highly similar number patterns because their real-world meanings are closely related.

### 2. What is the Cosine Function / Cosine Similarity?
**Cosine Similarity** is a mathematical formula used to measure how similar two lists of numbers (vectors) are.
* **The Concept:** Think of each note's meaning as a direction. If two notes talk about similar topics they point in almost the same direction.
* **The Math:** The formula measures the angle between these directions:
  * A value of **1.0** means they point in the exact same direction (perfect semantic match).
  * A value of **0.0** means they point in completely different directions (no relationship).

### 3. How It Is Used in Listo
Here is the step-by-step process of how this is applied in the app:
1. **Creation:** When you write and save a note, the app sends its text to the Google Gemini API (using the Ktor client).
2. **Generation:** Gemini converts the note into a 768-digit embedding vector.
3. **Storage:** The app saves both the note's text and this list of numbers (converted to a string format) into the local Room database.
4. **Search Query:** When you search (e.g., *"What do I need to get from the supermarket?"*), the app requests an embedding vector for that search term.
5. **Comparison:** The app retrieves all notes from the database, calculates the Cosine Similarity score between the search vector and every note's vector and sorts the list.
6. **Result:** The most relevant notes appear at the top, even if they don't match the exact words you searched for.

---

## 🔐 Setup & Security

To run the project locally, you must secure your API key to prevent it from being uploaded to public code repositories:

1. Open the [local.properties](file:///c:/Users/wwwni/AndroidStudioProjects/Shopping_List/local.properties) file at the root of your project.
2. Add your Gemini API key
   ```properties
   GEMINI_API_KEY=your_actual_api_key_here
   ```
3. Click **Sync Project with Gradle Files** in Android Studio.
