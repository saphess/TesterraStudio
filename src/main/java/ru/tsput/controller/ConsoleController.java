package ru.tsput.controller;

import ru.tsput.service.BrowserService;
import ru.tsput.service.ElementPickerService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleController {

    private final Scanner scanner;
    private final BrowserService browserService;
    private final ElementPickerService elementPickerService;

    // Путь к существующему тестовому проекту
    private Path projectPath;

    // Основные этапы работы приложения
    private enum Step {
        PROJECT,
        OPEN_PAGE,
        PAGE_MENU,
        EXIT
    }

    public ConsoleController(BrowserService browserService, ElementPickerService elementPickerService) {
        this.browserService = browserService;
        this.scanner = new Scanner(System.in);
        this.elementPickerService = elementPickerService;
    }

    public void start() {
        Step step = Step.PROJECT;

        System.out.println("=== TesterraStudio ===");

        try {
            while (step != Step.EXIT) {
                try {
                    step = switch (step) {
                        case PROJECT -> selectProject();
                        case OPEN_PAGE -> openPage();
                        case PAGE_MENU -> pageMenu();
                        case EXIT -> Step.EXIT;
                    };
                } catch (NoSuchElementException e) {
                    step = Step.EXIT;
                } catch (RuntimeException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } finally {
            try {
                browserService.closeBrowser();
            } finally {
                scanner.close();
            }
            System.out.println("TesterraStudio closed.");
        }
    }

    // Шаг 1. Выбор папки тестового проекта
    private Step selectProject() {
        System.out.println("\n=== Step 1: Test project ===");
        System.out.println("1. Select project path");
        System.out.println("0. Exit");

        switch (read("Select action: ")) {
            case "0":
                return Step.EXIT;
            case "1":
                String input = read("Enter project path (0 - Exit): ");

                if (input.equals("0")) {
                    return Step.EXIT;
                }

                if (input.isEmpty()) {
                    System.out.println("Project path cannot be empty.");
                    return Step.PROJECT;
                }

                Path path = Path.of(input).toAbsolutePath().normalize();

                if (!Files.isDirectory(path)) {
                    System.out.println("Directory does not exist.");
                    return Step.PROJECT;
                }

                projectPath = path;
                System.out.println("Project path: " + projectPath);
                return Step.OPEN_PAGE;
            default:
                System.out.println("Invalid command.");
                return Step.PROJECT;
        }
    }

    // Шаг 2. Открытие страницы
    private Step openPage() {
        System.out.println("\n=== Step 2: Open page ===");
        System.out.println("1. Open page");
        System.out.println("2. Back");
        System.out.println("0. Exit");

        switch (read("Select action: ")) {
            case "0":
                return Step.EXIT;
            case "2":
                return Step.PROJECT;
            case "1":
                String url = read("Enter URL (back - Back, 0 - Exit): ");

                if (url.equals("0")) {
                    return Step.EXIT;
                }

                if (isBack(url)) {
                    return Step.OPEN_PAGE;
                }

                if (url.isEmpty()) {
                    System.out.println("URL cannot be empty.");
                    return Step.OPEN_PAGE;
                }

                browserService.openPage(url);
                System.out.println("Page opened successfully.");
                return Step.PAGE_MENU;
            default:
                System.out.println("Invalid command.");
                return Step.OPEN_PAGE;
        }
    }

    // Шаг 3. Действия с открытой страницей
    private Step pageMenu() {
        System.out.println("\n=== Step 3: Page menu ===");
        System.out.println("1. Page information");
        System.out.println("2. Save page as PageObject");
        System.out.println("3. Select element");
        System.out.println("4. Back");

        switch (read("Select action: ")) {
            case "1" -> showPageInformation();
            case "2" -> enterPageObjectName();
            case "3" -> selectElement();
            case "4" -> { return Step.OPEN_PAGE; }
            default -> System.out.println("Invalid command.");
        }

        return Step.PAGE_MENU;
    }

    // Вывод информации о текущей странице
    private void showPageInformation() {
        System.out.println("\nPage URL: " + browserService.getCurrentUrl());
        System.out.println("Page title: " + browserService.getPageTitle());
        read("Press Enter to go back: ");
    }

    // Ввод имени PageObject. Пока ничего не сохраняем.
    private void enterPageObjectName() {
        String pageName = readNonEmpty(
                "Enter PageObject name (back - Back): ");

        if (isBack(pageName)) {
            return;
        }

        System.out.println("PageObject name: " + pageName);
        System.out.println("PageObject has not been saved yet.");
    }

    // Выбираем элемент, затем последовательно запрашиваем его ID и имя
    private void selectElement() {
        while (true) {
            System.out.println("\nClick an element in the browser.");
            System.out.println("Press Escape in the browser to go back.");

            // BrowserService запускает скрипт и ожидает результат клика.
            // null означает отмену выбора.
            Map<String, Object> element = elementPickerService.pickElement();

            if (element == null) {
                System.out.println("Element selection cancelled.");
                return;
            }

            System.out.println("\nElement selected:");
            System.out.println("HTML: " + element.get("outerHTML"));
            System.out.println("HTML id: " + element.get("id"));
            System.out.println("Data test id: " + element.get("testId"));

            // Если пользователь нажмёт Back при вводе ID,
            // возвращаемся к выбору элемента на странице.
            if (enterElementDetails()) {
                return;
            }
        }
    }

    // true — данные введены, false — возврат к выбору элемента
    private boolean enterElementDetails() {
        while (true) {
            String elementId = readNonEmpty(
                    "Enter element ID in the system (back - Back): ");

            if (isBack(elementId)) {
                return false;
            }

            String elementName = readNonEmpty(
                    "Enter element name in the system (back - Back): ");

            // Возврат к предыдущему полю, то есть к вводу ID
            if (isBack(elementName)) {
                continue;
            }

            // Данные пока только выводятся, никуда не передаются
            System.out.println("Element ID: " + elementId);
            System.out.println("Element name: " + elementName);
            System.out.println("Element has not been saved yet.");
            return true;
        }
    }

    // Единый метод чтения данных из консоли
    private String read(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // Не допускаем пустые значения при вводе имён и ID
    private String readNonEmpty(String prompt) {
        while (true) {
            String value = read(prompt);

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("Value cannot be empty.");
        }
    }

    private boolean isBack(String value) {
        return value.equalsIgnoreCase("back");
    }
}
