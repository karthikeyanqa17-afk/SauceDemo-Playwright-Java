package com.saucedemo.base;

import java.nio.file.Paths;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.saucedemo.utils.ConfigReader;

public class BaseTest {
    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    @BeforeMethod
    public void setUp() {
        playwright = Playwright.create();

        boolean isHeadless = Boolean.parseBoolean(ConfigReader.get("headless"));
        double slowMo = Double.parseDouble(ConfigReader.get("slowMo"));
        String browserName = ConfigReader.get("browser").toLowerCase();

        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(isHeadless)
                .setSlowMo(slowMo);

        switch (browserName) {
            case "firefox" -> browser = playwright.firefox().launch(launchOptions);
            case "webkit" -> browser = playwright.webkit().launch(launchOptions);
            default -> browser = playwright.chromium().launch(launchOptions);
        }

        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
                .setBaseURL(ConfigReader.get("baseUrl"));

        if (Boolean.parseBoolean(ConfigReader.get("useAuth"))) {
            contextOptions.setStorageStatePath(Paths.get(ConfigReader.get("authFile")));
        }

        context = browser.newContext(contextOptions);
        page = context.newPage();
    }

    @AfterMethod
    public void tearDown() {
        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}