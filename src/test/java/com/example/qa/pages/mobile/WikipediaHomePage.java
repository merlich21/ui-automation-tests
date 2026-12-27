package com.example.qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import java.time.Duration;

public final class WikipediaHomePage extends MobilePage {
    private static final By[] NAVIGATION = {
            id("main_nav_tab_container"), id("main_nav_bar"), id("main_nav_rail")
    };
    private static final By[] HOME_TAB = {
            By.xpath("//*[@text='Home' or @content-desc='Home' or starts-with(@content-desc,'Home,')]"),
            By.xpath("//*[@text='Explore' or @content-desc='Explore' or starts-with(@content-desc,'Explore,')]")
    };
    private static final By[] SEARCH_TAB = {
            By.xpath("//*[@resource-id='" + PACKAGE + ":id/main_nav_tab_container' or @resource-id='"
                    + PACKAGE + ":id/main_nav_rail']//*[@text='Search' or @content-desc='Search']"),
            AppiumBy.accessibilityId("Search"), By.xpath("//*[@text='Search' or starts-with(@content-desc,'Search,')]")
    };
    private static final By[] SEARCH_CONTROLS = {
            id("search_card"), id("search_text_view"), AppiumBy.accessibilityId("Search Wikipedia"),
            By.xpath("//*[@text='Search Wikipedia' and not(@class='android.widget.EditText')]")
    };

    public WikipediaHomePage(AndroidDriver driver) { super(driver); }

    public WikipediaHomePage awaitReady() {
        // The official 50626 APK has an initial Compose onboarding and personalization flow.
        // For repeatable tests, finish this once on a dedicated English-language device.
        wait.withMessage("Wikipedia navigation did not appear. Finish the welcome/personalization screens "
                + "once, set Wikipedia's primary language to English and restart the test.")
                .until(d -> navigationPresent());
        return this;
    }

    public boolean navigationDisplayed() {
        return wait.withMessage("Main navigation is missing").until(d -> navigationPresent());
    }

    private boolean navigationPresent() {
        // Some accessibility trees omit the ComposeView wrapper; require both tab labels then.
        return visibleNow(HOME_TAB).isPresent()
                && (visibleNow(NAVIGATION).isPresent() || visibleNow(SEARCH_TAB).isPresent());
    }

    public boolean homeTabDisplayed() {
        return awaitVisible("Home navigation is missing", HOME_TAB).isDisplayed();
    }

    public WikipediaSearchPage openSearch() {
        // Prefer the search bar when present. In the current version, the first Search-tab click
        // opens history, and the search bar (or a second Search-tab click) opens SearchActivity.
        if (visibleNow(WikipediaSearchPage.INPUT).isEmpty()) {
            if (visibleNow(SEARCH_CONTROLS).isPresent()) {
                click("Search bar is not clickable", SEARCH_CONTROLS);
            } else {
                click("Search tab is not clickable", SEARCH_TAB);
            }
        }
        if (waitBriefly(Duration.ofSeconds(7), WikipediaSearchPage.INPUT).isEmpty()) {
            if (visibleNow(SEARCH_CONTROLS).isPresent()) {
                click("Search action in history is not clickable", SEARCH_CONTROLS);
            } else {
                click("Search tab did not open search", SEARCH_TAB);
            }
        }
        return new WikipediaSearchPage(driver).awaitLoaded();
    }
}
