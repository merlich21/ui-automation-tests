package com.example.qa.pages.web;

import com.example.qa.utils.XPathText;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public final class BookDetailsPage extends BasePage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By AVAILABILITY = By.cssSelector(".product_main .availability");
    private static final By INFO_TABLE = By.cssSelector("table.table.table-striped");
    private static final By BREADCRUMBS = By.cssSelector(".breadcrumb li");
    private static final By BREADCRUMB_LINKS = By.cssSelector(".breadcrumb a");

    public BookDetailsPage(WebDriver driver) { super(driver); }

    public BookDetailsPage awaitLoaded() {
        visible(TITLE);
        visible(INFO_TABLE);
        return this;
    }

    public String title() { return visible(TITLE).getText().strip(); }
    public String price() { return visible(PRICE).getText().strip(); }
    public String availability() { return visible(AVAILABILITY).getText().strip(); }

    public List<String> breadcrumbs() {
        return driver.findElements(BREADCRUMBS).stream().map(e -> e.getText().strip()).toList();
    }

    public String info(String key) {
        return visible(By.xpath("//table[contains(@class,'table-striped')]//tr[th[normalize-space(.)="
                + XPathText.literal(key) + "]]/td")).getText().strip();
    }

    public CatalogPage goToCategory(String category) {
        WebElement link = wait.until(d -> d.findElements(BREADCRUMB_LINKS).stream()
                .filter(e -> e.isDisplayed() && category.equals(e.getText().strip())).findFirst().orElse(null));
        link.click();
        return new CatalogPage(driver).awaitLoaded();
    }
}
