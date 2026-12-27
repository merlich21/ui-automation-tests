package com.example.qa.pages.web;

import com.example.qa.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.net.URI;
import java.util.List;

public final class CatalogPage extends BasePage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By CARDS = By.cssSelector("article.product_pod");
    private static final By CARD_LINK = By.cssSelector("h3 a");
    private static final By CARD_PRICE = By.cssSelector(".price_color");
    private static final By CARD_AVAILABILITY = By.cssSelector(".availability");
    private static final By CARD_IMAGE = By.cssSelector(".image_container img");
    private static final By CATEGORY_LINKS = By.cssSelector(".side_categories a");
    private static final By CATEGORY_BREADCRUMB = By.cssSelector(".breadcrumb li.active");
    private static final By NEXT = By.cssSelector("ul.pager li.next a");
    private static final By PREVIOUS = By.cssSelector("ul.pager li.previous a");
    private static final By PAGE_NUMBER = By.cssSelector("ul.pager li.current");

    public record BookCard(String title, String price, String availability, boolean imageShown) {}

    public CatalogPage(WebDriver driver) { super(driver); }

    public CatalogPage open() {
        driver.get(TestConfig.uri("web.baseUrl").toString());
        return awaitLoaded();
    }

    public CatalogPage awaitLoaded() {
        visible(HEADING);
        wait.until(ExpectedConditions.visibilityOfElementLocated(CARDS));
        return this;
    }

    public String heading() { return visible(HEADING).getText().strip(); }
    public String browserTitle() { return driver.getTitle(); }
    public String url() { return driver.getCurrentUrl(); }

    public List<BookCard> books() {
        awaitLoaded();
        return driver.findElements(CARDS).stream().map(card -> {
            WebElement link = card.findElement(CARD_LINK);
            return new BookCard(link.getDomAttribute("title"), card.findElement(CARD_PRICE).getText().strip(),
                    card.findElement(CARD_AVAILABILITY).getText().strip(), card.findElement(CARD_IMAGE).isDisplayed());
        }).toList();
    }

    public CatalogPage selectCategory(String category) {
        WebElement link = wait.until(d -> d.findElements(CATEGORY_LINKS).stream()
                .filter(e -> e.isDisplayed() && e.getText().strip().equals(category)).findFirst().orElse(null));
        link.click();
        wait.until(ExpectedConditions.textToBe(HEADING, category));
        return awaitLoaded();
    }

    public String breadcrumbCategory() { return visible(CATEGORY_BREADCRUMB).getText().strip(); }

    public BookDetailsPage openFirstBook() {
        WebElement link = visible(CARDS).findElement(CARD_LINK);
        wait.until(ExpectedConditions.elementToBeClickable(link)).click();
        return new BookDetailsPage(driver).awaitLoaded();
    }

    public String pageNumber() { return visible(PAGE_NUMBER).getText().strip(); }
    public CatalogPage next() { return changePage(NEXT); }
    public CatalogPage previous() { return changePage(PREVIOUS); }

    private CatalogPage changePage(By link) {
        String original = driver.getCurrentUrl();
        click(link);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(original)));
        return awaitLoaded();
    }

    public String currentPath() { return URI.create(url()).getPath(); }
}
