package com.tutorialsninja.automation.pages;

import com.tutorialsninja.automation.framework.Elements;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import java.util.List;
import java.util.Locale;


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
        return productNames.stream().anyMatch(product -> product.getText().toLowerCase(Locale.ROOT)
                .contains(expectedName.toLowerCase(Locale.ROOT)));
    }

    public boolean isSearchResult() {
        return Elements.isDisplayed(driver, searchResults);
    }

    public boolean isSearchEmpty() {
        return Elements.isDisplayed(driver, searchEmpty);
    }

    public boolean hasProduct() {
        return Elements.isDisplayed(driver, firstAddToCartOption);
    }

    public String emptyMessage() {
        return searchEmpty.getText().trim();
    }

}
