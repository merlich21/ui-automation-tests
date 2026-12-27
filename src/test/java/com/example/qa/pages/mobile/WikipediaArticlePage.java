package com.example.qa.pages.mobile;

import com.example.qa.utils.XPathText;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public final class WikipediaArticlePage extends MobilePage {
    private static final By WEB_VIEW = id("page_web_view");

    public WikipediaArticlePage(AndroidDriver driver) { super(driver); }

    public WikipediaArticlePage awaitLoaded() {
        awaitVisible("Article WebView did not appear", WEB_VIEW);
        return this;
    }

    public String title(String expectedTitle) {
        // Use the native accessibility tree of the article WebView, not the search result page.
        // This avoids relying on debuggable WEBVIEW contexts in a production APK.
        String title = XPathText.literal(expectedTitle);
        String condition = "(@text=" + title + " or @content-desc=" + title + ")";
        By inside = By.xpath("//*[@resource-id='" + PACKAGE + ":id/page_web_view']//*[" + condition + "]");
        By own = By.xpath("//*[@resource-id='" + PACKAGE + ":id/page_web_view' and " + condition + "]");
        By webViewChild = By.xpath("//android.webkit.WebView//*[" + condition + "]");
        WebElement actual = awaitVisible("Expected article heading not visible in the WebView: " + expectedTitle,
                inside, own, webViewChild);
        String actualText = actual.getText();
        if (expectedTitle.equals(actualText)) return actualText;
        String description = actual.getAttribute("content-desc");
        return expectedTitle.equals(description) ? description : label(actual);
    }

    public boolean articleDisplayed() { return awaitVisible("Article WebView is missing", WEB_VIEW).isDisplayed(); }
}
