package com.example.flashcardquiz;

public class Flashcard {
    public final String id;
    public String question;
    public String answer;

    public Flashcard(String id, String question, String answer) {
        this.id = id;
        this.question = question;
        this.answer = answer;
    }
}
