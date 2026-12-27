package com.example.qa.tests.mobile;

import com.example.qa.driver.MobileDriverFactory;
import com.example.qa.pages.mobile.WikipediaHomePage;
import com.example.qa.utils.FailureArtifacts;
import io.appium.java_client.android.AndroidDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseMobileTest {
    protected AndroidDriver driver;
    protected WikipediaHomePage home;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = MobileDriverFactory.create();
        home = new WikipediaHomePage(driver).awaitReady();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            FailureArtifacts.capture(driver, result, "mobile");
        } finally {
            if (driver != null) {
                try { driver.quit(); }
                finally { driver = null; home = null; }
            }
        }
    }
}
