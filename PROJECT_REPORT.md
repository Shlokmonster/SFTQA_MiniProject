# Software Testing Mini Project Report

---

## 1. Project Title
**Automated Functional & Data-Driven Testing of OrangeHRM Employee Search Module using Playwright and Page Object Model (POM)**

---

## 2. Problem Statement
**Problem Statement 1 – Employee Search Project**  
Design and implement an automated end-to-end testing suite for the **PIM → Employee List** search module of the OrangeHRM web application. The project must follow **Page Object Model (POM)** principles with **exactly three business Page Objects** (`EmployeeSearchPage`, `SearchFilterPage`, and `SearchResultPage`), implement meaningful assertions, support data-driven testing, use explicit waits, and generate automated HTML test reports with execution screenshots.

---

## 3. Introduction
Software testing ensures that web applications behave as expected under valid, invalid, and combined user inputs. Manual regression testing of search and filter workflows is repetitive and error-prone. Browser test automation solves this by executing repeatable test scenarios against a live application and producing verifiable reports.

In this project, the **OrangeHRM** open-source HR management demo application is tested using **Playwright Test** and **JavaScript** on **Node.js**. The test architecture separates page locators and browser interactions from test logic using the Page Object Model.

---

## 4. Objective
- Automate navigation to the OrangeHRM **PIM → Employee List** module.
- Validate single-criterion searches (Employee Name, Employee ID, Job Title, Employment Status, Sub Unit).
- Validate negative/invalid search behavior (`No Records Found`).
- Validate multi-filter search combinations and the **Reset** filter functionality.
- Implement parameterized (data-driven) testing using externalized test data.
- Generate an interactive Playwright HTML report and capture execution screenshots.

---

## 5. Application Under Test (AUT)
- **Application:** OrangeHRM Live Demo
- **URL:** `https://opensource-demo.orangehrmlive.com/`
- **Module Tested:** PIM (Personnel Information Management) → Employee List (`/web/index.php/pim/viewEmployeeList`)
- **Demo Credentials:** Username `Admin`, Password `admin123` (configured via environment variables in `.env` with fallback defaults for easy execution).
- **Available Search Filters Inspected:**
  - `Employee Name` (autocomplete text input)
  - `Employee Id` (text input)
  - `Employment Status` (custom dropdown)
  - `Include` (custom dropdown; default: `Current Employees Only`)
  - `Supervisor Name` (autocomplete text input)
  - `Job Title` (custom dropdown)
  - `Sub Unit` (custom dropdown)

---

## 6. Technologies Used
- **Language:** JavaScript (Node.js `v25.2.0`)
- **Test Framework:** Playwright Test (`@playwright/test` `1.65.2`)
- **Browser Engine:** Chromium (Headless & Headed modes)
- **Environment Management:** `dotenv` (`18.0.10`)
- **Reporting:** Playwright Built-in HTML Reporter (`playwright-report/index.html`)
- **IDE / Tooling:** Visual Studio Code, npm (`11.6.2`)

---

## 7. Software and Hardware Requirements

### Software Requirements
- Operating System: macOS / Windows / Linux
- Node.js (v18+ recommended; tested on `v25.2.0`)
- npm (tested on `11.6.2`)
- Playwright Chromium browser (`npx playwright install chromium`)
- Code Editor: VS Code (recommended)

### Hardware Requirements
- Processor: Dual-core CPU or higher (Apple Silicon / Intel / AMD)
- RAM: Minimum 4 GB (8 GB recommended)
- Disk Space: ~500 MB free for `node_modules` and Chromium binary
- Network: Stable internet connection to access the live OrangeHRM demo

---

## 8. Testing Methodology
1. **Live UI Inspection:** Opened the live OrangeHRM demo in Chromium, inspected login fields, PIM navigation, filter labels, dropdown options, and table column structure before writing selectors.
2. **Modular POM Design:** Implemented three business Page Objects (`EmployeeSearchPage`, `SearchFilterPage`, `SearchResultPage`) and kept test assertions and data separate.
3. **Non-Destructive Read-Only Testing:** All tests only query and validate existing employee records without creating, modifying, or deleting any data.
4. **Data-Driven Execution:** Parameterized test cases iterate over arrays of verified inputs stored in `data/employees.js`.
5. **Execution & Debugging:** Executed tests against the live site, investigated transient public-demo data resets, updated test data to official seed records, and re-verified a 100% pass rate.

