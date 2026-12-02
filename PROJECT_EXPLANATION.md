# Complete Project Explanation – Employee Search Automation

This document provides a clear, end-to-end technical walkthrough of every file, class, method, and design decision in the **Employee Search Automation** project (`employee-search-automation/`).

---

## 1. Big Picture: How the Project Works

When you run `npm test`, **Playwright Test** reads `playwright.config.js`, launches a **Chromium** browser, and executes `tests/employee-search.spec.js`.

For each of the **21 test runs** (covering **TC01–TC10**):
1. **`test.beforeEach`** calls `loginAsAdmin(page)` (from `utils/testHelpers.js`) to open `https://opensource-demo.orangehrmlive.com/`, sign in with `Admin` / `admin123`, and wait until the Dashboard loads.
2. It creates an instance of **`EmployeeSearchPage(page)`**, which internally creates **`SearchFilterPage(page)`** and **`SearchResultPage(page)`**.
3. The test navigates to **PIM → Employee List**, applies one or more filters (using data from `data/employees.js`), clicks **Search** or **Reset**, waits for the API response and loading spinner, and reads the table rows.
4. Reusable assertions in `utils/assertions.js` and Playwright's `expect()` verify the results.
5. Key tests save PNG evidence into `screenshots/`, and Playwright generates the interactive report at `playwright-report/index.html`.

---

## 2. File-by-File Breakdown

### A. Configuration & Environment

#### 1. `package.json`
Defines project metadata, dependencies, and npm scripts:
- `"test": "playwright test"` — Runs all tests in headless Chromium.
- `"test:headed": "playwright test --headed"` — Opens a visible Chromium window so you can watch the automation.
- `"test:debug": "playwright test --debug"` — Launches Playwright Inspector for step-by-step debugging.
- `"report": "playwright show-report"` — Serves and opens `playwright-report/index.html`.
- `devDependencies`: `@playwright/test` (`^1.65.2`) and `dotenv` (`^18.0.10`).

#### 2. `playwright.config.js`
Controls how Playwright runs the suite:
- `testDir: './tests'` — Looks for test files in `tests/`.
- `workers: 1` & `fullyParallel: false` — Runs tests one at a time so the public OrangeHRM demo server is not overloaded or rate-limited.
- `timeout: 60000` — Each test has up to 60 seconds to complete.
- `expect: { timeout: 15000 }` — Web-first assertions wait up to 15 seconds before failing.
- `reporter`: Outputs both live terminal progress (`list`) and an HTML report (`html` in `playwright-report/`).
- `use`: Sets `baseURL` from `process.env.ORANGEHRM_URL`, viewport `1280x800`, `screenshot: 'only-on-failure'`, `trace: 'retain-on-failure'`, and `video: 'retain-on-failure'`.
- `projects`: Configured for `chromium` (`Desktop Chrome`).

#### 3. `.env.example` & `.gitignore`
- `.env.example` documents `ORANGEHRM_URL`, `ORANGEHRM_USERNAME`, and `ORANGEHRM_PASSWORD`.
- `.gitignore` excludes `node_modules/`, `test-results/`, `playwright-report/`, `.env`, and `*.log` from Git so secrets and generated artifacts are not committed.

---

### B. The Three Business Page Objects (`pages/`)

The assignment requires **exactly three business Page Objects** following Page Object Model (POM) principles:

#### 1. `pages/EmployeeSearchPage.js` (Coordinator Page Object)
Represents the **PIM → Employee List** page as a whole and coordinates the filter and result components.
- **Locators:**
  - `pimMenuLink`: `page.getByRole('link', { name: 'PIM' })`
  - `employeeListTab`: `page.getByRole('link', { name: 'Employee List' })`
  - `pageHeading`: `page.getByRole('heading', { name: 'Employee Information' })`
  - `this.filters = new SearchFilterPage(page)`
  - `this.results = new SearchResultPage(page)`
