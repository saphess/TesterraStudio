package ru.tsput.controller;

import ru.tsput.generator.JavaPageObjectGenerator;
import ru.tsput.service.BrowserService;
import ru.tsput.service.ElementPickerService;

import ru.tsput.service.PageObjectService;
import ru.tsput.model.LocatorType;
import ru.tsput.model.PageObjectModel;
import ru.tsput.model.TestProjectModel;

import java.util.function.Function;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleController {

    private final Scanner scanner;
    private final BrowserService browserService;
    private final ElementPickerService elementPickerService;

    private final Function<TestProjectModel, PageObjectService> serviceFactory;
    private PageObjectService pageObjectService;
    private PageObjectModel currentPage;

    // Путь к существующему тестовому проекту
    private Path projectPath;

    // Основные этапы работы приложения
    private enum Step {
        PROJECT,
        OPEN_PAGE,
        PAGE_MENU,
        EXIT
    }

    public ConsoleController(
            BrowserService browserService,
            ElementPickerService elementPickerService
    ) {
        this(
                browserService,
                elementPickerService,
                project -> new PageObjectService(
                        project,
                        new JavaPageObjectGenerator()
                )
        );
    }

    public ConsoleController(BrowserService browserService,
                             ElementPickerService elementPickerService,
                             Function<TestProjectModel, PageObjectService> serviceFactory) {
        this.serviceFactory = serviceFactory;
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

                if (!path.equals(projectPath)) {
                    if (pageObjectService != null && !pageObjectService.getPages().isEmpty()
                            && !"yes".equalsIgnoreCase(read(
                            "Switch project and discard in-memory pages? (yes/no): "))) {
                        return Step.PROJECT;
                    }
                    pageObjectService = serviceFactory.apply(new TestProjectModel(path));
                    projectPath = path;
                    currentPage = null;
                }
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

                currentPage = null;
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
        System.out.println("2. Create or select PageObject");
        System.out.println("3. Select element");
        System.out.println("4. Back");
        System.out.println("5. List project pages and elements");
        System.out.println("6. Generate current PageObject");
        if (currentPage != null) {
            System.out.println("Selected: " + currentPage.getName());
        }

        switch (read("Select action: ")) {
            case "1" -> showPageInformation();
            case "2" -> enterPageObjectName();
            case "3" -> { if (hasCurrentPage()) selectElement(); }
            case "5" -> listPages();
            case "6" -> generateCurrentPage();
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

    // Повторный ввод имени на том же URL открывает сохранённую модель.
    private void enterPageObjectName() {
        String pageName = readNonEmpty(
                "Enter PageObject name (back - Back): ");

        if (isBack(pageName)) {
            return;
        }

        String url = browserService.getCurrentUrl();
        for (PageObjectModel page : pageObjectService.getPages()) {
            if (page.getName().equals(pageName) && page.getUrl().equals(url)) {
                currentPage = page;
                System.out.println("Selected: " + pageName);
                return;
            }
        }
        currentPage = pageObjectService.createPage(pageName, url);
        System.out.println("Created in memory: " + pageName);
    }

    private boolean hasCurrentPage() {
        if (currentPage != null && currentPage.getUrl().equals(browserService.getCurrentUrl())) {
            return true;
        }
        currentPage = null;
        System.out.println("Create or select a PageObject for this URL first (option 2).");
        return false;
    }

    private void listPages() {
        if (pageObjectService.getPages().isEmpty()) {
            System.out.println("No pages yet.");
        }
        for (PageObjectModel page : pageObjectService.getPages()) {
            System.out.println(page.getName() + " - " + page.getUrl());
            for (var element : page.getElements()) {
                var locator = element.getLocator();
                System.out.println("  " + element.getName() + " - "
                        + locator.getType() + " = " + locator.getValue());
            }
        }
    }

    private void generateCurrentPage() {
        if (!hasCurrentPage()) return;
        try {
            pageObjectService.generatePage(currentPage);
            System.out.println("Generated: " + currentPage.getName());
        } catch (IOException e) {
            System.out.println("Generation failed: " + e.getMessage());
        }
    }

    private void selectElement() {
        while (hasCurrentPage()) {
            System.out.println("\nClick an element in the browser.");
            System.out.println("Press Escape in the browser to go back.");

            // ElementPickerService запускает скрипт и ожидает результат клика.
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

            if (enterElementDetails(element)) return;
        }
    }

    // Возврат из меню локаторов повторно запускает выбор в браузере.
    private boolean enterElementDetails(Map<String, Object> element) {
        String id = attribute(element, "id");
        String testId = attribute(element, "testId");

        while (true) {
            if (!id.isBlank()) System.out.println("1. ID: " + id);
            if (!testId.isBlank()) System.out.println("2. Test ID: " + testId);
            System.out.println("3. CSS selector");
            System.out.println("4. XPath");
            String choice = read("Select locator (back - Back): ");
            if (isBack(choice)) return false;

            LocatorType type = switch (choice) {
                case "1" -> id.isBlank() ? null : LocatorType.ID;
                case "2" -> testId.isBlank() ? null : LocatorType.TEST_ID;
                case "3" -> LocatorType.CSS_SELECTOR;
                case "4" -> LocatorType.XPATH;
                default -> null;
            };
            if (type == null) {
                System.out.println("Invalid locator choice.");
                continue;
            }

            boolean manual = type == LocatorType.CSS_SELECTOR || type == LocatorType.XPATH;
            while (true) {
                String value = manual ? readNonEmpty("Enter " + type + " (back - Back): ")
                        : (type == LocatorType.ID ? id : testId);
                if (manual && isBack(value)) break;

                while (true) {
                    String name = readNonEmpty("Enter Java field name (back - Back): ");
                    if (isBack(name)) break;
                    if (!hasCurrentPage()) return true;
                    try {
                        pageObjectService.addElement(currentPage, name, type, value);
                        System.out.println("Added " + name + " to " + currentPage.getName());
                        return true;
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }
                if (!manual) break;
            }
        }
    }

    private String attribute(Map<String, Object> element, String key) {
        Object value = element.get(key);
        return value == null ? "" : value.toString();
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
