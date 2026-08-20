const STORAGE_KEY = "flashcards";

const DEFAULT_FLASHCARDS = [
  {
    id: "default-1",
    question: "What is Git?",
    answer: "Git is a distributed version control system."
  },
  {
    id: "default-2",
    question: "What is Docker?",
    answer: "Docker is a platform used to build, package, and run applications in containers."
  },
  {
    id: "default-3",
    question: "What is HTML?",
    answer: "HTML is the standard markup language used to structure web pages."
  }
];

const elements = {
  flashcard: document.getElementById("flashcard"),
  cardLabel: document.getElementById("card-label"),
  cardText: document.getElementById("card-text"),
  emptyState: document.getElementById("empty-state"),
  toggleAnswerBtn: document.getElementById("toggle-answer-btn"),
  prevBtn: document.getElementById("prev-btn"),
  nextBtn: document.getElementById("next-btn"),
  counter: document.getElementById("counter"),
  shuffleBtn: document.getElementById("shuffle-btn"),
  resetBtn: document.getElementById("reset-btn"),
  form: document.getElementById("flashcard-form"),
  questionInput: document.getElementById("question-input"),
  answerInput: document.getElementById("answer-input"),
  questionError: document.getElementById("question-error"),
  answerError: document.getElementById("answer-error"),
  submitBtn: document.getElementById("submit-btn"),
  cancelEditBtn: document.getElementById("cancel-edit-btn"),
  formMessage: document.getElementById("form-message"),
  flashcardList: document.getElementById("flashcard-list")
};

let flashcards = [];
let currentIndex = 0;
let answerVisible = false;
let editingId = null;
let messageTimeoutId = null;