- **Key Methods:**
  - `openPIM()` — Clicks **PIM** in the sidebar and waits for `**/pim/viewEmployeeList`.
  - `openEmployeeList()` — Clicks the **Employee List** tab in the PIM topbar.
  - `navigateToEmployeeList()` — Calls `openPIM()` followed by `verifyPageLoaded()`.
  - `verifyPageLoaded()` — Asserts the URL matches `/pim/viewEmployeeList`, the heading, filter panel, and results table are visible, and waits for initial results to finish loading.
  - `searchEmployees(criteria)` — Applies filters via `this.filters.applyFilters(criteria)`, clicks Search via `this.filters.clickSearch()`, and waits for results via `this.results.waitForResultsLoaded()`.
  - `resetSearch()` — Clicks Reset via `this.filters.clickReset()` and waits for the refreshed table.

#### 2. `pages/SearchFilterPage.js` (Filter Panel Page Object)
Encapsulates all controls inside `.oxd-table-filter`.
- **How it locates fields cleanly:**  
  `getFilterGroup(labelText)` finds the `.oxd-input-group` whose `<label>` exactly matches `labelText` (e.g., `Employee Name`, `Employee Id`, `Job Title`, `Employment Status`, `Sub Unit`, `Include`, `Supervisor Name`). This avoids brittle CSS/XPath indexes.
- **Input Methods:**
  - `fillEmployeeName(name)`
  - `fillEmployeeId(id)`
  - `fillSupervisorName(name)`
- **Custom Dropdown Handling (`selectDropdownOption(labelText, optionText)`):**  
  OrangeHRM uses custom `.oxd-select-text` elements rather than native `<select>` tags. This method:
  1. Clicks `.oxd-select-text` inside the matching filter group.
  2. Waits for `.oxd-select-dropdown` to become visible.
  3. Matches the exact option text using an anchored regex (`^...$`) so partial matches (e.g. `Sales` vs `Sales & Marketing`) never collide.
  4. Clicks the option and asserts the trigger text updated.
  5. Wrapped by `selectEmploymentStatus()`, `selectInclude()`, `selectJobTitle()`, and `selectSubUnit()`.
- **Multi-Filter & Action Methods:**
  - `applyFilters(criteria)` — Accepts an object with any combination of filter keys and fills/selects each provided field.
  - `clickSearch()` / `clickReset()` — Registers `page.waitForResponse(...)` for `GET /api/v2/pim/employees` *before* clicking the button, ensuring the test waits for the real backend search/reset response to complete.
  - `getFilterValues()` — Reads back the current value of all 7 filter fields (used by `TC09` to verify Reset).

#### 3. `pages/SearchResultPage.js` (Results Table Page Object)
Encapsulates `.oxd-table`, `.oxd-table-body .oxd-table-row`, and the records-found banner.
- **Key Methods:**
  - `waitForResultsLoaded()` — Calls `waitForSpinnerToDisappear(page)` and waits for the records banner (`.orangehrm-horizontal-padding span.oxd-text`) to become visible.
  - `getRecordsFoundText()` — Returns banner text such as `"(1) Record Found"` or `"No Records Found"`.
  - `getRowCount()` — Returns the number of visible table rows.
  - `isNoRecordsFound()` — Returns `true` when the banner says `"No Records Found"` and row count is `0`.
  - `getEmployeeRecords()` — Uses `rows.evaluateAll(...)` to extract every row's cells into clean objects:
    `{ id, firstMiddleName, lastName, jobTitle, employmentStatus, subUnit, supervisor }`.
  - `hasRecordById(id)`, `hasRecordByName(name)`, `getRecordById(id)` — Helper lookup methods for assertions.
  - `verifyResultsPresent()` / `verifyNoRecordsFound()` — Web-first assertions for non-empty and empty states.

---

### C. Test Data & Utilities

