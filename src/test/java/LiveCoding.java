package TbcLive;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import org.junit.BeforeClass;
import org.testng.annotations.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.testng.Assert.*;

public class LiveCoding{

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    private static final String BASE_URL = "https://www.tbcbank.ge/";
    private static final DateTimeFormatter BLOG_FMT =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    @BeforeSuite
    public void beforeClass() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false)
        );
    }

    @BeforeMethod
    public void beforeMethod() {
        context = browser.newContext();
        page = context.newPage();
        open("");
    }

    @AfterMethod(alwaysRun = true)
    public void afterMethod() {
        if (context != null) context.close();
    }

    @AfterClass(alwaysRun = true)
    public void afterClass() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test
    public void languageSwitchToEnglish() {

        // TODO: Implement switchToEnglishIfNeeded()
        // Should:
        // 1. Detect current language
        // 2. Switch only if not already English
        // 3. Avoid unnecessary clicks
        switchToEnglishIfNeeded();

        // IMPORTANT:
        // Do NOT change the selector strategy (getByRole + accessible name).
        // If multiple elements match, scope the locator properly (e.g., to header)
        // instead of switching to fragile CSS selectors or using generic locators.
        // The goal is to keep role-based, accessibility-driven selectors.

        Locator productsLink = page.getByRole(AriaRole.LINK,
                new Page.GetByRoleOptions().setName("En"));

        expectVisible(productsLink);
    }

    @Test
    public void filterResetRestoresDefaultState() {

        open("en/offers/all-offers?segment=All&filters=");

        // FIXME: Find the correct selector
        Locator resultCards = page.locator("tbcx-pw-card");

        int defaultCount = countCards(resultCards);

        // TODO:
        // Replace manual filter click logic with:
        // applyFilterAndReturnCount(String filterTestId)
        int filteredCount = applyFilterAndReturnCount("Installment-filter");


        assertTrue(filteredCount > 0, "Expected at least one filtered result");

        Locator resetFilters = page.locator("[data-test='reset-filters']");
        resetFilters.click();

        // TODO: Use waitForPageStable() after reset
        waitForPageStable();

        int afterResetCount = countCards(resultCards);

        assertEquals(afterResetCount, defaultCount,
                "After reset, results should match default state");
    }

    @Test
    public void verifyBlogsAreSortedByDateDescending() {

        open("en/blogs");

        Locator cards = page.locator("app-marketing-list tbcx-pw-image-card");
        assertTrue(countCards(cards) > 0, "No blog cards found");

        int take = Math.min(5, countCards(cards));
        List<LocalDate> dates = new ArrayList<>();

        for (int i = 0; i < take; i++) {

            // TODO:
            // Replace this with clickCardByIndex(int index)
            // which internally:
            // - re-fetches locator
            // - scrolls
            // - clicks safely
            clickCardByIndex(i);

            String dateText = page.locator("app-textpage-header app-textpage-additional")
                    .innerText().trim();

            dates.add(parseDate(dateText));

            page.goBack(new Page.GoBackOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
            waitForPageStable();
        }

        assertSortedDescending(dates);
    }

    // ============================
    // Existing utility methods
    // ============================

    private void open(String relativeUrl) {
        String url = relativeUrl == null ? "" : relativeUrl.trim();
        page.navigate(BASE_URL + url,
                new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
    }

    private int countCards(Locator locator) {
        locator.first().waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        return locator.count();
    }

    private LocalDate parseDate(String text) {
        return LocalDate.parse(text.trim(), BLOG_FMT);
    }

    private void expectVisible(Locator locator) {
        locator.waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    }

    private void assertSortedDescending(List<LocalDate> dates) {
        List<LocalDate> sorted = new ArrayList<>(dates);
        sorted.sort(Comparator.reverseOrder());
        assertEquals(dates, sorted, "Dates are not sorted descending");
    }

    // ============================
    // TODO – Students must implement
    // ============================

    // TODO:
    // Wait until page is stable.
    // Should not use Thread.sleep().
    // Should rely on proper Playwright waiting strategy.
    private void waitForPageStable() {
        // implement
    }

    // TODO:
    // Detect current language and switch to English only if needed.
    // Must avoid unnecessary clicks.
    private void switchToEnglishIfNeeded() {
        // implement
    }

    // TODO:
    // Click filter by testId and return updated results count.
    // Should wait properly for results to update.
    private int applyFilterAndReturnCount(String filterTestId) {
        // implement
        return 0;
    }

    // TODO:
    // Click blog card by index.
    // Must:
    // - re-fetch cards locator
    // - scroll into view
    // - click safely
    private void clickCardByIndex(int index) {
        // implement
    }
}
