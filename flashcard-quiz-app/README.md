# Flashcard Quiz App

A simple, clean, and fully functional flashcard study app. Open it in a browser, flip through cards, and manage your own questions and answers. Everything is saved in the browser, so your cards stay after a refresh.

## Features

- View one flashcard at a time
- Show or hide the answer
- Go to the next or previous card
- Add, edit, and delete flashcards
- Save cards in LocalStorage
- Shuffle the card order
- Restore the original example cards
- Keyboard shortcuts for studying
- Responsive layout for desktop, tablet, and phone

## Technologies used

- HTML5
- CSS3
- Vanilla JavaScript
- Browser LocalStorage

No backend, database, or API is required.

## Project structure

```text
flashcard-quiz-app/
├── index.html
├── style.css
├── script.js
└── README.md
```

## How to run the application

1. Download or clone the project.
2. Open `index.html` in a browser.
3. Start using the Flashcard Quiz App.

### Optional: VS Code Live Server

1. Open the `flashcard-quiz-app` folder in VS Code.
2. Install the Live Server extension if you do not already have it.
3. Right-click `index.html` and choose **Open with Live Server**.

## How LocalStorage works

The app stores all flashcards under the key `flashcards`.

When the app starts:

1. It checks LocalStorage for saved cards.
2. If valid cards exist, it loads them.
3. If nothing is saved, or the saved data is invalid, it creates these example cards:
   - What is Git?
   - What is Docker?
   - What is HTML?

Every add, edit, delete, shuffle, and reset updates LocalStorage. Refreshing the page does not remove your cards.

## How to add, edit, and delete cards

### Add

1. Open **Manage Flashcards**.
2. Enter a question and an answer.
3. Click **Add Flashcard**.

Empty fields are rejected. After a successful add, the form clears and the new card appears immediately.

### Edit

1. Click **Edit** next to a card in the list.
2. Change the question and/or answer in the form.
3. Click **Update Flashcard**.

Click **Cancel Edit** to leave edit mode without saving changes.

### Delete

1. Click **Delete** next to a card.
2. Confirm the prompt.

If every card is deleted, the study area shows:

> No flashcards available.  
> Create your first flashcard to start studying.

## Extra controls

- **Shuffle Cards** randomizes the order and returns you to the first card.
- **Reset Example Cards** restores the original example set after confirmation.
- **Left Arrow** goes to the previous card.
- **Right Arrow** goes to the next card.
- **Space** shows or hides the answer.

Keyboard shortcuts do not run while you are typing in a form field.
