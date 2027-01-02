package pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import java.time.Duration;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;

public class LoginPage {

    private final SelenideElement phoneInput =
            $x("//input[@type='tel']");

    private final SelenideElement continueButton =
            $x("//button[contains(text(),'Continue')]");

    // Flipkart's copy says "enter the verification code", never the literal word "OTP";
    // the autocomplete="one-time-code" input is the reliable structural signal either way.
    private final SelenideElement otpScreenIndicator =
            $x("//*[contains(text(),'verification code')] | //input[@autocomplete='one-time-code']");

    @Step("Verify Login screen is displayed")
    public void verifyLoginPopupVisible() {
        phoneInput.shouldBe(visible, Duration.ofSeconds(15));
    }

    @Step("Enter mobile number: {value}")
    public void enterPhoneNumber(String value) {
        phoneInput.shouldBe(visible, Duration.ofSeconds(15)).setValue(value);
    }

    @Step("Click Continue button")
    public void clickContinue() {
        continueButton.shouldBe(visible, enabled).click();
    }

    @Step("Verify OTP screen is displayed")
    public void verifyOtpScreenDisplayed() {
        otpScreenIndicator.shouldBe(visible, Duration.ofSeconds(15));
    }

    @Step("Verify Continue is disabled for an invalid mobile number")
    public void verifyContinueDisabledForInvalidNumber() {
        continueButton.shouldBe(visible, Duration.ofSeconds(10));
        continueButton.shouldBe(disabled);
    }
}
