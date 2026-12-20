package ru.tsput.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class PageObjectModel {

    // Название будущего Java-класса
    private final String name;

    // URL страницы
    private final String url;

    // Список элементов страницы
    private final List<PageElementModel> elements = new ArrayList<>();

    // Получение списка элементов
    public List<PageElementModel> getElements() {
        return List.copyOf(elements);
    }

    // Добавление элемента
    public void addElement(PageElementModel element) {
        elements.add(element);
    }

    // Удаление элемента
    public void removeElement(PageElementModel element) {
        elements.remove(element);
    }
}