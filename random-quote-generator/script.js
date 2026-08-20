const quotes = [
    { text: "The only way to do great work is to love what you do.", author: "Steve Jobs" },
    { text: "Success is not final, failure is not fatal: it is the courage to continue that counts.", author: "Winston Churchill" },
    { text: "Believe you can and you're halfway there.", author: "Theodore Roosevelt" },
    { text: "It does not matter how slowly you go as long as you do not stop.", author: "Confucius" },
    { text: "In the middle of every difficulty lies opportunity.", author: "Albert Einstein" },
    { text: "The future belongs to those who believe in the beauty of their dreams.", author: "Eleanor Roosevelt" },
    { text: "Do what you can, with what you have, where you are.", author: "Theodore Roosevelt" },
    { text: "What you get by achieving your goals is not as important as what you become by achieving your goals.", author: "Zig Ziglar" },
    { text: "It is never too late to be what you might have been.", author: "George Eliot" },
    { text: "The secret of getting ahead is getting started.", author: "Mark Twain" },
    { text: "Happiness is not something ready made. It comes from your own actions.", author: "Dalai Lama" },
    { text: "I have not failed. I've just found 10,000 ways that won't work.", author: "Thomas Edison" },
    { text: "You miss 100% of the shots you don't take.", author: "Wayne Gretzky" },
    { text: "Whether you think you can, or you think you can't — you're right.", author: "Henry Ford" },
    { text: "The best time to plant a tree was 20 years ago. The second best time is now.", author: "Chinese Proverb" },
    { text: "If you want to lift yourself up, lift up someone else.", author: "Booker T. Washington" },
    { text: "Act as if what you do makes a difference. It does.", author: "William James" },
    { text: "Quality is not an act, it is a habit.", author: "Aristotle" },
    { text: "The only impossible journey is the one you never begin.", author: "Tony Robbins" },
    { text: "Strive not to be a success, but rather to be of value.", author: "Albert Einstein" },
    { text: "Don't watch the clock; do what it does. Keep going.", author: "Sam Levenson" },
    { text: "Everything you've ever wanted is on the other side of fear.", author: "George Addair" }
];

const quoteTextEl = document.getElementById("quote-text");
const quoteAuthorEl = document.getElementById("quote-author");
const quoteCounterEl = document.getElementById("quote-counter");
const quoteCardEl = document.querySelector(".quote-card");
const newQuoteBtn = document.getElementById("new-quote-btn");
const copyQuoteBtn = document.getElementById("copy-quote-btn");
const shareQuoteBtn = document.getElementById("share-quote-btn");
const statusMessageEl = document.getElementById("status-message");

let currentIndex = -1;
let statusTimer = null;

function getValidQuotes() {
    if (!Array.isArray(quotes)) {
        return [];
    }

    return quotes.filter((quote) => quote && typeof quote.text === "string" && quote.text.trim() !== "");
}

function formatQuote(quote) {
    const text = quote.text.trim();
    const author = quote.author && String(quote.author).trim() ? String(quote.author).trim() : "Unknown";
    return { text, author };
}

function pickRandomIndex(availableQuotes, previousIndex) {
    if (availableQuotes.length === 0) {
        return -1;
    }

    if (availableQuotes.length === 1) {
        return 0;
    }

    let nextIndex = previousIndex;

    while (nextIndex === previousIndex) {
        nextIndex = Math.floor(Math.random() * availableQuotes.length);
    }

    return nextIndex;
}

function displayQuote(quote, index, total) {
    const formatted = formatQuote(quote);
    quoteTextEl.textContent = `“${formatted.text}”`;
    quoteAuthorEl.textContent = `— ${formatted.author}`;
    quoteCounterEl.hidden = false;
    quoteCounterEl.textContent = `Quote ${index + 1} of ${total}`;
}

function showStatus(message) {
    statusMessageEl.textContent = message;

    if (statusTimer) {
        clearTimeout(statusTimer);
    }

    statusTimer = setTimeout(() => {
        statusMessageEl.textContent = "";
    }, 2200);
}

function showErrorState(message) {
    quoteTextEl.textContent = "No quotes are available right now.";
    quoteAuthorEl.textContent = "—";
    quoteCounterEl.hidden = true;
    newQuoteBtn.disabled = true;
    copyQuoteBtn.disabled = true;
    shareQuoteBtn.disabled = true;
    showStatus(message);
}

function getRandomQuote(withAnimation) {
    const availableQuotes = getValidQuotes();

    if (availableQuotes.length === 0) {
        showErrorState("Quote collection is empty.");
        return;
    }

    const nextIndex = pickRandomIndex(availableQuotes, currentIndex);
    currentIndex = nextIndex;
    const nextQuote = availableQuotes[nextIndex];

    if (!withAnimation) {
        displayQuote(nextQuote, nextIndex, availableQuotes.length);
        return;
    }

    quoteCardEl.classList.add("is-fading");

    window.setTimeout(() => {
        displayQuote(nextQuote, nextIndex, availableQuotes.length);
        quoteCardEl.classList.remove("is-fading");
    }, 180);
}

function getShareText() {
    const availableQuotes = getValidQuotes();

    if (currentIndex < 0 || !availableQuotes[currentIndex]) {
        return "";
    }

    const formatted = formatQuote(availableQuotes[currentIndex]);
    return `"${formatted.text}" — ${formatted.author}`;
}

async function copyQuote() {
    const text = getShareText();

    if (!text) {
        showStatus("There is no quote to copy.");
        return;
    }

    try {
        if (navigator.clipboard && navigator.clipboard.writeText) {
            await navigator.clipboard.writeText(text);
        } else {
            const tempInput = document.createElement("textarea");
            tempInput.value = text;
            tempInput.setAttribute("readonly", "");
            tempInput.style.position = "absolute";
            tempInput.style.left = "-9999px";
            document.body.appendChild(tempInput);
            tempInput.select();
            const copied = document.execCommand("copy");
            document.body.removeChild(tempInput);

            if (!copied) {
                throw new Error("Clipboard unavailable");
            }
        }

        showStatus("Quote copied!");
    } catch (error) {
        showStatus("Unable to copy. Please copy the quote manually.");
    }
}

async function shareQuote() {
    const text = getShareText();

    if (!text) {
        showStatus("There is no quote to share.");
        return;
    }

    if (navigator.share) {
        try {
            await navigator.share({
                title: "Random Quote Generator",
                text
            });
            showStatus("Quote shared.");
            return;
        } catch (error) {
            if (error && error.name === "AbortError") {
                return;
            }
        }
    }

    await copyQuote();
}

document.addEventListener("DOMContentLoaded", () => {
    getRandomQuote(false);

    newQuoteBtn.addEventListener("click", () => getRandomQuote(true));
    copyQuoteBtn.addEventListener("click", copyQuote);
    shareQuoteBtn.addEventListener("click", shareQuote);
});
