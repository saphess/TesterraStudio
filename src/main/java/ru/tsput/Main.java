package ru.tsput;

import ru.tsput.controller.ConsoleController;
import ru.tsput.service.BrowserService;
import ru.tsput.service.ElementPickerService;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Сервис управления браузером
        BrowserService browserService = new BrowserService();

        // Сервис выбора элементов страницы
        ElementPickerService elementPickerService =
                new ElementPickerService(browserService);

        // Контроллер консольного интерфейса
        ConsoleController consoleController =
                new ConsoleController(
                        browserService,
                        elementPickerService
                );

        // Запуск приложения
        consoleController.start();
    }
}