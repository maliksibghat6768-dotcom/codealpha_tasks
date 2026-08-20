package com.example.flashcardquiz;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Flashcard> flashcards = new ArrayList<>();

    private TextView cardLabel;
    private TextView cardText;
    private TextView emptyState;
    private TextView counterText;
    private TextView questionError;
    private TextView answerError;
    private TextView formMessage;
    private MaterialButton toggleAnswerButton;
    private MaterialButton previousButton;
    private MaterialButton nextButton;
    private MaterialButton shuffleButton;
    private MaterialButton resetButton;
    private MaterialButton submitButton;
    private MaterialButton cancelEditButton;
    private TextInputEditText questionInput;
    private TextInputEditText answerInput;
    private LinearLayout flashcardList;

    private int currentIndex = 0;
    private boolean answerVisible = false;
    private String editingId = null;
    private Runnable hideMessageRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        loadFlashcards();
        displayFlashcard();
        renderFlashcardList();
        setupListeners();
    }

    private void bindViews() {
        cardLabel = findViewById(R.id.cardLabel);
        cardText = findViewById(R.id.cardText);
        emptyState = findViewById(R.id.emptyState);
        counterText = findViewById(R.id.counterText);
        questionError = findViewById(R.id.questionError);
        answerError = findViewById(R.id.answerError);
        formMessage = findViewById(R.id.formMessage);
        toggleAnswerButton = findViewById(R.id.toggleAnswerButton);
        previousButton = findViewById(R.id.previousButton);
        nextButton = findViewById(R.id.nextButton);
        shuffleButton = findViewById(R.id.shuffleButton);
        resetButton = findViewById(R.id.resetButton);
        submitButton = findViewById(R.id.submitButton);
        cancelEditButton = findViewById(R.id.cancelEditButton);
        questionInput = findViewById(R.id.questionInput);
        answerInput = findViewById(R.id.answerInput);
        flashcardList = findViewById(R.id.flashcardList);
    }

    private void setupListeners() {
        toggleAnswerButton.setOnClickListener(v -> toggleAnswer());
        nextButton.setOnClickListener(v -> nextCard());
        previousButton.setOnClickListener(v -> previousCard());
        shuffleButton.setOnClickListener(v -> shuffleCards());
        resetButton.setOnClickListener(v -> resetExampleCards());
        submitButton.setOnClickListener(v -> handleFormSubmit());
        cancelEditButton.setOnClickListener(v -> resetForm());
    }

    private void loadFlashcards() {
        flashcards.clear();
        flashcards.addAll(FlashcardStorage.loadFlashcards(this));
    }

    private void saveFlashcards() {
        FlashcardStorage.saveFlashcards(this, flashcards);
    }

    private void displayFlashcard() {
        boolean hasCards = !flashcards.isEmpty();

        emptyState.setVisibility(hasCards ? View.GONE : View.VISIBLE);
        cardLabel.setVisibility(hasCards ? View.VISIBLE : View.GONE);
        cardText.setVisibility(hasCards ? View.VISIBLE : View.GONE);
        toggleAnswerButton.setEnabled(hasCards);
        shuffleButton.setEnabled(flashcards.size() >= 2);
        previousButton.setEnabled(hasCards && currentIndex > 0);
        nextButton.setEnabled(hasCards && currentIndex < flashcards.size() - 1);

        if (!hasCards) {
            currentIndex = 0;
            answerVisible = false;
            cardText.setText("");
            counterText.setText(getString(R.string.counter_format, 0, 0));
            toggleAnswerButton.setText(R.string.show_answer);
            return;
        }

        if (currentIndex >= flashcards.size()) {
            currentIndex = flashcards.size() - 1;
        }

        Flashcard card = flashcards.get(currentIndex);
        cardLabel.setText(answerVisible ? R.string.answer_label : R.string.question_label);
        cardText.setText(answerVisible ? card.answer : card.question);
        toggleAnswerButton.setText(answerVisible ? R.string.hide_answer : R.string.show_answer);
        counterText.setText(getString(R.string.counter_format, currentIndex + 1, flashcards.size()));
    }

    private void showAnswer() {
        if (flashcards.isEmpty()) {
            return;
        }
        answerVisible = true;
        displayFlashcard();
    }

    private void hideAnswer() {
        answerVisible = false;
        displayFlashcard();
    }

    private void toggleAnswer() {
        if (flashcards.isEmpty()) {
            return;
        }
        if (answerVisible) {
            hideAnswer();
        } else {
            showAnswer();
        }
    }

    private void nextCard() {
        if (currentIndex < flashcards.size() - 1) {
            currentIndex += 1;
            hideAnswer();
        }
    }

    private void previousCard() {
        if (currentIndex > 0) {
            currentIndex -= 1;
            hideAnswer();
        }
    }

    private void handleFormSubmit() {
        String question = textOf(questionInput);
        String answer = textOf(answerInput);
        boolean isValid = true;

        clearErrors();

        if (TextUtils.isEmpty(question)) {
            showError(questionError, getString(R.string.error_question));
            isValid = false;
        }
        if (TextUtils.isEmpty(answer)) {
            showError(answerError, getString(R.string.error_answer));
            isValid = false;
        }
        if (!isValid) {
            return;
        }

        if (editingId != null) {
            updateFlashcard(question, answer);
        } else {
            addFlashcard(question, answer);
        }
    }

    private void addFlashcard(String question, String answer) {
        flashcards.add(new Flashcard(UUID.randomUUID().toString(), question, answer));
        saveFlashcards();
        currentIndex = flashcards.size() - 1;
        hideAnswer();
        renderFlashcardList();
        resetForm();
        showFormMessage(getString(R.string.added_message));
    }

    private void updateFlashcard(String question, String answer) {
        int index = findIndexById(editingId);
        if (index == -1) {
            resetForm();
            showFormMessage(getString(R.string.missing_card_message));
            renderFlashcardList();
            displayFlashcard();
            return;
        }

        Flashcard card = flashcards.get(index);
        card.question = question;
        card.answer = answer;
        saveFlashcards();
        currentIndex = index;
        hideAnswer();
        renderFlashcardList();
        resetForm();
        showFormMessage(getString(R.string.updated_message));
    }

    private void editFlashcard(String id) {
        int index = findIndexById(id);
        if (index == -1) {
            showFormMessage(getString(R.string.missing_card_message));
            renderFlashcardList();
            displayFlashcard();
            return;
        }

        Flashcard card = flashcards.get(index);
        editingId = id;
        questionInput.setText(card.question);
        answerInput.setText(card.answer);
        submitButton.setText(R.string.update_flashcard);
        cancelEditButton.setVisibility(View.VISIBLE);
        clearErrors();
        questionInput.requestFocus();
    }

    private void deleteFlashcard(String id) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.delete_confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    int index = findIndexById(id);
                    if (index == -1) {
                        renderFlashcardList();
                        displayFlashcard();
                        return;
                    }

                    flashcards.remove(index);
                    saveFlashcards();

                    if (id.equals(editingId)) {
                        resetForm();
                    }
                    if (currentIndex >= flashcards.size()) {
                        currentIndex = Math.max(0, flashcards.size() - 1);
                    }

                    hideAnswer();
                    renderFlashcardList();
                })
                .show();
    }

    private void renderFlashcardList() {
        flashcardList.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        if (flashcards.isEmpty()) {
            TextView emptyItem = new TextView(this);
            emptyItem.setText(R.string.empty_list);
            emptyItem.setTextColor(getColor(R.color.text_muted));
            emptyItem.setPadding(8, 8, 8, 8);
            flashcardList.addView(emptyItem);
            return;
        }

        for (Flashcard card : flashcards) {
            View item = inflater.inflate(R.layout.item_flashcard, flashcardList, false);
            TextView itemQuestion = item.findViewById(R.id.itemQuestion);
            TextView itemAnswer = item.findViewById(R.id.itemAnswer);
            MaterialButton editButton = item.findViewById(R.id.itemEditButton);
            MaterialButton deleteButton = item.findViewById(R.id.itemDeleteButton);

            itemQuestion.setText(getString(R.string.list_question, card.question));
            itemAnswer.setText(getString(R.string.list_answer, card.answer));
            editButton.setOnClickListener(v -> editFlashcard(card.id));
            deleteButton.setOnClickListener(v -> deleteFlashcard(card.id));
            flashcardList.addView(item);
        }
    }

    private void shuffleCards() {
        if (flashcards.size() < 2) {
            return;
        }
        Collections.shuffle(flashcards);
        saveFlashcards();
        currentIndex = 0;
        hideAnswer();
        renderFlashcardList();
    }

    private void resetExampleCards() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.reset_confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    flashcards.clear();
                    flashcards.addAll(FlashcardStorage.defaultFlashcards());
                    saveFlashcards();
                    currentIndex = 0;
                    resetForm();
                    hideAnswer();
                    renderFlashcardList();
                    showFormMessage(getString(R.string.restored_message));
                })
                .show();
    }

    private void resetForm() {
        editingId = null;
        questionInput.setText("");
        answerInput.setText("");
        clearErrors();
        submitButton.setText(R.string.add_flashcard);
        cancelEditButton.setVisibility(View.GONE);
    }

    private void showFormMessage(String message) {
        formMessage.setText(message);
        if (hideMessageRunnable != null) {
            handler.removeCallbacks(hideMessageRunnable);
        }
        hideMessageRunnable = () -> formMessage.setText("");
        handler.postDelayed(hideMessageRunnable, 2500);
    }

    private void clearErrors() {
        questionError.setVisibility(View.GONE);
        answerError.setVisibility(View.GONE);
        questionError.setText("");
        answerError.setText("");
    }

    private void showError(TextView target, String message) {
        target.setText(message);
        target.setVisibility(View.VISIBLE);
    }

    private int findIndexById(String id) {
        for (int i = 0; i < flashcards.size(); i++) {
            if (flashcards.get(i).id.equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
