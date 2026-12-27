package com.example.qa.tests.mobile;

import com.example.qa.pages.mobile.WikipediaSearchPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public final class WikipediaTest extends BaseMobileTest {
    @DataProvider(name = "articles")
    public Object[][] articles() {
        return new Object[][] {
                {"Albert Einstein", "Albert Einstein"},
                {"Mars", "Mars"}
        };
    }

    @Test(groups = "mobile", description = "MOB-01: приложение открывает главный экран и форму поиска")
    public void homeScreenAndSearchAreAvailable() {
        assertTrue(home.navigationDisplayed(), "Main navigation should be visible");
        assertTrue(home.homeTabDisplayed(), "Home/Explore tab should exist");
        assertTrue(home.openSearch().inputDisplayed(), "Search input should be visible");
    }

    @Test(groups = "mobile", dataProvider = "articles", description = "MOB-02: поиск по ключевому слову возвращает нужную статью")
    public void searchShowsMatchingArticle(String query, String expectedTitle) {
        var search = home.openSearch().search(query);
        assertEquals(search.queryText(), query, "Typed query is preserved");
        assertTrue(WikipediaSearchPage.labelMatchesTitle(search.resultLabel(expectedTitle), expectedTitle),
                "Search results must contain the intended article");
    }

    @Test(groups = "mobile", dataProvider = "articles", description = "MOB-03: открытие выбранной статьи и проверка заголовка")
    public void articleOpensWithExpectedTitle(String query, String expectedTitle) {
        var search = home.openSearch().search(query);
        var article = search.openResult(expectedTitle);
        assertTrue(article.articleDisplayed(), "Article should be rendered in its WebView");
        assertEquals(article.title(expectedTitle), expectedTitle, "Actual article title, not result-list title");
    }

    @Test(groups = "mobile", description = "MOB-04: замена поискового запроса обновляет результаты")
    public void newQueryUpdatesSearchResults() {
        var search = home.openSearch().search("Albert Einstein");
        assertTrue(WikipediaSearchPage.labelMatchesTitle(search.resultLabel("Albert Einstein"), "Albert Einstein"));
        search.search("Mars");
        assertEquals(search.queryText(), "Mars");
        assertTrue(WikipediaSearchPage.labelMatchesTitle(search.resultLabel("Mars"), "Mars"));
    }
}
