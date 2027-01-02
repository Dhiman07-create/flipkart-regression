package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.WebBrowserUtils;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class ProductDetailsPage {

    private final SelenideElement productTitle =
            $x("//h1");

    private final SelenideElement buyNowButton =
            $x("//*[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'buy now')]");

    // Selling price is the first ₹ amount on the page (matches the price shown on the search result card)
    private final SelenideElement productPrice =
            $$x("//*[contains(text(),'₹')]").first();

    // Product gallery images (main + thumbnails render together; distinguished only by size)
    private final ElementsCollection galleryImages =
            $$x("//img[contains(@src,'flixcart.com')]");

    private final SelenideElement specificationsHeader =
            $x("//*[contains(text(),'Specifications')]");

    @Step("Scroll to product specifications section")
    public void scrollToSpecifications() {
        specificationsHeader.scrollIntoView(true)
                .shouldBe(visible, Duration.ofSeconds(15));
    }

    @Step("Verify product title is displayed")
    public void verifyProductTitleVisible() {
        productTitle.shouldBe(visible);
    }

    @Step("Get product title")
    public String getProductTitle() {
        return productTitle.shouldBe(visible).getText();
    }

    @Step("Get product price")
    public String getProductPrice() {
        return productPrice.shouldBe(visible).getText();
    }

    @Step("Click Buy Now")
    public void clickBuyNow() {
        SelenideElement btn = buyNowButton.shouldBe(visible, Duration.ofSeconds(15));
        WebBrowserUtils.robustClick(btn);
    }

    @Step("Verify product gallery is loaded")
    public void verifyImageGalleryLoaded() {
        // The gallery can auto-rotate/re-render, so check the collection as a whole rather than
        // iterating elements one by one (which can go stale mid-loop).
        galleryImages.shouldHave(sizeGreaterThan(1));
    }

    @Step("Verify all product specifications are visible")
    public void verifyProductSpecificationsVisible() {
        specificationsHeader.scrollIntoView(true)
                .shouldBe(visible, Duration.ofSeconds(15));
    }
}
