package ru.tsput.service;

import ru.tsput.generator.PageObjectGenerator;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import ru.tsput.model.*;

import javax.lang.model.SourceVersion;
import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class PageObjectService {

    // Текущий тестовый проект
    @NonNull
    private final TestProjectModel project;

    // Генератор Java-классов Page Object
    @NonNull
    private final PageObjectGenerator generator;

    // Создание новой страницы
    public PageObjectModel createPage(String name, String url) {

        validateName(name);

        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException(
                    "Page URL cannot be empty."
            );
        }

        // Проверка уникальности имени страницы
        for (PageObjectModel page : project.getPages()) {
            if (page.getName().equals(name)) {
                throw new IllegalArgumentException(
                        "Page with this name already exists."
                );
            }
        }

        PageObjectModel page = new PageObjectModel(name, url);

        project.addPage(page);

        return page;
    }

    // Удаление страницы из проекта
    public void removePage(PageObjectModel page) {
        validatePage(page);

        project.removePage(page);
    }

    // Добавление элемента на страницу
    public PageElementModel addElement(
            PageObjectModel page,
            String name,
            LocatorType type,
            String value
    ) {

        validatePage(page);
        validateName(name);

        if (type == null) {
            throw new IllegalArgumentException(
                    "Locator type is required."
            );
        }

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Locator value cannot be empty."
            );
        }

        // Проверка уникальности имени элемента
        for (PageElementModel element : page.getElements()) {
            if (element.getName().equals(name)) {
                throw new IllegalArgumentException(
                        "Element with this name already exists."
                );
            }
        }

        // Создание локатора
        LocatorModel locator = new LocatorModel(type, value);

        // Создание элемента
        PageElementModel element = new PageElementModel(
                name,
                locator
        );

        page.addElement(element);

        return element;
    }

    // Удаление элемента со страницы
    public void removeElement(
            PageObjectModel page,
            PageElementModel element
    ) {
        validatePage(page);

        if (element == null || !page.getElements().contains(element)) {
            throw new IllegalArgumentException(
                    "Element does not belong to this page."
            );
        }

        page.removeElement(element);
    }

    // Получение всех страниц проекта
    public List<PageObjectModel> getPages() {
        return project.getPages();
    }

    // Генерация одной страницы
    public void generatePage(PageObjectModel page)
            throws IOException {

        validatePage(page);

        generator.generate(project, page);
    }

    // Генерация всех страниц проекта
    public void generateAllPages() throws IOException {

        for (PageObjectModel page : project.getPages()) {
            generatePage(page);
        }
    }

    // Проверка принадлежности страницы проекту
    private void validatePage(PageObjectModel page) {

        if (page == null || !project.getPages().contains(page)) {
            throw new IllegalArgumentException(
                    "Page does not belong to this project."
            );
        }
    }

    // Базовая проверка имени Java-идентификатора
    private void validateName(String name) {

        if (name == null
                || !SourceVersion.isIdentifier(name)
                || SourceVersion.isKeyword(name)) {

            throw new IllegalArgumentException(
                    "Invalid Java identifier."
            );
        }
    }
}