package com.qa.suite.driver;

import com.qa.suite.config.ConfigReader;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.Map;

/**
 * ThreadLocal driver (parallel-safe). Runs locally by default;
 * set -Dgrid.url=http://localhost:4444 to run on Selenium Grid.
 */
public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {}

    public static WebDriver init() {
        String browser = ConfigReader.get("browser").toLowerCase();
        boolean headless = ConfigReader.getBool("headless");
        String gridUrl = ConfigReader.get("grid.url");
        boolean useGrid = gridUrl != null && !gridUrl.isBlank();

        WebDriver driver;
        switch (browser) {
            case "chrome" -> {
                ChromeOptions o = chromeOptions(headless);
                driver = useGrid ? remote(gridUrl, o) : new ChromeDriver(o);
            }
            case "firefox" -> {
                FirefoxOptions o = firefoxOptions(headless);
                driver = useGrid ? remote(gridUrl, o) : new FirefoxDriver(o);
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
        DRIVER.set(driver);
        return driver;
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions o = new ChromeOptions();
        if (headless) o.addArguments("--headless=new");
        o.addArguments("--window-size=1920,1080", "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
        // Disable password-manager popups that interfere with SauceDemo
        o.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        return o;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions o = new FirefoxOptions();
        if (headless) o.addArguments("-headless");
        o.addArguments("--width=1920", "--height=1080");
        return o;
    }

    private static WebDriver remote(String gridUrl, MutableCapabilities options) {
        try {
            return new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid grid.url: " + gridUrl, e);
        }
    }

    public static WebDriver get() {
        return DRIVER.get();
    }

    public static void quit() {
        WebDriver d = DRIVER.get();
        if (d != null) {
            d.quit();
            DRIVER.remove();
        }
    }
}