function createId() {
  return `${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

function loadFlashcards() {
  try {
    const stored = localStorage.getItem(STORAGE_KEY);

    if (!stored) {
      flashcards = DEFAULT_FLASHCARDS.map((card) => ({ ...card }));
      saveFlashcards();
      return;
    }

    const parsed = JSON.parse(stored);

    if (!Array.isArray(parsed)) {
      flashcards = DEFAULT_FLASHCARDS.map((card) => ({ ...card }));
      saveFlashcards();
      return;
    }

    flashcards = parsed
      .filter((card) => card && typeof card.question === "string" && typeof card.answer === "string")
      .map((card) => ({
        id: typeof card.id === "string" ? card.id : createId(),
        question: card.question,
        answer: card.answer
      }));
  } catch (error) {
    flashcards = DEFAULT_FLASHCARDS.map((card) => ({ ...card }));
    saveFlashcards();
  }
}

function saveFlashcards() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(flashcards));
}

function displayFlashcard() {
  const hasCards = flashcards.length > 0;

  elements.emptyState.hidden = hasCards;
  elements.cardLabel.hidden = !hasCards;
  elements.cardText.hidden = !hasCards;
  elements.toggleAnswerBtn.disabled = !hasCards;
  elements.shuffleBtn.disabled = flashcards.length < 2;
  elements.prevBtn.disabled = !hasCards || currentIndex <= 0;
  elements.nextBtn.disabled = !hasCards || currentIndex >= flashcards.length - 1;

  if (!hasCards) {
    currentIndex = 0;
    answerVisible = false;
    elements.cardText.textContent = "";
    elements.counter.textContent = "0 / 0";
    elements.toggleAnswerBtn.textContent = "Show Answer";
    return;
  }

  if (currentIndex >= flashcards.length) {
    currentIndex = flashcards.length - 1;
  }

  const card = flashcards[currentIndex];
  elements.cardLabel.textContent = answerVisible ? "Answer" : "Question";
  elements.cardText.textContent = answerVisible ? card.answer : card.question;
  elements.toggleAnswerBtn.textContent = answerVisible ? "Hide Answer" : "Show Answer";
  elements.counter.textContent = `${currentIndex + 1} / ${flashcards.length}`;
}

function showAnswer() {
  if (!flashcards.length) {
    return;
  }

  answerVisible = true;
  displayFlashcard();
}

function hideAnswer() {
  answerVisible = false;
  displayFlashcard();
}

function toggleAnswer() {
  if (!flashcards.length) {
    return;
  }

  if (answerVisible) {
    hideAnswer();
  } else {
    showAnswer();
  }
}

function nextCard() {
  if (currentIndex < flashcards.length - 1) {
    currentIndex += 1;
    hideAnswer();
  }
}

function previousCard() {
  if (currentIndex > 0) {
    currentIndex -= 1;
    hideAnswer();
  }
}

function showFormMessage(message) {
  elements.formMessage.textContent = message;
  clearTimeout(messageTimeoutId);
  messageTimeoutId = setTimeout(() => {
    elements.formMessage.textContent = "";
  }, 2500);
}

function clearErrors() {
  elements.questionError.textContent = "";
  elements.answerError.textContent = "";
}

function validateForm() {
  const question = elements.questionInput.value.trim();
  const answer = elements.answerInput.value.trim();
  let isValid = true;

  clearErrors();

  if (!question) {
    elements.questionError.textContent = "Please enter a question.";
    isValid = false;
  }

  if (!answer) {
    elements.answerError.textContent = "Please enter an answer.";
    isValid = false;
  }

  return isValid ? { question, answer } : null;
}

function resetForm() {
  editingId = null;
  elements.form.reset();
  clearErrors();
  elements.submitBtn.textContent = "Add Flashcard";
  elements.cancelEditBtn.hidden = true;
}

function addFlashcard(question, answer) {
  flashcards.push({
    id: createId(),
    question,
    answer
  });
  saveFlashcards();
  currentIndex = flashcards.length - 1;
  hideAnswer();
  renderFlashcardList();
  resetForm();
  showFormMessage("Flashcard added.");
}

function updateFlashcard(question, answer) {
  const index = flashcards.findIndex((card) => card.id === editingId);

  if (index === -1) {
    resetForm();
    showFormMessage("That flashcard no longer exists.");
    renderFlashcardList();
    displayFlashcard();
    return;
  }

  flashcards[index] = {
    ...flashcards[index],
    question,
    answer
  };
  saveFlashcards();
  currentIndex = index;
  hideAnswer();
  renderFlashcardList();
  resetForm();
  showFormMessage("Flashcard updated.");
}

function editFlashcard(id) {
  const card = flashcards.find((item) => item.id === id);

  if (!card) {
    showFormMessage("That flashcard no longer exists.");
    renderFlashcardList();
    displayFlashcard();
    return;
  }

  editingId = id;
  elements.questionInput.value = card.question;
  elements.answerInput.value = card.answer;
  elements.submitBtn.textContent = "Update Flashcard";
  elements.cancelEditBtn.hidden = false;
  clearErrors();
  elements.questionInput.focus();
}

function deleteFlashcard(id) {
  const confirmed = window.confirm("Are you sure you want to delete this flashcard?");

  if (!confirmed) {
    return;
  }

  const index = flashcards.findIndex((card) => card.id === id);

  if (index === -1) {
    renderFlashcardList();
    displayFlashcard();
    return;
  }

  flashcards.splice(index, 1);
  saveFlashcards();

  if (editingId === id) {
    resetForm();
  }

  if (currentIndex >= flashcards.length) {
    currentIndex = Math.max(0, flashcards.length - 1);
  }

  hideAnswer();
  renderFlashcardList();
}

function renderFlashcardList() {
  elements.flashcardList.innerHTML = "";

  if (!flashcards.length) {
    const emptyItem = document.createElement("li");
    emptyItem.className = "list-item";
    emptyItem.textContent = "No flashcards yet. Add one above to get started.";
    elements.flashcardList.appendChild(emptyItem);
    return;
  }

  flashcards.forEach((card) => {
    const item = document.createElement("li");
    item.className = "list-item";

    const question = document.createElement("p");
    question.innerHTML = `<strong>Question:</strong> `;
    question.appendChild(document.createTextNode(card.question));

    const answer = document.createElement("p");
    answer.className = "meta";
    answer.innerHTML = `<strong>Answer:</strong> `;
    answer.appendChild(document.createTextNode(card.answer));

    const actions = document.createElement("div");
    actions.className = "list-item-actions";

    const editBtn = document.createElement("button");
    editBtn.type = "button";
    editBtn.className = "btn btn-secondary";
    editBtn.textContent = "Edit";
    editBtn.addEventListener("click", () => editFlashcard(card.id));

    const deleteBtn = document.createElement("button");
    deleteBtn.type = "button";
    deleteBtn.className = "btn btn-danger";
    deleteBtn.textContent = "Delete";
    deleteBtn.addEventListener("click", () => deleteFlashcard(card.id));

    actions.append(editBtn, deleteBtn);
    item.append(question, answer, actions);
    elements.flashcardList.appendChild(item);
  });
}

function shuffleCards() {
  if (flashcards.length < 2) {
    return;
  }

  for (let i = flashcards.length - 1; i > 0; i -= 1) {
    const j = Math.floor(Math.random() * (i + 1));
    [flashcards[i], flashcards[j]] = [flashcards[j], flashcards[i]];
  }

  saveFlashcards();
  currentIndex = 0;
  hideAnswer();
  renderFlashcardList();
}

function resetExampleCards() {
  const confirmed = window.confirm("Restore the original example flashcards? This will replace your current cards.");

  if (!confirmed) {
    return;
  }

  flashcards = DEFAULT_FLASHCARDS.map((card) => ({ ...card }));
  saveFlashcards();
  currentIndex = 0;
  resetForm();
  hideAnswer();
  renderFlashcardList();
  showFormMessage("Example flashcards restored.");
}

function isTypingTarget(target) {
  if (!target) {
    return false;
  }

  const tagName = target.tagName;
  return tagName === "INPUT" || tagName === "TEXTAREA" || target.isContentEditable;
}

function handleFormSubmit(event) {
  event.preventDefault();
  const values = validateForm();

  if (!values) {
    return;
  }

  if (editingId) {
    updateFlashcard(values.question, values.answer);
  } else {
    addFlashcard(values.question, values.answer);
  }
}

function init() {
  loadFlashcards();
  displayFlashcard();
  renderFlashcardList();

  elements.toggleAnswerBtn.addEventListener("click", toggleAnswer);
  elements.nextBtn.addEventListener("click", nextCard);
  elements.prevBtn.addEventListener("click", previousCard);
  elements.shuffleBtn.addEventListener("click", shuffleCards);
  elements.resetBtn.addEventListener("click", resetExampleCards);
  elements.form.addEventListener("submit", handleFormSubmit);
  elements.cancelEditBtn.addEventListener("click", resetForm);

  document.addEventListener("keydown", (event) => {
    if (isTypingTarget(event.target)) {
      return;
    }

    if (event.code === "ArrowRight") {
      event.preventDefault();
      nextCard();
    } else if (event.code === "ArrowLeft") {
      event.preventDefault();
      previousCard();
    } else if (event.code === "Space") {
      event.preventDefault();
      toggleAnswer();
    }
  });
}

init();
