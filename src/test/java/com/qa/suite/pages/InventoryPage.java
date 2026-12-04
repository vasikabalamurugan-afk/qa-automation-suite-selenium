package com.qa.suite.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class InventoryPage extends BasePage {
    private static final By TITLE = By.cssSelector(".title");
    private static final By ITEMS = By.cssSelector(".inventory_item");
    private static final By ADD_BUTTONS = By.cssSelector(".inventory_item button");
    private static final By CART_BADGE = By.cssSelector(".shopping_cart_badge");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    @Step("Read page title")
    public String getTitle() {
        return text(TITLE);
    }

    @Step("Count products on inventory page")
    public int getItemCount() {
        visible(ITEMS);
        return driver.findElements(ITEMS).size();
    }

    @Step("Add first product to cart")
    public InventoryPage addFirstItemToCart() {
        wait.until(d -> !d.findElements(ADD_BUTTONS).isEmpty());
        driver.findElements(ADD_BUTTONS).get(0).click();
        return this;
    }

    @Step("Read cart badge count")
    public String getCartCount() {
        return text(CART_BADGE);
    }
}