---

## 9. Page Object Model (POM) Architecture
The Page Object Model separates **what the test verifies** (in `tests/employee-search.spec.js`) from **how the browser interacts with the UI** (in `pages/`).

- **Benefits achieved:**
  - If an OrangeHRM selector changes, only the corresponding Page Object needs updating.
  - Reusable methods (`searchEmployees()`, `getEmployeeRecords()`, `clickReset()`) eliminate duplicate code across 21 test executions.
  - Test cases remain readable and focused on business behavior.

---

## 10. Explanation of the Three Page Objects

1. **`pages/EmployeeSearchPage.js`**
   - Coordinates the overall Employee List page.
   - Navigates to the PIM module (`openPIM()`, `openEmployeeList()`, `navigateToEmployeeList()`).
   - Verifies the page URL, heading (`Employee Information`), filter container, and results table (`verifyPageLoaded()`).
   - Exposes `this.filters` (`SearchFilterPage`) and `this.results` (`SearchResultPage`) and high-level workflows (`searchEmployees(criteria)`, `resetSearch()`).

2. **`pages/SearchFilterPage.js`**
   - Encapsulates all search form controls inside `.oxd-table-filter`.
   - Provides methods for text/autocomplete inputs (`fillEmployeeName`, `fillEmployeeId`, `fillSupervisorName`) and custom `.oxd-select` dropdowns (`selectEmploymentStatus`, `selectInclude`, `selectJobTitle`, `selectSubUnit`).
   - Supports multi-filter entry via `applyFilters(criteria)`, triggers `clickSearch()` / `clickReset()` while awaiting the `/api/v2/pim/employees` GET response, and reads back current field states via `getFilterValues()`.

3. **`pages/SearchResultPage.js`**
   - Encapsulates the `.oxd-table` results table and records-found banner.
   - Waits for loading spinners to detach (`waitForResultsLoaded()`).
   - Parses table rows into structured employee objects (`id`, `firstMiddleName`, `lastName`, `jobTitle`, `employmentStatus`, `subUnit`, `supervisor`) via `getEmployeeRecords()`.
   - Verifies matching records (`hasRecordById`, `hasRecordByName`, `getRecordById`) and empty states (`verifyNoRecordsFound`, `isNoRecordsFound`).

---

## 11. Test Case Descriptions
All 10 functional test scenarios (**TC01–TC10**) were implemented in `tests/employee-search.spec.js`, expanding to **21 total test executions** via data-driven parameterization:
- **TC01:** Employee List Navigation (1 test)
- **TC02:** Search by Employee Name (3 data-driven tests: `Peter`, `Russel`, `Rebecca`)
- **TC03:** Search by Employee ID (3 data-driven tests: `0007`, `0034`, `0042`)
- **TC04:** Invalid Employee Search (2 data-driven tests: nonexistent name & nonexistent ID)
- **TC05:** Search by Job Title (3 data-driven tests: `Chief Financial Officer`, `Software Engineer`, `QA Engineer`)
- **TC06:** Search by Employment Status (2 data-driven tests: `Full-Time Probation`, `Full-Time Permanent`)
- **TC07:** Search by Department / Sub Unit (3 data-driven tests: `Administration`, `Development`, `Quality Assurance`)
- **TC08:** Multiple Filter Search (2 data-driven multi-filter combinations)
- **TC09:** Reset Search (1 test verifying all fields return to default values)
- **TC10:** Employee Information Validation (1 test verifying all 6 displayed columns for ID `0007`)

---

## 12. Data-Driven Testing Approach
All test inputs and expected outputs are externalized in `data/employees.js`. Inside `tests/employee-search.spec.js`, `for...of` loops dynamically generate Playwright `test(...)` cases for each dataset entry. This allows adding new employee names, IDs, job titles, or filter combinations simply by editing `data/employees.js` without duplicating test logic.

---

