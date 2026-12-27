package com.example.qa.pages.mobile;

import com.example.qa.config.TestConfig;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Optional;

abstract class MobilePage {
    protected final AndroidDriver driver;
    protected final WebDriverWait wait;
    protected static final String PACKAGE = TestConfig.required("mobile.appPackage");

    protected MobilePage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TestConfig.seconds("mobile.timeoutSeconds"));
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    protected static By id(String name) {
        return By.id(PACKAGE + ":id/" + name);
    }

    protected Optional<WebElement> visibleNow(By... options) {
        for (By by : options) {
            for (WebElement element : driver.findElements(by)) {
                try {
                    if (element.isDisplayed()) return Optional.of(element);
                } catch (StaleElementReferenceException ignored) {
                    // Compose/WebView can replace nodes during transitions; retry through the wait.
                }
            }
        }
        return Optional.empty();
    }

    protected WebElement awaitVisible(String message, By... options) {
        return wait.withMessage(message).until(d -> visibleNow(options).orElse(null));
    }

    protected void click(String message, By... options) {
        wait.withMessage(message).until(d -> {
            Optional<WebElement> found = visibleNow(options);
            if (found.isEmpty() || !found.get().isEnabled()) return false;
            try {
                found.get().click();
                return true;
            } catch (StaleElementReferenceException ignored) {
                return false;
            }
        });
    }

    protected Optional<WebElement> waitBriefly(Duration duration, By... options) {
        try {
            return Optional.of(new WebDriverWait(driver, duration)
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> visibleNow(options).orElse(null)));
        } catch (org.openqa.selenium.TimeoutException ignored) {
            return Optional.empty();
        }
    }

    protected static String label(WebElement element) {
        String text = element.getText();
        if (text != null && !text.isBlank()) return text.strip();
        String desc = element.getAttribute("content-desc");
        return desc == null ? "" : desc.strip();
    }
}
