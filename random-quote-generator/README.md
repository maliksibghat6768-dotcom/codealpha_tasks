# Random Quote Generator

A simple, clean web app that displays random inspirational quotes and their authors. Open the page to see a quote immediately, then click **New Quote** for another one.

## Features

- Random quote on startup
- New Quote button
- Different quote on each click (no consecutive repeats)
- Author display
- Quote counter
- Copy Quote
- Share Quote (falls back to copy if Web Share is unavailable)
- Responsive design for desktop, tablet, and phones
- Smooth fade when quotes change

## Technologies

- HTML5
- CSS3
- JavaScript

## How to Run

1. Download or clone the project.
2. Open the `random-quote-generator` folder.
3. Open `index.html` in a web browser.
4. Click **New Quote** to generate quotes.

### Optional: VS Code Live Server

1. Open the folder in Visual Studio Code.
2. Install the **Live Server** extension if you do not have it.
3. Right-click `index.html` and choose **Open with Live Server**.

## How JavaScript Works

- Quotes are stored in a local `quotes` array. No backend or API is used.
- `getRandomQuote()` picks a random valid quote and avoids repeating the current one when more than one quote exists.
- `displayQuote()` updates the quote text, author, and counter.
- `copyQuote()` copies `"Quote text" — Author` to the clipboard.
- `shareQuote()` uses the Web Share API when available, otherwise copies the quote.
- On `DOMContentLoaded`, a random quote is shown right away so the card is never empty.
