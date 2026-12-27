package com.example.qa.driver;

import com.example.qa.config.TestConfig;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.GeckoDriverService;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.Locale;

public final class WebDriverFactory {
    private WebDriverFactory() {}

    public static WebDriver create() {
        WebDriver driver = switch (TestConfig.required("web.browser").toLowerCase(Locale.ROOT)) {
            case "chrome" -> chrome();
            case "firefox" -> firefox();
            default -> throw new IllegalArgumentException("web.browser must be chrome or firefox");
        };
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().timeouts().pageLoadTimeout(TestConfig.seconds("web.pageLoadSeconds"));
            return driver;
        } catch (RuntimeException error) {
            driver.quit();
            throw error;
        }
    }

    private static ChromeDriver chrome() {
        ChromeOptions options = new ChromeOptions();
        if (TestConfig.flag("web.headless")) options.addArguments("--headless=new");
        options.addArguments("--window-size=1400,1000", "--disable-dev-shm-usage");
        if (TestConfig.flag("web.noSandbox")) options.addArguments("--no-sandbox");
        if (!TestConfig.value("web.proxy").isBlank()) options.addArguments("--proxy-server=" + TestConfig.value("web.proxy"));
        options.setAcceptInsecureCerts(TestConfig.flag("web.acceptInsecureCerts"));
        if (!TestConfig.value("web.browserBinary").isBlank())
            options.setBinary(TestConfig.existingFile("web.browserBinary").toString());
        if (TestConfig.value("web.driverPath").isBlank()) {
            // Automatically resolve a matching browser driver on ordinary workstations.
            var manager = WebDriverManager.chromedriver();
            if (!TestConfig.value("web.browserVersion").isBlank())
                manager.browserVersion(TestConfig.value("web.browserVersion"));
            manager.setup();
            return new ChromeDriver(options);
        }
        ChromeDriverService service = new ChromeDriverService.Builder()
                .usingDriverExecutable(TestConfig.existingFile("web.driverPath").toFile()).build();
        return new ChromeDriver(service, options);
    }

    private static FirefoxDriver firefox() {
        FirefoxOptions options = new FirefoxOptions();
        if (TestConfig.flag("web.headless")) options.addArguments("-headless");
        options.addArguments("--width=1400", "--height=1000");
        options.setAcceptInsecureCerts(TestConfig.flag("web.acceptInsecureCerts"));
        if (!TestConfig.value("web.browserBinary").isBlank())
            options.setBinary(TestConfig.existingFile("web.browserBinary"));
        if (!TestConfig.value("web.proxy").isBlank()) {
            // Firefox expects host:port in the manual proxy capability.
            String address = TestConfig.value("web.proxy").replaceFirst("^https?://", "");
            options.setProxy(new org.openqa.selenium.Proxy().setHttpProxy(address).setSslProxy(address));
        }
        if (TestConfig.value("web.driverPath").isBlank()) {
            var manager = WebDriverManager.firefoxdriver();
            if (!TestConfig.value("web.browserVersion").isBlank())
                manager.browserVersion(TestConfig.value("web.browserVersion"));
            manager.setup();
            return new FirefoxDriver(options);
        }
        GeckoDriverService service = new GeckoDriverService.Builder()
                .usingDriverExecutable(TestConfig.existingFile("web.driverPath").toFile()).build();
        return new FirefoxDriver(service, options);
    }
}
