package com.example.qa.driver;

import com.example.qa.config.TestConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.time.Duration;

public final class MobileDriverFactory {
    private MobileDriverFactory() {}

    public static AndroidDriver create() {
        boolean noReset = TestConfig.flag("mobile.noReset");
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(TestConfig.required("mobile.deviceName"))
                .setAppPackage(TestConfig.required("mobile.appPackage"))
                .setAppActivity(TestConfig.required("mobile.appActivity"))
                .setAppWaitActivity(TestConfig.required("mobile.appWaitActivity"))
                .setNoReset(noReset)
                .setFullReset(false)
                .setNewCommandTimeout(TestConfig.seconds("mobile.newCommandTimeoutSeconds"))
                .setAutoGrantPermissions(!noReset);
        // Start a new application process even when preferences/data are preserved.
        // These options are supported by the recommended UiAutomator2 driver.
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);
        options.setCapability("appium:appWaitDuration", 60000);
        if (!TestConfig.value("mobile.udid").isBlank()) options.setUdid(TestConfig.value("mobile.udid"));
        if (!TestConfig.value("mobile.platformVersion").isBlank()) options.setPlatformVersion(TestConfig.value("mobile.platformVersion"));
        if (!TestConfig.value("mobile.apk").isBlank()) options.setApp(TestConfig.existingFile("mobile.apk").toString());
        AndroidDriver driver;
        try {
            driver = new AndroidDriver(TestConfig.uri("mobile.serverUrl").toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Appium server URL", e);
        }
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            return driver;
        } catch (RuntimeException error) {
            driver.quit();
            throw error;
        }
    }
}
