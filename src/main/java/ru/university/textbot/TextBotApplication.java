package ru.university.textbot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import ru.university.textbot.config.BotConfig;

public class TextBotApplication {

    public static void main(String[] args) {
        System.out.println("🚀 Запуск бота «Собери пару» — Вариант 8");
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new QuizBot());
            System.out.println("✅ Бот запущен! @" + BotConfig.BOT_USERNAME);
        } catch (TelegramApiException e) {
            System.err.println("❌ Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
