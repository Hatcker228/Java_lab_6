package ru.university.textbot.service;

import ru.university.textbot.model.TermCard;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Вариант 8: Игровая сессия "Собери пару".
 * Set<TermCard> используется для отслеживания уже показанных карточек.
 */
public class QuizGame {

    private final List<TermCard> allCards;
    // Set для использованных карточек — по заданию варианта 8
    private final Set<TermCard> usedCards = new HashSet<>();
    private TermCard currentCard;
    private boolean active;

    public QuizGame(List<TermCard> allCards) {
        this.allCards = allCards;
        this.active = true;
    }

    public TermCard getNextCard() {
        // Если все карточки использованы — игра окончена
        if (usedCards.size() >= allCards.size()) {
            active = false;
            return null;
        }

        // Выбираем случайную неиспользованную карточку
        Random random = new Random();
        TermCard card;
        do {
            card = allCards.get(random.nextInt(allCards.size()));
        } while (usedCards.contains(card));

        currentCard = card;
        usedCards.add(card); // добавляем в Set использованных
        return currentCard;
    }

    public boolean checkAnswer(String userAnswer) {
        if (currentCard == null) return false;
        return currentCard.isCorrect(userAnswer);
    }

    public TermCard getCurrentCard() { return currentCard; }
    public boolean isActive() { return active; }
    public int getRemaining() { return allCards.size() - usedCards.size(); }
    public int getTotal() { return allCards.size(); }
}
