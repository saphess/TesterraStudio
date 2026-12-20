package ru.tsput.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PageElementModel {

    // Название элемента в Page Object
    private final String name;

    // Локатор элемента
    private final LocatorModel locator;
}