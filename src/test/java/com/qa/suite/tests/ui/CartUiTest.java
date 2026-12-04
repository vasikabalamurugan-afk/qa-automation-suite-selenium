package com.qa.suite.tests.ui;

import com.qa.suite.base.BaseUiTest;
import com.qa.suite.pages.InventoryPage;
import com.qa.suite.pages.LoginPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI Tests")
@Feature("Cart")
public class CartUiTest extends BaseUiTest {

    @Story("Browse products")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "ui", description = "Inventory page lists 6 products")
    public void inventoryShowsSixProducts() {
        InventoryPage inventory = new LoginPage(driver()).loginAs("standard_user", "secret_sauce");
        assertThat(inventory.getItemCount()).isEqualTo(6);
    }

    @Story("Add to cart")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = "ui", description = "Adding a product updates the cart badge to 1")
    public void addingItemUpdatesCartBadge() {
        InventoryPage inventory = new LoginPage(driver()).loginAs("standard_user", "secret_sauce");
        inventory.addFirstItemToCart();
        assertThat(inventory.getCartCount()).isEqualTo("1");
    }
}