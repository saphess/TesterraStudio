package ru.tsput.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class LocatorModel {

    // Стратегия поиска элемента
    private final LocatorType type;

    // Значение локатора
    private final String value;
}