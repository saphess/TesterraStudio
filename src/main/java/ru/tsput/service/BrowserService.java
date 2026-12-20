package ru.tsput.service;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import org.openqa.selenium.WebDriver;

public class BrowserService {

    private final String browserName;
    private final String browserSize;
    private final long timeout;
    private final boolean headless;

    public BrowserService() {
        this.browserName = "chrome";
        this.browserSize = "1280x900";
        this.timeout = 10000;
        this.headless = false;

        configureBrowser();
    }

    private void configureBrowser() {
        Configuration.browser = browserName;
        Configuration.browserSize = browserSize;
        Configuration.timeout = timeout;
        Configuration.headless = headless;
    }

    public void openPage(String url) {
        Selenide.open(url);
    }

    public String getPageTitle() {
        return Selenide.title();
    }

    public boolean isBrowserOpen() {
        return WebDriverRunner.hasWebDriverStarted();
    }

    public String getCurrentUrl() {
        return WebDriverRunner.url();
    }

    public String getPageSource() {
        return WebDriverRunner
                .getWebDriver()
                .getPageSource();
    }

    // интеграция скрипта в страницу
    public <T> T executeJavaScript(
            String script, Object... args) {

        return Selenide.executeJavaScript(
                script, args);
    }

    public void closeBrowser() {
        Selenide.closeWebDriver();
    }

    public WebDriver getWebDriver() {
        return WebDriverRunner.getWebDriver();
    }
}