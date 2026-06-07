package ru.university.textbot.service;

import ru.university.textbot.model.TermCard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Вариант 8: Хранит все термины в HashMap<термин, определение>.
 * Реализует загрузку встроенного словаря по теме ООП/программирование.
 */
public class TermRepository {

    // HashMap<термин, определение> — основная структура данных по заданию
    private final HashMap<String, String> terms = new HashMap<>();

    public TermRepository() {
        loadDefaultTerms();
    }

    private void loadDefaultTerms() {
        terms.put("Инкапсуляция",   "Сокрытие данных");
        terms.put("Наследование",   "Передача свойств от родителя к потомку");
        terms.put("Полиморфизм",    "Один интерфейс — множество форм");
        terms.put("Абстракция",     "Выделение главных свойств объекта");
        terms.put("Класс",          "Шаблон для создания объектов");
        terms.put("Объект",         "Экземпляр класса");
        terms.put("Интерфейс",      "Контракт для реализации классом");
        terms.put("Метод",          "Функция внутри класса");
        terms.put("Конструктор",    "Метод для создания объекта");
        terms.put("Итератор",       "Паттерн для обхода коллекции");
    }

    // Возвращает список всех карточек
    public List<TermCard> getAllCards() {
        List<TermCard> cards = new ArrayList<>();
        for (Map.Entry<String, String> entry : terms.entrySet()) {
            cards.add(new TermCard(entry.getKey(), entry.getValue()));
        }
        return cards;
    }

    public int size() {
        return terms.size();
    }
}
