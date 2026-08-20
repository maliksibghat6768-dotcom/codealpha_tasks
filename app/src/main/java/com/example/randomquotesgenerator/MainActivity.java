package com.example.randomquotesgenerator;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private final List<Quote> quotes = new ArrayList<>();
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextView quoteText;
    private TextView quoteAuthor;
    private TextView quoteCounter;
    private TextView statusMessage;
    private MaterialCardView quoteCard;
    private MaterialButton newQuoteButton;
    private MaterialButton copyQuoteButton;
    private MaterialButton shareQuoteButton;

    private int currentIndex = -1;
    private Runnable clearStatusRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top + 8, systemBars.right, systemBars.bottom + 8);
            return insets;
        });

        bindViews();
        loadQuotes();
        getRandomQuote(false);

        newQuoteButton.setOnClickListener(v -> getRandomQuote(true));
        copyQuoteButton.setOnClickListener(v -> copyQuote());
        shareQuoteButton.setOnClickListener(v -> shareQuote());
    }

    private void bindViews() {
        quoteText = findViewById(R.id.quoteText);
        quoteAuthor = findViewById(R.id.quoteAuthor);
        quoteCounter = findViewById(R.id.quoteCounter);
        statusMessage = findViewById(R.id.statusMessage);
        quoteCard = findViewById(R.id.quoteCard);
        newQuoteButton = findViewById(R.id.newQuoteButton);
        copyQuoteButton = findViewById(R.id.copyQuoteButton);
        shareQuoteButton = findViewById(R.id.shareQuoteButton);
    }

    private void loadQuotes() {
        quotes.clear();
        quotes.add(new Quote("The only way to do great work is to love what you do.", "Steve Jobs"));
        quotes.add(new Quote("Success is not final, failure is not fatal: it is the courage to continue that counts.", "Winston Churchill"));
        quotes.add(new Quote("Believe you can and you're halfway there.", "Theodore Roosevelt"));
        quotes.add(new Quote("It does not matter how slowly you go as long as you do not stop.", "Confucius"));
        quotes.add(new Quote("In the middle of every difficulty lies opportunity.", "Albert Einstein"));
        quotes.add(new Quote("The future belongs to those who believe in the beauty of their dreams.", "Eleanor Roosevelt"));
        quotes.add(new Quote("Do what you can, with what you have, where you are.", "Theodore Roosevelt"));
        quotes.add(new Quote("What you get by achieving your goals is not as important as what you become by achieving your goals.", "Zig Ziglar"));
        quotes.add(new Quote("It is never too late to be what you might have been.", "George Eliot"));
        quotes.add(new Quote("The secret of getting ahead is getting started.", "Mark Twain"));
        quotes.add(new Quote("Happiness is not something ready made. It comes from your own actions.", "Dalai Lama"));
        quotes.add(new Quote("I have not failed. I've just found 10,000 ways that won't work.", "Thomas Edison"));
        quotes.add(new Quote("You miss 100% of the shots you don't take.", "Wayne Gretzky"));
        quotes.add(new Quote("Whether you think you can, or you think you can't — you're right.", "Henry Ford"));
        quotes.add(new Quote("The best time to plant a tree was 20 years ago. The second best time is now.", "Chinese Proverb"));
        quotes.add(new Quote("If you want to lift yourself up, lift up someone else.", "Booker T. Washington"));
        quotes.add(new Quote("Act as if what you do makes a difference. It does.", "William James"));
        quotes.add(new Quote("Quality is not an act, it is a habit.", "Aristotle"));
        quotes.add(new Quote("The only impossible journey is the one you never begin.", "Tony Robbins"));
        quotes.add(new Quote("Strive not to be a success, but rather to be of value.", "Albert Einstein"));
        quotes.add(new Quote("Don't watch the clock; do what it does. Keep going.", "Sam Levenson"));
        quotes.add(new Quote("Everything you've ever wanted is on the other side of fear.", "George Addair"));
    }

    private void getRandomQuote(boolean animate) {
        List<Quote> availableQuotes = getValidQuotes();

        if (availableQuotes.isEmpty()) {
            quoteText.setText(getString(R.string.no_quotes));
            quoteAuthor.setText("—");
            quoteCounter.setText("");
            newQuoteButton.setEnabled(false);
            copyQuoteButton.setEnabled(false);
            shareQuoteButton.setEnabled(false);
            showStatus(getString(R.string.no_quotes));
            return;
        }

        int nextIndex = pickRandomIndex(availableQuotes.size());
        Runnable update = () -> {
            currentIndex = nextIndex;
            displayQuote(availableQuotes.get(nextIndex), nextIndex, availableQuotes.size());
        };

        if (!animate) {
            update.run();
            return;
        }

        quoteCard.animate().alpha(0f).setDuration(180).withEndAction(() -> {
            update.run();
            quoteCard.animate().alpha(1f).setDuration(180).start();
        }).start();
    }

    private List<Quote> getValidQuotes() {
        List<Quote> valid = new ArrayList<>();
        for (Quote quote : quotes) {
            if (quote != null && quote.text != null && !quote.text.trim().isEmpty()) {
                valid.add(quote);
            }
        }
        return valid;
    }

    private int pickRandomIndex(int size) {
        if (size <= 1) {
            return 0;
        }

        int nextIndex = currentIndex;
        while (nextIndex == currentIndex) {
            nextIndex = random.nextInt(size);
        }
        return nextIndex;
    }

    private void displayQuote(Quote quote, int index, int total) {
        String author = (quote.author == null || quote.author.trim().isEmpty())
                ? getString(R.string.unknown_author)
                : quote.author.trim();

        quoteText.setText("“" + quote.text.trim() + "”");
        quoteAuthor.setText("— " + author);
        quoteCounter.setText(getString(R.string.quote_counter, index + 1, total));
    }

    private String getShareText() {
        List<Quote> availableQuotes = getValidQuotes();
        if (currentIndex < 0 || currentIndex >= availableQuotes.size()) {
            return "";
        }

        Quote quote = availableQuotes.get(currentIndex);
        String author = (quote.author == null || quote.author.trim().isEmpty())
                ? getString(R.string.unknown_author)
                : quote.author.trim();
        return "\"" + quote.text.trim() + "\" — " + author;
    }

    private void copyQuote() {
        String text = getShareText();
        if (text.isEmpty()) {
            showStatus(getString(R.string.no_quotes));
            return;
        }

        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard == null) {
                showStatus(getString(R.string.copy_failed));
                return;
            }
            clipboard.setPrimaryClip(ClipData.newPlainText("Quote", text));
            showStatus(getString(R.string.quote_copied));
        } catch (Exception ignored) {
            showStatus(getString(R.string.copy_failed));
        }
    }

    private void shareQuote() {
        String text = getShareText();
        if (text.isEmpty()) {
            showStatus(getString(R.string.no_quotes));
            return;
        }

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, text);
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser)));
    }

    private void showStatus(String message) {
        statusMessage.setText(message);
        if (clearStatusRunnable != null) {
            handler.removeCallbacks(clearStatusRunnable);
        }
        clearStatusRunnable = () -> statusMessage.setText("");
        handler.postDelayed(clearStatusRunnable, 2200);
    }
}
