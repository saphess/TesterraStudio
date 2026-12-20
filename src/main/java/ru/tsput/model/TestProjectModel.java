package ru.tsput.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class TestProjectModel {

    // Путь до тестового проекта
    private final Path path;

    // Список созданных Page Object
    private final List<PageObjectModel> pages = new ArrayList<>();

    // Получение списка страниц
    public List<PageObjectModel> getPages() {
        return List.copyOf(pages);
    }

    // Добавление страницы
    public void addPage(PageObjectModel page) {
        pages.add(page);
    }

    // Удаление страницы
    public void removePage(PageObjectModel page) {
        pages.remove(page);
    }
}