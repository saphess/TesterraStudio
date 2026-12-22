package ru.tsput.generator;

import ru.tsput.model.LocatorModel;
import ru.tsput.model.PageElementModel;
import ru.tsput.model.PageObjectModel;
import ru.tsput.model.TestProjectModel;

import javax.lang.model.SourceVersion;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;

public class JavaPageObjectGenerator implements PageObjectGenerator {

    private static final String PACKAGE_NAME = "pages";

    // Генерация класса и сохранение в тестовом проекте
    @Override
    public void generate(TestProjectModel project, PageObjectModel page)
            throws IOException {

        String code = generateCode(page);

        // Создаём пакет pages внутри тестовых исходников
        Path directory = project.getPath()
                .resolve("src/test/java")
                .resolve(PACKAGE_NAME);

        Files.createDirectories(directory);

        Path file = directory.resolve(page.getName() + ".java");

        // Не перезаписываем существующий класс без подтверждения
        Files.writeString(file, code, StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE);
    }

    // Формирование исходного кода Java-класса
    public String generateCode(PageObjectModel page) {

        validateNames(page);

        StringBuilder code = new StringBuilder();

        code.append("package ").append(PACKAGE_NAME).append(";\n\n");
        code.append("import org.openqa.selenium.By;\n");
        code.append("import org.openqa.selenium.WebDriver;\n");
        code.append("import org.openqa.selenium.WebElement;\n\n");

        code.append("public class ").append(page.getName()).append(" {\n\n");
        code.append("    private final WebDriver driver;\n\n");

        // Поля локаторов
        for (PageElementModel element : page.getElements()) {
            code.append("    private final By ")
                    .append(element.getName())
                    .append(" = ")
                    .append(generateLocator(element.getLocator()))
                    .append(";\n");
        }

        // Конструктор
        code.append("\n    public ").append(page.getName())
                .append("(WebDriver driver) {\n")
                .append("        this.driver = driver;\n")
                .append("    }\n\n");

        // Метод открытия страницы
        code.append("    public void open() {\n")
                .append("        driver.get(").append(quote(page.getUrl()))
                .append(");\n")
                .append("    }\n\n");

        // Методы получения элементов
        for (PageElementModel element : page.getElements()) {
            String name = element.getName();

            code.append("    public WebElement ").append(getterName(name))
                    .append("() {\n")
                    .append("        return driver.findElement(")
                    .append(name).append(");\n")
                    .append("    }\n\n");
        }

        return code.append("}\n").toString();
    }

    // Преобразование модели локатора в выражение Selenium
    private String generateLocator(LocatorModel locator) {

        String value = locator.getValue();

        return switch (locator.getType()) {
            case ID -> "By.id(" + quote(value) + ")";
            case TEST_ID -> "By.cssSelector("
                    + quote("[data-testid=\"" + escapeCss(value) + "\"]") + ")";
            case CSS_SELECTOR -> "By.cssSelector(" + quote(value) + ")";
            case XPATH -> "By.xpath(" + quote(value) + ")";
        };
    }

    // Формирование имени метода получения элемента
    private String getterName(String name) {
        return "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    // Проверяем имена, чтобы результат был корректным Java-классом
    private void validateNames(PageObjectModel page) {
        String className = page.getName();

        if (!isJavaIdentifier(className)
                || Set.of("By", "WebDriver", "WebElement",
                          "var", "yield", "record", "sealed", "permits")
                      .contains(className)) {
            throw new IllegalArgumentException("Invalid class name: " + className);
        }

        Set<String> fields = new HashSet<>(Set.of("driver", "By"));
        Set<String> getters = new HashSet<>(Set.of("getClass"));

        for (PageElementModel element : page.getElements()) {
            String name = element.getName();

            if (!isJavaIdentifier(name)
                    || !fields.add(name)
                    || !getters.add(getterName(name))) {
                throw new IllegalArgumentException("Invalid or duplicate element name: " + name);
            }
        }
    }

    private boolean isJavaIdentifier(String name) {
        return name != null && SourceVersion.isIdentifier(name)
                && !SourceVersion.isKeyword(name);
    }

    // Экранирование строки для записи в исходный Java-код
    private String quote(String value) {
        return "\"" + value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                .replace("\b", "\\b")
                .replace("\f", "\\f") + "\"";
    }

    // Экранирование значения атрибута data-testid в CSS-селекторе
    private String escapeCss(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\a ")
                .replace("\r", "\\d ")
                .replace("\f", "\\c ");
    }
}
