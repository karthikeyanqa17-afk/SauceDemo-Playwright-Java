package com.saucedemo.base;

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

        String browserName = ConfigReader.get("browser") != null ? ConfigReader.get("browser") : "chromium";
        boolean isHeadless = Boolean.parseBoolean(ConfigReader.get("headless") != null ? ConfigReader.get("headless") : "false");
        double slowMo = Double.parseDouble(ConfigReader.get("slowMo") != null ? ConfigReader.get("slowMo") : "0");

        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(isHeadless)
                .setSlowMo(slowMo);

        if ("firefox".equalsIgnoreCase(browserName)) {
            browser = playwright.firefox().launch(launchOptions);
        } else if ("webkit".equalsIgnoreCase(browserName)) {
            browser = playwright.webkit().launch(launchOptions);
        } else {
            browser = playwright.chromium().launch(launchOptions);
        }

        context = browser.newContext(new Browser.NewContextOptions()
                .setBaseURL(ConfigReader.get("baseUrl"))
                .setViewportSize(1920, 1080)
                .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"));

        page = context.newPage();
        page.setDefaultTimeout(45000);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}