## 13. Wait Strategies
No arbitrary fixed delays (`page.waitForTimeout()`) are used anywhere in the framework. Instead, the project uses:
- **Playwright Auto-Waiting:** Built-in actionability checks before clicking or filling elements.
- **Explicit Locator Waits:** `locator.waitFor({ state: 'visible' })` for login inputs, dropdown menus, and banners; `spinner.waitFor({ state: 'detached' })` for loading indicators.
- **Network Response Synchronization:** `page.waitForResponse(...)` on `/api/v2/pim/employees` inside `clickSearch()` and `clickReset()` to ensure table data is refreshed before assertions run.
- **URL Navigation Waits:** `page.waitForURL('**/pim/viewEmployeeList')` and `page.waitForURL('**/dashboard/**')`.

---

## 14. Assertions
Assertions are implemented using Playwright's `expect` API and reusable helpers in `utils/assertions.js`:
- **Web-First Assertions:** `toBeVisible()`, `toHaveURL()`, `toHaveText()`, `toHaveCount()`.
- **Domain Assertions:**
  - `assertMatchingRecordExists()` verifies non-empty results and presence of expected ID/name.
  - `assertAllRecordsSatisfyFilters()` verifies every returned row matches all applied filter criteria.
  - `assertFiltersResetToDefault()` verifies all 7 filter fields return to their exact default states.

---

## 15. Execution Procedure
1. Open terminal in `employee-search-automation/`.
2. Ensure dependencies are installed (`npm install` and `npx playwright install chromium`).
3. Run `npm test` (headless) or `npm run test:headed` (visible browser).
4. View the generated HTML report using `npm run report`.

---

## 16. Actual Test Results
Executed `npx playwright test` against `https://opensource-demo.orangehrmlive.com/` on Chromium:
- **Total Test Cases Executed:** 21
- **Passed:** 21
- **Failed:** 0
- **Skipped:** 0
- **Total Execution Duration:** 3.5 minutes

Detailed per-test-case results are documented in `TEST_CASES.md`.

---

## 17. Screenshots and Report Location
- **HTML Test Report:** `playwright-report/index.html` (open via `npm run report`)
- **Execution Evidence Screenshots:** `screenshots/`
  - `tc01-employee-list-navigation.png`
  - `tc02-search-by-name-peter.png`
  - `tc03-search-by-id-0007.png`
  - `tc04-invalid-employee-search.png`
  - `tc05-search-by-job-title.png`
  - `tc06-search-by-employment-status.png`
  - `tc07-search-by-sub-unit.png`
  - `tc08-multiple-filter-search.png`
  - `tc09-reset-search.png`
  - `tc10-employee-info-validation.png`
- **Failure Artifacts Directory:** `test-results/` (automatically captures failure screenshots, traces, and videos when a test fails).

---

## 18. Bugs or Limitations Encountered
1. **Public Demo Database Resets:** During initial execution, 4 tests failed because the public OrangeHRM demo periodically resets its database and removes records created by external demo users. Switching `data/employees.js` to OrangeHRM's official built-in seed employees (`0007`, `0034`, `0042`) resolved this and achieved 21/21 passes.
2. **Dynamic Dropdown Options:** Because the public demo allows anyone to add custom job titles or sub-units, the dropdown lists occasionally contain test entries from other users. The framework uses exact-match regexes in `SearchFilterPage.selectDropdownOption()` to reliably select the intended option.
3. **Single-Worker Execution:** Tests run sequentially (`workers: 1`) to avoid rate-limiting or session contention on the shared public demo server.

---

## 19. Conclusion
The Employee Search Automation project successfully automates all 10 required functional scenarios (21 total parameterized tests) for OrangeHRM's **PIM → Employee List** module using **JavaScript**, **Playwright**, and a clean **3-Page-Object POM architecture**. All 21 tests passed on the live application with zero failures, producing full HTML reporting and screenshot evidence.

---

## 20. Future Scope
- Integrate **GitHub Actions** CI/CD to run the suite on a schedule or pull request.
- Extend coverage to **Cross-Browser Testing** (Firefox and WebKit) in `playwright.config.js`.
- Add pagination traversal tests when more than 50 matching records are returned.
- Integrate `Supervisor Name` autocomplete selection tests once supervisor relationships are seeded in a dedicated test environment.

