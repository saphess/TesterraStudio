package ru.tsput.service;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

public class ElementPickerService {

    // Путь к JavaScript-файлу в resources
    private static final String SCRIPT_PATH =
            "/scripts/element-picker.js";

    // Максимальное время ожидания выбора элемента
    private static final Duration TIMEOUT =
            Duration.ofMinutes(5);

    private final BrowserService browserService;

    // Содержимое JavaScript-скрипта
    private final String pickerScript;

    public ElementPickerService(BrowserService browserService) {
        this.browserService = browserService;
        this.pickerScript = loadScript();
    }

    // Запуск режима выбора элемента
    @SuppressWarnings("unchecked")
    public Map<String, Object> pickElement() {

        // Получаем актуальный экземпляр WebDriver
        WebDriver driver = browserService.getWebDriver();

        if (driver == null) {
            throw new IllegalStateException("Browser is not open.");
        }

        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            // Запускаем JavaScript-скрипт на текущей странице
            js.executeScript(pickerScript);

            // Создаем объект для ожидания выбора элемента
            WebDriverWait wait = new WebDriverWait(driver, TIMEOUT);

            // Проверяем состояние скрипта каждые 250 мс
            wait.pollingEvery(Duration.ofMillis(250));

            // Ожидаем завершения режима выбора элемента
            Map<String, Object> result = wait.until(d ->
                    (Map<String, Object>) js.executeScript("""
                            const picker = window.testerraPicker;

                            if (!picker) {
                                return { missing: true };
                            }

                            if (picker.active) {
                                return null;
                            }

                            return {
                                cancelled: picker.cancelled,
                                selectedElement: picker.selectedElement
                            };
                            """)
            );

            // Проверяем, не было ли потеряно состояние скрипта
            if (Boolean.TRUE.equals(result.get("missing"))) {
                throw new IllegalStateException(
                        "Element picker state was lost. Select the element again."
                );
            }

            // Проверяем, отменил ли пользователь выбор
            if (Boolean.TRUE.equals(result.get("cancelled"))) {
                return null;
            }

            // Получаем данные выбранного элемента
            Object element = result.get("selectedElement");

            if (!(element instanceof Map<?, ?>)) {
                throw new IllegalStateException(
                        "No element was selected."
                );
            }

            return (Map<String, Object>) element;

        } finally {
            // Завершаем режим выбора даже при возникновении ошибки
            stopPicker(js);
        }
    }

    // Загрузка JavaScript-файла из resources
    private String loadScript() {

        try (InputStream input =
                     ElementPickerService.class
                             .getResourceAsStream(SCRIPT_PATH)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Element picker script not found: " + SCRIPT_PATH
                );
            }

            return new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
            );

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load element picker script.", e
            );
        }
    }

    // Принудительное завершение режима выбора элемента
    private void stopPicker(JavascriptExecutor js) {

        try {
            js.executeScript("""
                    if (window.testerraPicker?.active) {
                        window.testerraPicker.stop();
                    }
                    """);

        } catch (WebDriverException ignored) {
            // Браузер мог быть закрыт пользователем.
            // Не перекрываем исходную ошибку.
        }
    }
}
