package com.example.qa.tests.web;

import com.example.qa.driver.WebDriverFactory;
import com.example.qa.pages.web.CatalogPage;
import com.example.qa.utils.FailureArtifacts;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseWebTest {
    protected WebDriver driver;
    protected CatalogPage catalog;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = WebDriverFactory.create();
        catalog = new CatalogPage(driver).open();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            FailureArtifacts.capture(driver, result, "web");
        } finally {
            if (driver != null) {
                try { driver.quit(); }
                finally { driver = null; catalog = null; }
            }
        }
    }
}
