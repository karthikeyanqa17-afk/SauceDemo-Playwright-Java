package com.saucedemo.tests;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.saucedemo.base.BaseTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class SignInAndPurchaseTest extends BaseTest {

    // users.json fields-ஐ மேப் பண்ண Java Record
    public record User(String firstName, String lastName, String email, String password) {}

    // =========================================================================
    // TEST 1: First User Login from users.json (JS-ல test.skip மாதிரி disabled)
    // =========================================================================
    @Test(enabled = false)
    public void loginWithFirstUserFromJson() throws Exception {
        SoftAssert softAssert = new SoftAssert();
        String baseUrl = "https://sauce-demo.myshopify.com/";

        // 1. Base URL open பண்றது
        page.navigate(baseUrl);
        softAssert.assertEquals(page.url(), baseUrl, "Base URL mismatch");
        System.out.println("1. Navigated to Base URL: " + page.url());

        // 2. Log In link click பண்றது
        Locator loginLink = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Log In"));
        softAssert.assertTrue(loginLink.isVisible(), "Log In link not visible");
        loginLink.click();
        System.out.println("2. Clicked on Log In link");

        // 3. Login page URL check
        String loginUrl = "https://sauce-demo.myshopify.com/account/login";
        page.waitForURL(loginUrl);
        softAssert.assertEquals(page.url(), loginUrl, "Login URL mismatch");
        System.out.println("3. Moved to Login Page URL: " + page.url());

        // 4. users.json-ல இருந்து First User (index 0) மட்டும் எடுத்து லாகின் பண்றது
        List<User> users;
        try (FileReader reader = new FileReader("src/test/resources/test-data/users.json")) {
            Type listType = new TypeToken<List<User>>() {}.getType();
            users = new Gson().fromJson(reader, listType);
        }

        User firstUser = users.get(0);

        Locator emailInput = page.getByLabel("Email Address");
        softAssert.assertTrue(emailInput.isVisible(), "Email input not visible");
        emailInput.fill(firstUser.email());
        System.out.println("4. Email filled: " + firstUser.email());

        Locator passwordInput = page.getByLabel("Password");
        softAssert.assertTrue(passwordInput.isVisible(), "Password input not visible");
        passwordInput.fill(firstUser.password());
        System.out.println("5. Password filled successfully");

        Locator signInBtn = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In"));
        softAssert.assertTrue(signInBtn.isEnabled(), "Sign In button not enabled");
        signInBtn.click();
        System.out.println("6. Clicked on Sign In button");

        // 5. Login ஆனதுக்கு அப்புறம் Home URL check
        softAssert.assertEquals(page.url(), baseUrl, "Home URL mismatch after login");
        System.out.println("7. After Login Current URL: " + page.url());

        softAssert.assertAll();
    }

    // =========================================================================
    // TEST 2: Catalog Sold Out Check -> Add to Cart -> Cart Math -> Checkout
    // =========================================================================
    @Test(timeOut = 100000)
    public void catalogSoldOutCheckAndPurchase() {
        SoftAssert softAssert = new SoftAssert();
        String baseUrl = "https://sauce-demo.myshopify.com/";

        // --- STEP 1: Home -> Catalog ---
        page.navigate(baseUrl);
        softAssert.assertEquals(page.url(), baseUrl, "Base URL mismatch");
        System.out.println("1. Opened Base URL: " + page.url());

        Locator catalogLink = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Catalog"));
        softAssert.assertTrue(catalogLink.isVisible(), "Catalog link not visible");
        catalogLink.click();
        System.out.println("2. Clicked on Catalog link");

        String catalogUrl = "https://sauce-demo.myshopify.com/collections/all";
        page.waitForURL(catalogUrl);
        softAssert.assertEquals(page.url(), catalogUrl, "Catalog URL mismatch");
        softAssert.assertTrue(
                page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Products")).isVisible(),
                "Products heading not visible"
        );
        System.out.println("3. Moved to Catalog Page: " + page.url());

        // --- STEP 2: for loop + if/else (Sold Out vs Available) ---
        Locator productCards = page.locator("section.product-grid a");
        productCards.first().waitFor();
        int totalProducts = productCards.count();
        System.out.println("4. Total Products Found: " + totalProducts);

        int firstAvailableIndex = -1;
        String selectedProductName = "";

        for (int i = 0; i < totalProducts; i++) {
            Locator card = productCards.nth(i);
            String name = card.locator("h3").innerText().trim();
            String price = card.locator("h4").innerText().trim();
            boolean isSoldOut = card.locator(".sold-out").isVisible();

            if (isSoldOut) {
                System.out.println("   [SKIP] " + (i + 1) + ". " + name + " (" + price + ") -> Sold Out");
            } else {
                System.out.println("   [AVAILABLE] " + (i + 1) + ". " + name + " (" + price + ")");
                if (firstAvailableIndex == -1) {
                    firstAvailableIndex = i;
                    selectedProductName = name;
                }
            }
        }

        // முதல் Available ப்ராடக்ட்டை கிளிக் பண்றோம்
        if (firstAvailableIndex != -1) {
            Locator targetCard = productCards.nth(firstAvailableIndex);
            softAssert.assertTrue(targetCard.isVisible(), "Target product card not visible");
            targetCard.click();
            System.out.println("5. Clicked Available Product: " + selectedProductName);
        }

        // Product Detail Page லோட் ஆச்சானு check
        Locator productHeading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(selectedProductName));
        productHeading.waitFor();
        softAssert.assertTrue(productHeading.isVisible(), "Product heading not visible");
        System.out.println("6. Navigated to Product Detail Page: " + page.url());

        // --- STEP 3: Select Size 'M', Add to Cart 4 times (for loop), Go to Cart ---
        Locator sizeDropdown = page.getByLabel("Size");
        softAssert.assertTrue(sizeDropdown.isVisible(), "Size dropdown not visible");
        sizeDropdown.selectOption("M");
        softAssert.assertEquals(sizeDropdown.inputValue(), "M", "Size M not selected");
        System.out.println("7. Selected Size: M");

        Locator addToCartBtn = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add to Cart"));
        Locator cartCount = page.locator("#cart-target-desktop");
        int quantityToAdd = 4;

        for (int j = 1; j <= quantityToAdd; j++) {
            softAssert.assertTrue(addToCartBtn.isEnabled(), "Add to Cart button not enabled");

            // Network Synchronization (JS Promise.all + waitForResponse மாதிரி)
            page.waitForResponse(
                    res -> res.url().contains("/cart/add") && res.status() == 200,
                    addToCartBtn::click
            );

            String expectedCount = "(" + j + ")";
            page.waitForCondition(() -> cartCount.innerText().trim().equals(expectedCount));
            softAssert.assertEquals(cartCount.innerText().trim(), expectedCount, "Cart count mismatch");
            System.out.println("8." + j + ". Added to cart | Current Cart Count: " + cartCount.innerText().trim());
        }

        // Header-ல இருக்கிற Check Out link கிளிக் பண்ணி My Cart போறோம்
        Locator checkOutLink = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Check Out"));
        softAssert.assertTrue(checkOutLink.isVisible(), "Check Out link not visible");
        checkOutLink.click();
        System.out.println("9. Clicked Check Out link");

        String cartUrl = "https://sauce-demo.myshopify.com/cart";
        page.waitForURL(cartUrl);
        softAssert.assertEquals(page.url(), cartUrl, "Cart URL mismatch");
        softAssert.assertTrue(
                page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("My Cart")).isVisible(),
                "My Cart heading not visible"
        );
        System.out.println("10. Navigated to My Cart Page: " + page.url());

        // --- STEP 4: My Cart Validation, Price Math, Order Note & Check Out ---
        Locator cart = page.locator("section#cart");

        // 1. Product title & size ('M') verify
        Locator cartProductTitle = cart.locator(".row .info h3 a");
        String titleText = cartProductTitle.innerText().trim();
        softAssert.assertTrue(titleText.contains(selectedProductName), "Cart title missing product name");
        softAssert.assertTrue(titleText.contains("M"), "Cart title missing size M");
        System.out.println("11. Cart Product Verified: " + titleText);

        // 2. Quantity (4) verify
        Locator qtyInput = cart.locator(".row input[name='updates[]']");
        softAssert.assertEquals(qtyInput.inputValue(), String.valueOf(quantityToAdd), "Cart quantity mismatch");
        int actualQty = Integer.parseInt(qtyInput.inputValue());
        System.out.println("12. Cart Quantity Verified: " + actualQty);

        // 3. Unit Price * Qty = Total Price (Java Math)
        String unitPriceText = cart.locator(".row .price").innerText().trim();
        double unitPrice = Double.parseDouble(unitPriceText.replace("£", "").trim());
        String expectedTotal = String.format(Locale.US, "%.2f", unitPrice * actualQty);

        String rowTotalText = cart.locator(".row .total span").innerText().trim();
        String grandTotalText = cart.locator(".cart.total h2").innerText().trim();
        softAssert.assertTrue(rowTotalText.contains("£" + expectedTotal), "Row total mismatch");
        softAssert.assertTrue(grandTotalText.contains("£" + expectedTotal), "Grand total mismatch");
        System.out.println("13. Price Math Verified: £" + unitPrice + " x " + actualQty + " = £" + expectedTotal);

        // 4. Order Note fill
        Locator orderNote = page.getByPlaceholder("Add a note to your order...");
        String noteText = "Please deliver between 10 AM and 6 PM. Call upon arrival.";
        softAssert.assertTrue(orderNote.isVisible(), "Order note not visible");
        orderNote.fill(noteText);
        softAssert.assertEquals(orderNote.inputValue(), noteText, "Order note value mismatch");
        System.out.println("14. Order Note Filled: " + noteText);

        // 5. Check Out button click
        Locator checkoutBtn = page.locator("#checkout");
        softAssert.assertTrue(checkoutBtn.isEnabled(), "Checkout button not enabled");
        checkoutBtn.click();
        System.out.println("15. Clicked Check Out button on Cart Page");

        // 6. Checkout (Delivery) page load check
        page.waitForURL(Pattern.compile(".*/checkouts/.*"));
        Locator deliveryHeading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Delivery"));
        deliveryHeading.waitFor(new Locator.WaitForOptions().setTimeout(15000));
        softAssert.assertTrue(deliveryHeading.isVisible(), "Delivery heading not visible");
        System.out.println("16. Navigated to Checkout Page: " + page.url());

        // --- STEP 5: Delivery Details, Payment (iFrames) & Pay Now ---

        // 1. Guest checkout-ஆ இருந்தா Contact Email fill பண்றோம்
        Locator contactEmail = page.getByPlaceholder("Email or mobile phone number")
                .or(page.getByPlaceholder("Email"));
        if (contactEmail.first().isVisible()) {
            contactEmail.first().fill("karthikeyanqa17@gmail.com");
            System.out.println("17. Contact Email Filled");
        }

        // 2. Delivery / Shipping Address Details
        Locator countryDropdown = page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Country/Region"));
        softAssert.assertTrue(countryDropdown.isVisible(), "Country dropdown not visible");
        countryDropdown.selectOption("IN");

        Locator pinCode = page.getByPlaceholder("PIN code");
        pinCode.waitFor(new Locator.WaitForOptions().setTimeout(15000));
        System.out.println("18. Selected Country: India (IN)");

        Locator firstName = page.getByPlaceholder("First name (optional)");
        softAssert.assertTrue(firstName.isVisible(), "First name not visible");
        firstName.fill("Karthik");

        Locator lastName = page.getByPlaceholder("Last name");
        softAssert.assertTrue(lastName.isVisible(), "Last name not visible");
        lastName.fill("Keyan");

        Locator address = page.getByPlaceholder("Address");
        address.waitFor(new Locator.WaitForOptions().setTimeout(10000));
        softAssert.assertTrue(address.isVisible(), "Address not visible");
        address.fill("123 Avinashi Road, Peelamedu");

        Locator city = page.getByPlaceholder("City");
        softAssert.assertTrue(city.isVisible(), "City not visible");
        city.fill("Coimbatore");

        Locator stateDropdown = page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("State"));
        softAssert.assertTrue(stateDropdown.isVisible(), "State dropdown not visible");
        stateDropdown.selectOption("TN");

        softAssert.assertTrue(pinCode.isVisible(), "PIN code not visible");
        pinCode.fill("641004");

        Locator phone = page.getByPlaceholder("Phone (optional)");
        softAssert.assertTrue(phone.isVisible(), "Phone not visible");
        phone.fill("9876543210");
        System.out.println("19. All Delivery Address Details Filled");

        // 3. Payment iFrames (frameLocator + pressSequentially)
        Locator payHeading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Pay with credit card"));
        payHeading.waitFor(new Locator.WaitForOptions().setTimeout(15000));
        softAssert.assertTrue(payHeading.isVisible(), "Pay with credit card heading not visible");

        Locator cardNumber = page.frameLocator("iframe[title='Card number']").getByRole(AriaRole.TEXTBOX);
        cardNumber.waitFor(new Locator.WaitForOptions().setTimeout(15000));
        cardNumber.click();
        cardNumber.pressSequentially("1", new Locator.PressSequentiallyOptions().setDelay(100));
        System.out.println("20. Card Number Typed (Test Card: 1)");

        Locator expiryDate = page.frameLocator("iframe[title='Expiration date (MM / YY)']").getByRole(AriaRole.TEXTBOX);
        softAssert.assertTrue(expiryDate.isVisible(), "Expiry date not visible");
        expiryDate.click();
        expiryDate.pressSequentially("1228", new Locator.PressSequentiallyOptions().setDelay(100));
        System.out.println("21. Expiry Date Typed (12/28)");

        Locator securityCode = page.frameLocator("iframe[title='Security code']").getByRole(AriaRole.TEXTBOX);
        softAssert.assertTrue(securityCode.isVisible(), "Security code not visible");
        securityCode.click();
        securityCode.pressSequentially("123", new Locator.PressSequentiallyOptions().setDelay(100));
        System.out.println("22. Security Code Typed (123)");

        Locator nameOnCard = page.frameLocator("iframe[title='Name on card']").getByRole(AriaRole.TEXTBOX);
        softAssert.assertTrue(nameOnCard.isVisible(), "Name on card not visible");
        nameOnCard.fill("Karthik Keyan");
        System.out.println("23. Name on Card Filled");

        // 4. Pay Now Button Click
        Locator payNowBtn = page.locator("#checkout-pay-button");
        payNowBtn.waitFor(new Locator.WaitForOptions().setTimeout(15000));
        softAssert.assertTrue(payNowBtn.isEnabled(), "Pay Now button not enabled");
        payNowBtn.click();
        System.out.println("24. Clicked Pay Now Button");

        // 5. Final Confirmation Check
        try {
            page.waitForURL(Pattern.compile(".*(thank_you|thank-you|orders).*"),
                    new Page.WaitForURLOptions().setTimeout(15000));
        } catch (Exception ignored) {
            // URL வரலைன்னா கீழே இருக்கிற softAssert அதை report பண்ணும்
        }
        page.waitForLoadState(LoadState.LOAD);
        softAssert.assertTrue(
                Pattern.compile("thank_you|thank-you|orders").matcher(page.url()).find(),
                "Expected confirmation URL, but got: " + page.url()
        );
        System.out.println("25. Final URL after Pay Now: " + page.url());

        softAssert.assertAll();
    }
}