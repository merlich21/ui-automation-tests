package com.example.qa.tests.web;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import static org.testng.Assert.*;

public final class BooksCatalogTest extends BaseWebTest {
    @Test(groups = "web", description = "WEB-01: главная страница и каталог отображаются корректно")
    public void homeShowsCatalog() {
        assertEquals(catalog.heading(), "All products", "Heading of the public catalog");
        assertTrue(catalog.browserTitle().contains("Books to Scrape"), "Browser title should identify the site");
        var books = catalog.books();
        assertEquals(books.size(), 20, "First catalog page should display 20 cards");
        assertTrue(books.stream().allMatch(b -> b.title() != null && !b.title().isBlank() && b.imageShown()),
                "All cards must contain a title and a visible image element");
    }

    @DataProvider(name = "categories")
    public Object[][] categories() {
        return new Object[][] {
                {"Travel", "/travel_2/"}, {"Mystery", "/mystery_3/"}, {"Poetry", "/poetry_23/"}
        };
    }

    @Test(groups = "web", dataProvider = "categories", description = "WEB-02: переход в выбранную категорию")
    public void categoryNavigationShowsCorrectPage(String category, String pathPart) {
        catalog.selectCategory(category);
        assertEquals(catalog.heading(), category);
        assertEquals(catalog.breadcrumbCategory(), category, "Active breadcrumb must match selected category");
        assertTrue(catalog.currentPath().contains(pathPart), "Category path: " + catalog.currentPath());
        assertFalse(catalog.books().isEmpty(), "Category should contain books");
    }

    @Test(groups = "web", description = "WEB-03: выбранная карточка открывает страницу этой книги")
    public void openBookDetails() {
        var expected = catalog.books().get(0);
        var detail = catalog.openFirstBook();
        assertEquals(detail.title(), expected.title());
        List<String> path = detail.breadcrumbs();
        assertEquals(path.get(path.size() - 1), expected.title());
        assertTrue(path.contains("Books"));
    }

    @Test(groups = "web", description = "WEB-04: цена и наличие в каталоге и на карточке согласованы")
    public void bookPriceAndAvailabilityAreConsistent() {
        var expected = catalog.books().get(0);
        assertTrue(expected.price().matches("£\\d+\\.\\d{2}"), "Catalog price in GBP: " + expected.price());
        var detail = catalog.openFirstBook();
        assertEquals(detail.price(), expected.price(), "Price must remain the same on details page");
        assertEquals(detail.info("Price (incl. tax)"), detail.price());
        assertTrue(detail.availability().startsWith(expected.availability()));
        assertEquals(detail.info("Availability"), detail.availability());
        assertEquals(detail.info("Product Type"), "Books");
        assertFalse(detail.info("UPC").isBlank(), "Product information should include a UPC");
    }

    @Test(groups = "web", description = "WEB-05: пагинация вперёд и назад меняет список и возвращает его")
    public void paginationChangesAndRestoresBooks() {
        var firstPage = catalog.books().stream().map(book -> book.title()).toList();
        assertTrue(catalog.pageNumber().matches("Page 1 of \\d+"));
        catalog.next();
        assertTrue(catalog.pageNumber().matches("Page 2 of \\d+"));
        var secondPage = catalog.books().stream().map(book -> book.title()).toList();
        assertFalse(firstPage.equals(secondPage), "Second page must display different books");
        assertTrue(catalog.currentPath().endsWith("page-2.html"));
        catalog.previous();
        assertTrue(catalog.pageNumber().matches("Page 1 of \\d+"));
        assertEquals(catalog.books().stream().map(book -> book.title()).toList(), firstPage);
    }

    @Test(groups = "web", description = "WEB-06: хлебные крошки возвращают в исходную категорию")
    public void breadcrumbReturnsToCategory() {
        catalog.selectCategory("Travel");
        var name = catalog.books().get(0).title();
        var detail = catalog.openFirstBook();
        assertEquals(detail.title(), name);
        assertTrue(detail.breadcrumbs().contains("Travel"));
        var returned = detail.goToCategory("Travel");
        assertEquals(returned.heading(), "Travel");
        assertTrue(returned.books().stream().anyMatch(book -> name.equals(book.title())));
    }
}
