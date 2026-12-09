# Sauce Demo Shopify — Playwright E2E Automation (Java + TestNG)

End-to-End (E2E) test automation framework built with **Playwright (Java), TestNG, Maven, and Allure** for the [Sauce Demo Shopify](https://sauce-demo.myshopify.com/) store, covering Data-Driven Account Registration and Catalog-to-Payment Checkout workflows.

## Key Features & Architecture
- **Maven Modular & Config-Driven Setup:** Centralized settings (`config.properties`) loaded via `ConfigReader` with `BaseTest` lifecycle management (`@BeforeMethod` / `@AfterMethod`).
- **Data-Driven Testing (`AccRegistrationTest`):** Parameterized user registration reading JSON test data (`users.json`) via **Google Gson**, Java `record` models, and TestNG `@DataProvider`.
- **End-to-End Checkout Flow (`SignInAndPurchaseTest`):**
  - Catalog navigation & **Sold Out** product filtering (`for` loop + `if/else`)
  - Network-synchronized Add-to-Cart loop (`page.waitForResponse` on `/cart/add`)
  - Cart scoping (`section#cart`), dynamic price verification (`Unit Price × Quantity = Total Price`), and order note validation
  - Shipping details & Shopify PCI payment `<iframe>` handling (`frameLocator` + `pressSequentially`)
- **Soft Assertions & Parallel Execution:** TestNG `SoftAssert` for multi-step validation and `testng.xml` configured for parallel class execution.

## Project Structure
```text
saucedemo-playwright/
├── src/test/
│   ├── java/com/saucedemo/
│   │   ├── base/BaseTest.java
│   │   ├── tests/
│   │   │   ├── AccRegistrationTest.java
│   │   │   └── SignInAndPurchaseTest.java
│   │   └── utils/ConfigReader.java
│   └── resources/
│       ├── config.properties
│       └── test-data/users.json
├── pom.xml
└── testng.xml
```

## Tech Stack
- **Language:** Java 21
- **Automation:** Playwright for Java
- **Test Runner:** TestNG
- **Build Tool:** Apache Maven
- **Data Parsing:** Google Gson
- **Reporting:** Allure Reports & TestNG Surefire Reports

## How to Run
```bash
# Run all tests
mvn clean test

# Run all tests in headless mode
mvn clean test -Dheadless=true

# View Allure report
allure serve allure-results
```