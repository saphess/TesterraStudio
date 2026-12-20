package ru.tsput.generator;

import ru.tsput.model.PageObjectModel;
import ru.tsput.model.TestProjectModel;

import java.io.IOException;

public interface PageObjectGenerator {

    // Генерация Java-класса страницы
    void generate(
            TestProjectModel project,
            PageObjectModel page
    ) throws IOException;
}