#### 1. `data/employees.js`
Stores all test datasets separately from test logic:
- `validEmployeeNames`: `Peter` (`0007`), `Russel` (`0034`), `Rebecca` (`0042`)
- `validEmployeeIds`: `0007`, `0034`, `0042` with expected names, job titles, statuses, and sub-units
- `invalidSearchTerms`: `NonExistentEmployeeXYZ123` (name) and `999999999` (id)
- `jobTitleFilters`: `Chief Financial Officer`, `Software Engineer`, `QA Engineer`
- `employmentStatusFilters`: `Full-Time Probation`, `Full-Time Permanent`
- `subUnitFilters`: `Administration`, `Development`, `Quality Assurance`
- `multiFilterCombinations`: 2 combined filter sets (`0007` and `0042`)
- `resetSampleInput`: Sample values used to fill filters before clicking Reset in `TC09`
- `detailedValidationEmployee`: Full expected record for `0007` used in `TC10`

#### 2. `utils/testHelpers.js`
- `getCredentials()` — Reads `ORANGEHRM_URL`, `ORANGEHRM_USERNAME`, `ORANGEHRM_PASSWORD` from `process.env` with public demo defaults.
- `loginAsAdmin(page)` — Navigates to OrangeHRM, fills `input[name="username"]` and `input[name="password"]`, clicks `Login`, and waits for `**/dashboard/**`.
- `waitForSpinnerToDisappear(page)` — Waits for `.oxd-loading-spinner` to detach from the DOM.
- `captureEvidence(page, filenameWithoutExt)` — Saves a PNG screenshot to `screenshots/`.

#### 3. `utils/assertions.js`
- `assertMatchingRecordExists(records, expected)` — Verifies at least 1 row was returned and matches the expected ID and/or name.
- `assertAllRecordsSatisfyFilters(records, criteria)` — Loops over *every* returned row and verifies it matches every applied filter (`employeeId`, `employeeName`, `jobTitle`, `employmentStatus`, `subUnit`).
- `assertFiltersResetToDefault(values)` — Verifies text inputs are `""`, dropdowns are `"-- Select --"`, and `Include` is `"Current Employees Only"`.

---

### D. The Test Suite (`tests/employee-search.spec.js`)

Implements all 10 scenarios (**21 total test runs**):
- **TC01:** Navigates from Dashboard → PIM → Employee List and verifies table load.
- **TC02 (Data-Driven ×3):** Searches by Employee Name (`Peter`, `Russel`, `Rebecca`).
- **TC03 (Data-Driven ×3):** Searches by Employee ID (`0007`, `0034`, `0042`) and verifies exact single-row match.
- **TC04 (Data-Driven ×2):** Searches invalid name and invalid ID; asserts `No Records Found` and `0` rows.
- **TC05 (Data-Driven ×3):** Filters by Job Title and verifies every returned row matches.
- **TC06 (Data-Driven ×2):** Filters by Employment Status and verifies every returned row matches.
- **TC07 (Data-Driven ×3):** Filters by Sub Unit and verifies every returned row matches.
- **TC08 (Data-Driven ×2):** Combines multiple filters and verifies all returned rows satisfy every criterion.
- **TC09:** Fills 5 filter fields, clicks Reset, and verifies all 7 fields return to default values.
- **TC10:** Searches ID `0007` and validates all 6 displayed employee fields.

---

### E. Documentation & Reports

- `README.md` — Installation, configuration, and execution commands.
- `TEST_CASES.md` — Tabular test case matrix with preconditions, steps, expected/actual results, and Pass status (`21/21 Passed`).
- `PROJECT_REPORT.md` — Complete 20-section college submission report.
- `VIVA_GUIDE.md` — Comprehensive Q&A for viva defense.
- `playwright-report/index.html` — Interactive Playwright HTML execution report.
- `screenshots/` — 10 PNG evidence screenshots (`tc01`–`tc10`).

