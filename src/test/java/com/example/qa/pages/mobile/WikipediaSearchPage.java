package com.example.qa.pages.mobile;

import com.example.qa.utils.XPathText;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public final class WikipediaSearchPage extends MobilePage {
    static final By INPUT = id("search_src_text");

    public WikipediaSearchPage(AndroidDriver driver) { super(driver); }

    public WikipediaSearchPage awaitLoaded() {
        awaitVisible("Wikipedia search input is not visible", INPUT);
        return this;
    }

    public boolean inputDisplayed() { return awaitVisible("Search input is absent", INPUT).isDisplayed(); }

    public WikipediaSearchPage search(String query) {
        WebElement input = awaitVisible("Search input is absent", INPUT);
        input.click();
        input.clear();
        input.sendKeys(query);
        wait.withMessage("Search input did not contain: " + query)
                .until(d -> visibleNow(INPUT).map(e -> query.equals(e.getText())).orElse(false));
        return this;
    }

    public String queryText() {
        return awaitVisible("Search input is absent", INPUT).getText();
    }

    public String resultLabel(String expectedTitle) {
        return label(awaitResult(expectedTitle));
    }

    public WikipediaArticlePage openResult(String expectedTitle) {
        // Do not click a random first row, or an identically named keyboard suggestion.
        click("Could not open result: " + expectedTitle, resultLocators(expectedTitle));
        return new WikipediaArticlePage(driver).awaitLoaded();
    }

    private WebElement awaitResult(String expectedTitle) {
        return awaitVisible("Search did not show the article: " + expectedTitle
                + ". Check internet connectivity and English search language.", resultLocators(expectedTitle));
    }

    private By[] resultLocators(String title) {
        String exact = XPathText.literal(title);
        // Native older layouts expose page_list_item_title; Compose rows may merge title + description.
        // Restrict matching to a complete title or a complete title followed by a separator.
        String mergedComma = XPathText.literal(title + ",");
        String mergedNewline = XPathText.literal(title + "\n");
        String matches = "(@text=" + exact + " or @content-desc=" + exact
                + " or starts-with(@text," + mergedComma + ") or starts-with(@content-desc," + mergedComma + ")"
                + " or starts-with(@text," + mergedNewline + ") or starts-with(@content-desc," + mergedNewline + "))";
        String notInput = "not(@class='android.widget.EditText') and not(@resource-id='" + PACKAGE + ":id/search_src_text')";
        return new By[] {
                By.xpath("//*[@resource-id='" + PACKAGE + ":id/page_list_item_title' and @text=" + exact + "]"),
                By.xpath("//*[@resource-id='" + PACKAGE + ":id/fragment_search_results']//*[" + matches + " and " + notInput + "]"),
                // Some Android accessibility trees flatten Compose's FragmentContainerView.
                By.xpath("//*[@package='" + PACKAGE + "' and " + matches + " and " + notInput
                        + " and not(ancestor::*[@resource-id='" + PACKAGE + ":id/search_toolbar'])]")
        };
    }

    public static boolean labelMatchesTitle(String label, String title) {
        return label.equals(title) || label.startsWith(title + ",") || label.startsWith(title + "\n");
    }
}
