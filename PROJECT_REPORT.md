# Software Testing Mini Project Report (Java + Selenium + TestNG)

---

## 1. Project Title
**Automated Functional & Data-Driven Testing of OrangeHRM Employee Search Module using Java, Selenium WebDriver, TestNG, ExtentReports, and Page Object Model (POM)**

---

## 2. Problem Statement
**Problem Statement 1 – Employee Search Project**  
Automate the **PIM → Employee List** search module of OrangeHRM using the provided StarterKit (`BaseTest`, `LoginPage`, `NavigationBar`, `DriverFactory`, `ExtentManager`) and **exactly three business Page Objects**: `EmployeeSearchPage`, `SearchFilterPage`, and `SearchResultPage`, with **TestNG**, **@DataProvider**, **ExtentReports**, **Explicit Waits**, and meaningful **assertions**.

---

## 3. Technologies Used
- **Language:** Java (compiled with target `17` on JDK `23.0.1`)
- **Build Tool:** Apache Maven `3.9.16`
- **Browser Automation:** Selenium WebDriver `4.28.1` (ChromeDriver via Selenium Manager)
- **Test Framework:** TestNG `7.10.2` (`@Test`, `@DataProvider`, `Assert`)
- **Reporting:** ExtentReports `5.1.2` (`ExtentSparkReporter` → `reports/ExtentReport.html`)

---

## 4. Architecture & Page Objects

### StarterKit Framework Classes
- `base.BaseTest`: Initializes `ExtentReports` (`@BeforeSuite`), launches Chrome and logs in as Admin (`@BeforeMethod`), captures failure screenshots and logs status (`@AfterMethod`), and flushes the report (`@AfterSuite`).
- `pages.LoginPage`: Handles Admin login (`Admin` / `admin123` or environment variables).
- `pages.NavigationBar`: Handles sidebar navigation (`openPIM()`, etc.).
- `utils.DriverFactory`: `ThreadLocal<WebDriver>` ChromeDriver factory supporting headless (`-Dheadless=true`) and headed (`-Dheadless=false`) runs.
- `utils.ExtentManager`: Configures `reports/ExtentReport.html`.
- `utils.WaitHelper`: Explicit `WebDriverWait` helpers (`waitForVisible`, `waitForClickable`, `waitForSpinnerCycle`, `captureScreenshot`).

### Three Business Page Objects
1. `pages.EmployeeSearchPage`: Coordinates PIM → Employee List navigation, verifies page load, and delegates search/reset workflows.
2. `pages.SearchFilterPage`: Encapsulates all `.oxd-table-filter` inputs, custom `.oxd-select` dropdowns, `Search` and `Reset` buttons, and field state inspection.
3. `pages.SearchResultPage`: Parses `.oxd-table-body .oxd-table-row` into `EmployeeRecord` objects, checks `No Records Found`, and supports ID/name lookups.

---

## 5. Actual Execution Results
Executed `mvn test` against `https://opensource-demo.orangehrmlive.com/`:
- **Tests Run:** 21
- **Passed:** 21
- **Failures:** 0
- **Errors:** 0
- **Skipped:** 0
- **Build Status:** `BUILD SUCCESS`
- **HTML Report:** `reports/ExtentReport.html`
- **Screenshots:** `screenshots/tc01_*.png` through `screenshots/tc10_*.png`

