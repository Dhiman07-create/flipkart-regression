package utils;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;

import static com.codeborne.selenide.Selenide.switchTo;
import static com.codeborne.selenide.Selenide.webdriver;

public class WebBrowserUtils {

    /**
     * Flipkart's header keeps a sticky overlay on top of some elements (e.g. the Login link),
     * which makes a plain click throw ElementClickIntercepted. Fall back to a JS click in that case.
     */
    public static void robustClick(SelenideElement element) {
        try {
            element.scrollIntoView(true).click();
        } catch (Throwable e) {
            // element.click() via JS only fires a single synthetic 'click' event; some Flipkart
            // handlers (e.g. Buy Now) listen for mousedown/mouseup too, so dispatch the full sequence.
            ((JavascriptExecutor) WebDriverRunner.getWebDriver()).executeScript(
                    "var el = arguments[0];" +
                    "['mouseover','mousedown','mouseup','click'].forEach(function(type) {" +
                    "  el.dispatchEvent(new MouseEvent(type, {bubbles: true, cancelable: true, view: window}));" +
                    "});",
                    element);
        }
    }

    public static void switchToLastTab() {
        switchToLastTabDoNotResize();
        webdriver().driver().getWebDriver().manage().window().setSize(new Dimension(1920, 1888));
    }

    public static void switchToLastTabDoNotResize() {
        var windowHandles = WebDriverRunner.getWebDriver().getWindowHandles();
        var lastWindow = windowHandles.toArray()[windowHandles.size() - 1].toString();
        WebDriverRunner.getWebDriver().switchTo().window(lastWindow);
    }

    public static void switchToFirstTab() {
        switchTo().window( 0);
    }

}
