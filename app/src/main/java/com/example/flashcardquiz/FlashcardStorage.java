package com.example.flashcardquiz;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Saves and loads flashcards with SharedPreferences,
 * similar to browser LocalStorage.
 */
public class FlashcardStorage {
    private static final String PREFS_NAME = "flashcard_quiz_prefs";
    private static final String KEY_FLASHCARDS = "flashcards";

    public static List<Flashcard> defaultFlashcards() {
        List<Flashcard> cards = new ArrayList<>();
        cards.add(new Flashcard("default-1", "What is Git?",
                "Git is a distributed version control system."));
        cards.add(new Flashcard("default-2", "What is Docker?",
                "Docker is a platform used to build, package, and run applications in containers."));
        cards.add(new Flashcard("default-3", "What is HTML?",
                "HTML is the standard markup language used to structure web pages."));
        return cards;
    }

    public static List<Flashcard> loadFlashcards(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String stored = prefs.getString(KEY_FLASHCARDS, null);

        if (stored == null || stored.trim().isEmpty()) {
            List<Flashcard> defaults = defaultFlashcards();
            saveFlashcards(context, defaults);
            return defaults;
        }

        try {
            JSONArray array = new JSONArray(stored);
            List<Flashcard> cards = new ArrayList<>();

            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.optJSONObject(i);
                if (object == null) {
                    continue;
                }

                String question = object.optString("question", "").trim();
                String answer = object.optString("answer", "").trim();
                if (question.isEmpty() || answer.isEmpty()) {
                    continue;
                }

                String id = object.optString("id", "");
                if (id.isEmpty()) {
                    id = UUID.randomUUID().toString();
                }
                cards.add(new Flashcard(id, question, answer));
            }

            return cards;
        } catch (Exception ignored) {
            List<Flashcard> defaults = defaultFlashcards();
            saveFlashcards(context, defaults);
            return defaults;
        }
    }

    public static void saveFlashcards(Context context, List<Flashcard> flashcards) {
        JSONArray array = new JSONArray();

        try {
            for (Flashcard card : flashcards) {
                JSONObject object = new JSONObject();
                object.put("id", card.id);
                object.put("question", card.question);
                object.put("answer", card.answer);
                array.put(object);
            }
        } catch (Exception ignored) {
            // Saving should never crash the study screen.
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_FLASHCARDS, array.toString())
                .apply();
    }
}
