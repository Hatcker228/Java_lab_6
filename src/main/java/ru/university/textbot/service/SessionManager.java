package ru.university.textbot.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class SessionManager {

    private final Map<Long, UserSession> sessions = new ConcurrentHashMap<>();
    private final TermRepository repository;

    public SessionManager() {
        this.repository = new TermRepository();
        System.out.println("📚 Загружено терминов: " + repository.size());
    }

    public UserSession getSession(long userId, String userName) {
        return sessions.computeIfAbsent(userId, id -> new UserSession(id, userName));
    }

    public QuizGame startNewQuiz(long userId, String userName) {
        UserSession session = getSession(userId, userName);
        QuizGame game = new QuizGame(repository.getAllCards());
        session.startNewGame(game);
        return game;
    }

    public void endQuiz(long userId) {
        UserSession session = sessions.get(userId);
        if (session != null) session.endGame();
    }

    public void recordAnswer(long userId, boolean correct) {
        UserSession session = sessions.get(userId);
        if (session == null) return;
        if (correct) session.addCorrectAnswer();
        else         session.addWrongAnswer();
    }

    public String getStats(long userId) {
        UserSession session = sessions.get(userId);
        if (session == null || session.getTotalAnswers() == 0) {
            return "📊 Вы ещё не играли! Начните с команды /quiz";
        }
        return String.format(
                "📊 Статистика игрока %s\n\n" +
                "✅ Правильных: %d\n" +
                "❌ Неправильных: %d\n" +
                "📈 Всего: %d\n" +
                "🎯 Точность: %.1f%%",
                session.getUserName(),
                session.getCorrectAnswers(),
                session.getTotalAnswers() - session.getCorrectAnswers(),
                session.getTotalAnswers(),
                session.getSuccessRate()
        );
    }
}
