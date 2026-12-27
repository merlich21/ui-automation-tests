package com.example.qa.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public final class FailureArtifacts {
    private FailureArtifacts() {}

    public static void capture(WebDriver driver, ITestResult result, String suite) {
        if (driver == null || result.isSuccess()) return;
        String testName = result.getMethod().getMethodName().replaceAll("[^a-zA-Z0-9_-]", "_");
        Path folder = Path.of("target", "artifacts", suite, testName + "-" + UUID.randomUUID().toString().substring(0, 8));
        try {
            Files.createDirectories(folder);
        } catch (Exception error) {
            System.err.println("Cannot create diagnostic directory: " + error);
            return;
        }
        // Each capture is independent: a dead driver should not hide the original failure.
        try {
            if (driver instanceof TakesScreenshot screenshot)
                Files.write(folder.resolve("screen.png"), screenshot.getScreenshotAs(OutputType.BYTES));
        } catch (Exception error) {
            System.err.println("Cannot capture screenshot: " + error.getMessage());
        }
        try {
            Files.writeString(folder.resolve(suite.equals("mobile") ? "page-source.xml" : "page-source.html"),
                    driver.getPageSource(), StandardCharsets.UTF_8);
        } catch (Exception error) {
            System.err.println("Cannot capture source: " + error.getMessage());
        }
        try {
            String context = suite.equals("mobile") ? "Appium native context" : driver.getCurrentUrl();
            Files.writeString(folder.resolve("context.txt"), result.getName() + System.lineSeparator() + context
                    + System.lineSeparator() + String.valueOf(result.getThrowable()), StandardCharsets.UTF_8);
        } catch (Exception error) {
            System.err.println("Cannot capture context: " + error.getMessage());
        }
        System.err.println("Failure diagnostics: " + folder.toAbsolutePath());
    }
}
