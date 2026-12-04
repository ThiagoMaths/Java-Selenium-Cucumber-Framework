package com.tutorialsninja.automation.pages;

import com.tutorialsninja.automation.framework.Elements;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import java.util.List;
import java.util.Locale;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;


public class SearchResultPage {

    private WebDriver driver;

    public SearchResultPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
        this.driver = driver;
    }

    @FindBy(linkText = "Search")
    public WebElement searchResults;

    @FindBy(css = "input[id='button-search']+h2+p")
    public WebElement searchEmpty;

    @FindBy(xpath = "//span[text()='Add to Cart'][1]")
    public WebElement firstAddToCartOption;

    @FindBy(css = ".product-thumb h4 a")
    public List<WebElement> productNames;

    public boolean containsProduct(String expectedName) {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .ignoring(StaleElementReferenceException.class)
                .until(browser -> browser.findElements(By.cssSelector(".product-thumb h4 a")).stream()
                        .anyMatch(product -> product.getText().toLowerCase(Locale.ROOT)
                                .contains(expectedName.toLowerCase(Locale.ROOT))));
    }

    public boolean isSearchResult() {
        return Elements.isDisplayed(driver, searchResults);
    }

    public boolean isSearchEmpty() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[id='button-search']+h2+p"))) != null;
    }

    public boolean hasProduct() {
        return Elements.isDisplayed(driver, firstAddToCartOption);
    }

    public String emptyMessage() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .ignoring(StaleElementReferenceException.class)
                .until(browser -> {
                    WebElement message = browser.findElement(By.cssSelector("input[id='button-search']+h2+p"));
                    String text = message.getText().trim();
                    return message.isDisplayed() && !text.isEmpty() ? text : null;
                });
    }

}

