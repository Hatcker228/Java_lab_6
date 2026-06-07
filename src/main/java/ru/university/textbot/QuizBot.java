package ru.university.textbot;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.model.TermCard;
import ru.university.textbot.service.QuizGame;
import ru.university.textbot.service.SessionManager;
import ru.university.textbot.service.UserSession;

public class QuizBot extends TelegramLongPollingBot {

    private final SessionManager sessionManager = new SessionManager();

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        String message  = update.getMessage().getText();
        long   chatId   = update.getMessage().getChatId();
        long   userId   = update.getMessage().getFrom().getId();
        String userName = update.getMessage().getFrom().getFirstName();

        String response = handleMessage(message, userId, userName);
        sendMessage(chatId, response);
    }

    private String handleMessage(String message, long userId, String userName) {
        switch (message) {
            case "/start":
                return "👋 Привет, " + userName + "!\n\n" +
                       "Я бот «Собери пару» — угадай определение термина!\n\n" +
                       "Команды:\n" +
                       "/quiz — начать игру\n" +
                       "/stats — моя статистика\n" +
                       "/stop — остановить игру\n" +
                       "/help — помощь";

            case "/help":
                return "📖 Помощь\n\n" +
                       "Бот показывает термин по ООП/программированию.\n" +
                       "Твоя задача — ввести точное определение.\n\n" +
                       "Пример:\n" +
                       "Бот: «Инкапсуляция»\n" +
                       "Ты:  «Сокрытие данных» ✅\n\n" +
                       "/quiz — начать игру";

            case "/quiz":
                return startQuiz(userId, userName);

            case "/stop":
                sessionManager.endQuiz(userId);
                return "🛑 Игра остановлена. Напиши /quiz чтобы начать снова.";

            case "/stats":
                return sessionManager.getStats(userId);

            default:
                UserSession session = sessionManager.getSession(userId, userName);
                if (session.isInQuiz()) {
                    return handleAnswer(userId, message, session);
                }
                return "❓ Неизвестная команда. Напиши /help";
        }
    }

    private String startQuiz(long userId, String userName) {
        QuizGame game = sessionManager.startNewQuiz(userId, userName);
        TermCard first = game.getNextCard();

        if (first == null) {
            return "❌ Нет доступных терминов.";
        }

        return "🎮 Игра началась! Всего терминов: " + game.getTotal() + "\n\n" +
               "🔤 Термин:\n*" + first.getTerm() + "*\n\n" +
               "Введи определение:";
    }

    private String handleAnswer(long userId, String answer, UserSession session) {
        QuizGame game = session.getCurrentGame();

        if (game == null || !game.isActive()) {
            sessionManager.endQuiz(userId);
            return "🏁 Игра завершена! Напиши /quiz для новой игры.";
        }

        boolean correct = game.checkAnswer(answer);
        sessionManager.recordAnswer(userId, correct);

        String result;
        if (correct) {
            result = "✅ Правильно!\n\n";
        } else {
            result = "❌ Неправильно!\nПравильный ответ: *" + game.getCurrentCard().getDefinition() + "*\n\n";
        }

        TermCard next = game.getNextCard();

        if (next == null) {
            sessionManager.endQuiz(userId);
            return result +
                   "🏁 Игра завершена!\n\n" +
                   "✅ Правильных: " + session.getCorrectAnswers() + "/" + session.getTotalAnswers() + "\n" +
                   "🎯 Точность: " + String.format("%.1f", session.getSuccessRate()) + "%\n\n" +
                   "Напиши /quiz чтобы сыграть снова!";
        }

        return result +
               "Осталось: " + game.getRemaining() + "\n\n" +
               "🔤 Термин:\n*" + next.getTerm() + "*\n\n" +
               "Введи определение:";
    }

    private void sendMessage(long chatId, String text) {
        SendMessage msg = new SendMessage();
        msg.setChatId(String.valueOf(chatId));
        msg.setText(text);
        msg.setParseMode("Markdown");
        try {
            execute(msg);
        } catch (TelegramApiException e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }

    @Override public String getBotUsername() { return BotConfig.BOT_USERNAME; }
    @Override public String getBotToken()    { return BotConfig.BOT_TOKEN; }
}
