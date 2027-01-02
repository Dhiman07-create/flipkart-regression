package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import static com.codeborne.selenide.Selenide.*;

public class RegressionTest extends BaseTest {

    @Test
    public void tc01_validLogin()
    {
        String phone = System.getenv("FLIPKART_TEST_PHONE");
        Assert.assertNotNull(phone,
                "Set the FLIPKART_TEST_PHONE environment variable to a real mobile number registered with Flipkart to run this test. A real OTP SMS will be sent to it.");
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        homePage.clickOnLogin();
        LoginPage loginPage = new LoginPage();
        loginPage.enterPhoneNumber(phone);
        loginPage.clickContinue();
        loginPage.verifyOtpScreenDisplayed();
    }

    @Test
    public void tc02_inValidLogin()
    {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        homePage.clickOnLogin();
        LoginPage loginPage = new LoginPage();
        loginPage.enterPhoneNumber("123");
        loginPage.verifyContinueDisabledForInvalidNumber();
    }

    @Test
    public void tc03_verifyTopNavigationMenus() {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        int found = 0;
        for (String category : HomePage.KNOWN_NAV_CATEGORIES) {
            if (homePage.isNavCategoryVisible(category)) {
                found++;
            }
        }
        Assert.assertTrue(found >= 5,
                "Expected at least 5 of the known top-nav categories to be visible, found " + found);
    }

    @Test
    public void tc04_verifyProductCategoryNavigation() {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        String category = homePage.findAvailableNavCategory();
        homePage.clickNavCategoryAndVerifyNavigation(category);
    }

    @Test
    public void tc05_verifySearchBarValid() {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        SearchResultsPage results = homePage.search("iPhone 17");
        results.verifyResultsContain("iPhone 17");
    }

    // Flipkart no longer shows a "Show results for ..." spell-correction banner; it silently
    // returns corrected results, so this verifies the correction itself rather than the banner.
    @Test
    public void tc06_verifySearchBarSpellCorrection() {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        SearchResultsPage results = homePage.search("iPhon 17");
        results.verifyResultsContain("iPhone 17");
    }

    @Test
    public void tc07_verifySearchFilters() throws InterruptedException {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        SearchResultsPage results = homePage.search("Laptop");
        results.applyBrandFilter("HP");
        results.verifyBrandFiltered("HP");
        results.applyPriceFilter("₹50000", "₹75000");
        results.verifyPriceRange(50000, 75000);
    }

    @Test
    public void tc08_verifyProductCardsOnPLP() throws InterruptedException {
        open("https://www.flipkart.com/search?q=iphone");
        ProductListingPage plp = new ProductListingPage();
        plp.verifyProductCards();
    }

    @Test
    public void tc09_verifySortByPriceLowToHigh() throws InterruptedException {
        open("https://www.flipkart.com/search?q=laptop");
        ProductListingPage plp = new ProductListingPage();
        plp.sortByPriceLowToHigh();
        plp.verifyProductsSortedLowToHigh();
    }

    @Test
    public void tc10_verifyPaginationNextPageLoadsCorrectly() throws InterruptedException {
        open("https://www.flipkart.com/search?q=mobile");
        ProductListingPage plp = new ProductListingPage();
        int initialProductCount = plp.getProductCount();
        Thread.sleep(3000);
        plp.scrollToPagination();
        plp.clickNextPage();
        plp.verifyNextPageLoaded(initialProductCount);
    }

    @Test
    public void tc11_verifyOutOfStockItemsOnPLP() {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        SearchResultsPage results = homePage.search("iphone");
        results.verifyOutOfStockItemsVisible();
    }

    @Test
    public void tc12_verifyProductImagesCarousel() {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        SearchResultsPage results = homePage.search("iphone");
        ProductDetailsPage pdp = results.openFirstProduct();
        pdp.verifyImageGalleryLoaded();
    }

    @Test
    public void tc13_verifyProductSpecs() {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        SearchResultsPage results = homePage.search("iPhone 14");
        results.openFirstProduct();
        ProductDetailsPage pdp = new ProductDetailsPage();
        pdp.verifyProductSpecificationsVisible();
    }

    // Flipkart no longer offers an "Add to cart" action on the PDP (only "Buy now"), so this
    // test now checks that the product a user opens from search results is the same product
    // shown on its own detail page, rather than a cart flow that no longer exists.
    @Test
    public void tc14_verifyPlpToPdpProductConsistency() {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        SearchResultsPage results = homePage.search("iPhone 17 Pro Max");
        String plpTitle = results.getFirstProductTitle();
        String plpPrice = results.getFirstProductPrice();
        ProductDetailsPage pdp = results.openFirstProduct();
        String pdpTitle = pdp.getProductTitle();
        String pdpPrice = pdp.getProductPrice();
        Assert.assertTrue(
                pdpTitle.contains(plpTitle) || plpTitle.contains(pdpTitle),
                "PDP title does not match the product opened from PLP.\nPLP: " + plpTitle + "\nPDP: " + pdpTitle
        );
        Assert.assertEquals(pdpPrice, plpPrice, "Price shown on PDP does not match the price shown on PLP");
    }

    // Buy Now requires login before checkout; since automating real OTP delivery isn't safe to
    // run on every build, this test verifies the purchase flow correctly reaches the login gate.
    @Test
    public void tc15_buyNowTest() {
        open("https://www.flipkart.com");
        HomePage homePage = new HomePage();
        SearchResultsPage results = homePage.search("iPhone 17 Pro Max");
        ProductDetailsPage pdp = results.openFirstProduct();
        pdp.clickBuyNow();
        LoginPage loginPage = new LoginPage();
        loginPage.verifyLoginPopupVisible();
    }
}
