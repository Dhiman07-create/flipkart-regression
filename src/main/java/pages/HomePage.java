package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.WebBrowserUtils;

import java.time.Duration;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;

public class HomePage {
    private final SelenideElement login =
            $x("//span[text()='Login']");

    // The header renders more than one input[name='q'] (a real editable one plus a
    // read-only decoy used at some breakpoints) and which one is actually visible isn't
    // always the first in document order, so pick whichever of them is currently displayed.
    private final ElementsCollection searchInputs =
            $$x("//input[@name='q']");

    @Step("Click on login")
    public void clickOnLogin(){
        login.shouldBe(visible, Duration.ofSeconds(30));
        WebBrowserUtils.robustClick(login);
    }

    // The set of categories Flipkart shows in the top nav isn't fixed - it can vary by session/
    // personalization - so checks below tolerate some of these being absent rather than requiring all.
    public static final String[] KNOWN_NAV_CATEGORIES = {
            "Fashion", "Mobiles", "Electronics", "Beauty", "Home",
            "Appliances", "Furniture", "Books", "Sports & fitness",
            "Toys, baby care", "Food and healthcare", "Auto accessories", "For You"
    };

    private SelenideElement navCategory(String category) {
        // The category label sits in a nested <div> inside the <a>, not as the anchor's own
        // direct text, so match on the anchor's full rendered text instead of text()=.
        return $x("//a[normalize-space(.)='" + category + "']");
    }

    private SelenideElement visibleSearchBar() {
        long deadline = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < deadline) {
            for (SelenideElement input : searchInputs) {
                if (input.isDisplayed()) {
                    return input;
                }
            }
            sleep(300);
        }
        throw new AssertionError("No visible search input (name='q') found on the page");
    }

    @Step("Wait for top navigation to render")
    public void waitForNavReady() {
        visibleSearchBar();
    }

    @Step("Click nav category: {category}")
    public void clickNavCategory(String category) {
        SelenideElement el = navCategory(category).shouldBe(visible, Duration.ofSeconds(15));
        WebBrowserUtils.robustClick(el);
    }

    @Step("Click nav category and confirm navigation, retrying the click once: {category}")
    public void clickNavCategoryAndVerifyNavigation(String category) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            clickNavCategory(category);
            if (hasNavigatedAwayFromHome(8000)) {
                return;
            }
        }
        throw new AssertionError("Clicking the category '" + category + "' did not navigate away from the homepage");
    }

    private boolean hasNavigatedAwayFromHome(long timeoutMillis) {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        do {
            String currentUrl = com.codeborne.selenide.WebDriverRunner.getWebDriver().getCurrentUrl();
            if (!currentUrl.equals("https://www.flipkart.com") && !currentUrl.equals("https://www.flipkart.com/")) {
                return true;
            }
            sleep(500);
        } while (System.currentTimeMillis() < deadline);
        return false;
    }

    @Step("Check whether nav category is currently visible: {category}")
    public boolean isNavCategoryVisible(String category) {
        waitForNavReady();
        SelenideElement el = navCategory(category);
        return el.exists() && el.isDisplayed();
    }

    @Step("Find the first currently-visible known nav category")
    public String findAvailableNavCategory() {
        waitForNavReady();
        for (String category : KNOWN_NAV_CATEGORIES) {
            SelenideElement el = navCategory(category);
            if (el.exists() && el.isDisplayed()) {
                return category;
            }
        }
        throw new IllegalStateException("None of the known top-nav categories were found on the homepage");
    }

    @Step()
    public SearchResultsPage search(String query) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            visibleSearchBar().setValue(query).pressEnter();
            if (waitForSearchNavigation()) {
                break;
            }
        }
        return page(SearchResultsPage.class);
    }

    private boolean waitForSearchNavigation() {
        long deadline = System.currentTimeMillis() + 6000;
        while (System.currentTimeMillis() < deadline) {
            String currentUrl = com.codeborne.selenide.WebDriverRunner.getWebDriver().getCurrentUrl();
            if (currentUrl.contains("/search")) {
                return true;
            }
            sleep(300);
        }
        return false;
    }

}
