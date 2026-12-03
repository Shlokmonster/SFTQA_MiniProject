# Project Summary & Explanation Report (`report.md`)

**Project:** Problem Statement 1 – Employee Search Project  
**Tech Stack:** Java 17, Selenium WebDriver `4.28.1`, TestNG `7.10.2`, ExtentReports `5.1.2`, Apache Maven `3.9.16`  
**Application Under Test:** OrangeHRM Demo (`https://opensource-demo.orangehrmlive.com/`) – **PIM → Employee List**  
**Execution Status:** **21 / 21 Tests Passed** (`0` Failures, `0` Errors, `0` Skipped) – `BUILD SUCCESS`

---

## 1. Common Guidelines Checklist (Verified)

| Guideline | How It Is Implemented | File(s) |
| :--- | :--- | :--- |
| **1. Use provided framework (`BaseTest`, `LoginPage`, `NavigationBar`)** | Implemented the exact StarterKit structure with `@BeforeSuite`, `@BeforeMethod`, `@AfterMethod`, `@AfterSuite`, Admin login, and sidebar navigation. | `src/main/java/base/BaseTest.java`, `src/main/java/pages/LoginPage.java`, `src/main/java/pages/NavigationBar.java`, `src/main/java/utils/DriverFactory.java`, `src/main/java/utils/ExtentManager.java` |
| **2. Create exactly 3 business page objects** | Created **only** the 3 required business Page Objects for Employee Search. | `src/main/java/pages/EmployeeSearchPage.java`, `src/main/java/pages/SearchFilterPage.java`, `src/main/java/pages/SearchResultPage.java` |
| **3. Use TestNG** | All tests use `@Test`, `testng.xml`, and `maven-surefire-plugin`. | `testng.xml`, `src/test/java/tests/EmployeeSearchTest.java` |
| **4. Use DataProvider** | Parameterized tests using 7 `@DataProvider` methods for employee names, IDs, invalid inputs, job titles, statuses, sub-units, and multi-filter combinations. | `src/test/java/data/EmployeeDataProvider.java` |
| **5. Use Extent Reports** | Generates a full interactive HTML report with pass/fail status, system info, and failure screenshot attachments. | `src/main/java/utils/ExtentManager.java`, `reports/ExtentReport.html` |
| **6. Use Explicit Waits** | Zero `Thread.sleep()` calls. Uses `WebDriverWait` and `ExpectedConditions` (`visibilityOfElementLocated`, `elementToBeClickable`, `invisibilityOfElementLocated`, `urlContains`, `textToBePresentInElementLocated`). | `src/main/java/utils/WaitHelper.java` |
| **7. Include meaningful assertions** | Uses TestNG `Assert.assertTrue`, `Assert.assertEquals`, and `Assert.assertNotNull` to validate row counts, IDs, full names, job titles, statuses, sub-units, reset defaults, and `"No Records Found"`. | `src/test/java/tests/EmployeeSearchTest.java` |
| **8. Follow POM principles** | Locators and Selenium interactions stay inside `pages/`; test data stays in `data/`; test logic and assertions stay in `tests/`. | `pages/`, `data/`, `tests/` |

---

## 2. What Was Done in This Project (Easy Explanation for Your Teacher)

1. **Maven & Dependency Setup (`pom.xml`, `testng.xml`):**  
   Configured Selenium Java (`4.28.1` with built-in Selenium Manager for automatic ChromeDriver setup), TestNG (`7.10.2`), and ExtentReports (`5.1.2`), wired together via `maven-surefire-plugin` and `testng.xml`.

2. **StarterKit Framework (`base/`, `utils/`, `LoginPage`, `NavigationBar`):**
   - `DriverFactory` creates a `ThreadLocal<WebDriver>` Chrome instance (supports both headless `mvn test` and visible browser `mvn test -Dheadless=false`).
   - `BaseTest` logs into OrangeHRM as `Admin` before every test method, attaches ExtentReports logging, captures a screenshot automatically if any test fails, and quits Chrome cleanly after each test.
   - `WaitHelper` centralizes all explicit `WebDriverWait` logic, including `waitForSpinnerCycle()` to handle OrangeHRM's loading spinner after clicking Search or Reset.

3. **Three Business Page Objects (`pages/`):**
   - **`EmployeeSearchPage`**: Navigates to PIM → Employee List, verifies the page heading, filter panel, and results table loaded, and coordinates `SearchFilterPage` and `SearchResultPage`.
   - **`SearchFilterPage`**: Handles `Employee Name`, `Employee Id`, `Supervisor Name`, custom `.oxd-select` dropdowns (`Employment Status`, `Include`, `Job Title`, `Sub Unit`), `Search`, `Reset`, and reading back current filter values.
   - **`SearchResultPage`**: Parses the results table into `EmployeeRecord` objects (`id`, `firstMiddleName`, `lastName`, `jobTitle`, `employmentStatus`, `subUnit`, `supervisor`), checks record presence, and validates `"No Records Found"`.

4. **10 Functional Test Cases / 21 Data-Driven Runs (`EmployeeSearchTest.java` & `EmployeeDataProvider.java`):**
   - `TC01`: Employee List Navigation (1 run)
   - `TC02`: Search by Employee Name – `Peter`, `Russel`, `Rebecca` (3 runs)
   - `TC03`: Search by Employee ID – `0007`, `0034`, `0042` (3 runs)
   - `TC04`: Invalid Employee Search – nonexistent name & ID (2 runs)
   - `TC05`: Search by Job Title – `Chief Financial Officer`, `Software Engineer`, `QA Engineer` (3 runs)
   - `TC06`: Search by Employment Status – `Full-Time Probation`, `Full-Time Permanent` (2 runs)
   - `TC07`: Search by Department / Sub Unit – `Administration`, `Development`, `Quality Assurance` (3 runs)
   - `TC08`: Multiple Filter Search – 2 combined filter sets (2 runs)
   - `TC09`: Reset Search – verifies all 7 fields return to default values (1 run)
   - `TC10`: Employee Information Validation – verifies all 6 displayed columns for `0007` (1 run)

5. **Execution & Evidence:**
   - Executed `mvn test`: **21 tests run, 0 failures, 0 errors, 0 skipped** (`BUILD SUCCESS`).
   - Generated HTML report: `reports/ExtentReport.html`.
   - Saved 10 PNG screenshots in `screenshots/` (`tc01_employee_list_navigation.png` to `tc10_employee_info_validation.png`).

---

## 3. Pre-Push Readiness Checklist

- `.gitignore` is configured to exclude `target/`, `test-output/`, `*.log`, and `.DS_Store`.
- All Java source files, `pom.xml`, `testng.xml`, `reports/ExtentReport.html`, `screenshots/`, and documentation (`README.md`, `TEST_CASES.md`, `PROJECT_REPORT.md`, `report.md`) are in place and verified.
- No tests were skipped or mocked; all 21 runs passed against the live OrangeHRM demo.

