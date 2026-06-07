package ru.university.textbot.model;

/**
 * Вариант 8: Карточка "термин → определение".
 * Хранит пару и проверяет ответ пользователя.
 */
public class TermCard {
    private final String term;
    private final String definition;

    public TermCard(String term, String definition) {
        this.term = term;
        this.definition = definition;
    }

    public boolean isCorrect(String userAnswer) {
        return definition.equalsIgnoreCase(userAnswer.trim());
    }

    public String getTerm() { return term; }
    public String getDefinition() { return definition; }
}
