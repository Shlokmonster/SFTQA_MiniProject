# Viva Preparation Guide – Employee Search Automation Project

This guide covers all expected viva, technical, and conceptual questions for **Problem Statement 1 – Employee Search Project** using **Playwright**, **JavaScript**, and the **Page Object Model (POM)** against **OrangeHRM**.

---

## 1. 30-Second Project Pitch (If Asked: *"Explain your project"*)

> "My mini project automates **Problem Statement 1: Employee Search** on the **OrangeHRM** web application's **PIM → Employee List** module using **JavaScript**, **Node.js**, and **Playwright Test**.  
> I designed the framework using the **Page Object Model (POM)** with three business Page Objects—`EmployeeSearchPage`, `SearchFilterPage`, and `SearchResultPage`—along with externalized data-driven test data in `data/employees.js`, explicit wait strategies without hardcoded sleeps, reusable assertions, and an automated Playwright HTML report with screenshots. All 10 test scenarios (21 parameterized test runs) executed and passed on Chromium."

---

## 2. Software Testing Fundamentals (Viva Theory Questions)

### Q1. What is Software Testing, and why is automation needed?
**Answer:** Software testing is the process of verifying and validating that an application meets requirements and works without defects. Automation is needed for repetitive regression tests (like searching and filtering employee records) because it executes faster, eliminates human error, runs consistently, and produces repeatable reports.

### Q2. What is the difference between Verification and Validation?
**Answer:**
- **Verification** (*"Are we building the product right?"*): Static checking of documents, design, and code (e.g., reviewing requirements or `TEST_CASES.md`).
- **Validation** (*"Are we building the right product?"*): Dynamic execution of the software against real inputs (e.g., running `npx playwright test` against OrangeHRM and asserting the results table).

### Q3. What type of testing is your project performing?
**Answer:**
- **Black-Box Testing:** Tests are based on UI behavior and expected outputs without reading OrangeHRM's internal PHP/Vue source code.
- **Functional & End-to-End (E2E) Testing:** Simulates real user workflows from login → PIM navigation → search/filter → result verification.
- **Positive & Negative Testing:** Positive tests search valid employees (`0007`, `0034`, `0042`); negative tests search nonexistent values (`NonExistentEmployeeXYZ123`, `999999999`) to verify `No Records Found`.
- **Data-Driven Testing:** Runs the same test logic across multiple datasets from `data/employees.js`.

### Q4. What is the difference between Smoke, Sanity, and Regression Testing?
**Answer:**
- **Smoke Testing:** Quick check that core functionality works (e.g., `TC01` login + PIM navigation).
- **Sanity Testing:** Focused check after a minor fix (e.g., re-running `TC03` after updating employee ID data).
- **Regression Testing:** Running the full 21-test suite (`npm test`) to confirm existing search features still work.

### Q5. What is the difference between a Bug/Defect, Error, and Failure?
**Answer:**
- **Error:** A human mistake in code or configuration (e.g., wrong selector or outdated test data).
- **Defect / Bug:** A flaw in the application under test causing unexpected behavior.
- **Failure:** The observable mismatch between expected and actual output when a test runs.

---

## 3. Page Object Model (POM) & Architecture Questions

### Q6. What is the Page Object Model (POM)?
**Answer:** POM is a design pattern where each logical page or UI component is represented as a JavaScript class containing its locators and interaction methods. Test files (`tests/employee-search.spec.js`) only call high-level Page Object methods and perform assertions.

### Q7. Why did you use POM in this project?
**Answer:**
1. **Maintainability:** If an OrangeHRM CSS class or label changes, I update only one Page Object instead of all 21 tests.
2. **Reusability:** Methods like `searchEmployees(criteria)` and `getEmployeeRecords()` are reused across multiple tests.
3. **Readability:** Test cases read like plain English business steps.

### Q8. Explain the three business Page Objects in your project.
**Answer:**
1. **`pages/EmployeeSearchPage.js`**: The main coordinator Page Object. It handles opening PIM (`openPIM()`), opening the Employee List tab (`openEmployeeList()`), verifying the page URL/heading/table (`verifyPageLoaded()`), and exposing `this.filters` and `this.results`.
2. **`pages/SearchFilterPage.js`**: Encapsulates the `.oxd-table-filter` panel—`Employee Name`, `Employee Id`, `Supervisor Name`, `Employment Status`, `Include`, `Job Title`, `Sub Unit`, `Search`, and `Reset`. It also provides `applyFilters()` and `getFilterValues()`.
3. **`pages/SearchResultPage.js`**: Encapsulates `.oxd-table` and the records-found banner. It waits for loading spinners, parses table rows into structured objects (`getEmployeeRecords()`), checks record presence (`hasRecordById`, `hasRecordByName`), and verifies `No Records Found` (`verifyNoRecordsFound()`).

### Q9. Why didn't you create `LoginPage.js` or `NavigationBar.js` as separate Page Objects?
**Answer:** The project specification explicitly required **exactly three business Page Objects** (`EmployeeSearchPage`, `SearchFilterPage`, and `SearchResultPage`). Login is handled as a reusable setup helper (`loginAsAdmin()` in `utils/testHelpers.js`), and PIM navigation is part of `EmployeeSearchPage`.

### Q10. Why is `utils/assertions.js` separate from the Page Objects?
**Answer:** Following POM best practices, Page Objects return data or UI states, while test assertions live in test/assertion modules (`tests/employee-search.spec.js` and `utils/assertions.js`). This keeps Page Objects reusable for both positive and negative tests.

---

## 4. Playwright & JavaScript Questions

### Q11. Why did you choose Playwright with JavaScript instead of Selenium with Java?
**Answer:**
- Playwright supports modern JavaScript (`async/await`) natively and integrates with Node.js/npm.
- Playwright has built-in **auto-waiting** and **web-first assertions** (`expect(locator).toBeVisible()`), reducing flaky tests compared to manual Selenium `WebDriverWait`.
- Playwright includes its own **Test Runner** and **HTML Reporter** out of the box—no need for external TestNG or Extent Reports setup.
- Playwright automatically captures screenshots, traces, and videos on failure.

### Q12. Why are `async` and `await` used on almost every line?
**Answer:** Browser actions (navigating, clicking, typing, reading DOM text) are asynchronous operations over the browser protocol. `async/await` ensures each step completes in order before the next step runs.

### Q13. What wait strategies did you use? Did you use `waitForTimeout()`?
**Answer:** No—arbitrary fixed sleeps like `page.waitForTimeout()` are avoided because they either slow down tests unnecessarily or fail on slow networks. Instead, I used:
1. **Playwright Auto-Waiting:** Automatic visibility/enabled checks before `click()` and `fill()`.
2. **Explicit Locator Waits:** `waitFor({ state: 'visible' })` for inputs/dropdowns and `waitFor({ state: 'detached' })` for `.oxd-loading-spinner`.
3. **Network Response Synchronization:** `page.waitForResponse()` waiting for `GET /api/v2/pim/employees` in `clickSearch()` and `clickReset()`.
4. **URL Waits:** `page.waitForURL('**/pim/viewEmployeeList')`.

### Q14. Why do you wait for `/api/v2/pim/employees` in `clickSearch()`?
**Answer:** When you click **Search** in OrangeHRM, the UI triggers an asynchronous API request to fetch filtered employees. Without waiting for that API response and the spinner to disappear, the test might read the *old* table rows before the new search results render.

### Q15. What are Playwright web-first assertions?
**Answer:** Assertions like `expect(locator).toBeVisible()`, `expect(locator).toHaveText('No Records Found')`, and `expect(page).toHaveURL(...)` automatically retry until the condition is met or the `expect` timeout (`15000ms` in `playwright.config.js`) expires.

### Q16. What is the role of `test.beforeEach` in `employee-search.spec.js`?
**Answer:** `test.beforeEach` runs before every test case to log into OrangeHRM (`loginAsAdmin(page)`) and instantiate a fresh `EmployeeSearchPage(page)`. This guarantees test isolation—no test depends on the state left behind by a previous test.

### Q17. Explain the key settings in `playwright.config.js`.
**Answer:**
- `testDir: './tests'`: Points Playwright to the test suite.
- `workers: 1`: Runs tests sequentially so the public OrangeHRM demo server is not overloaded or rate-limited.
- `timeout: 60000` & `expect.timeout: 15000`: Gives enough time for live network responses.
- `screenshot: 'only-on-failure'`, `trace: 'retain-on-failure'`, `video: 'retain-on-failure'`: Saves debugging evidence automatically if any test fails.
- `reporter: [['list'], ['html', { outputFolder: 'playwright-report', open: 'never' }]]`: Prints live terminal progress and generates `playwright-report/index.html`.

---

## 5. OrangeHRM Implementation & Debugging Questions

### Q18. How did you handle OrangeHRM's dropdowns (Job Title, Employment Status, Sub Unit)?
**Answer:** OrangeHRM uses custom Vue/OXD `<div class="oxd-select-text">` elements instead of native HTML `<select>` tags, so Playwright's `selectOption()` does not work. In `SearchFilterPage.selectDropdownOption()`, the test clicks the `.oxd-select-text` trigger, waits for `.oxd-select-dropdown` to become visible, matches the exact option text with a regex, clicks it, and asserts the selected text updated.

### Q19. Why did you use `new RegExp('^' + escapedText + '$')` when selecting dropdown options?
**Answer:** To ensure **exact matching**. For example, if a dropdown has both `Sales` and `Sales & Marketing`, a partial `hasText: 'Sales'` match could click the wrong option or trigger a strict-mode violation. Anchoring with `^...$` guarantees an exact match.

### Q20. What challenges or bugs did you encounter during execution, and how did you solve them?
**Answer:** During the first test run, 4 tests failed because the public OrangeHRM demo periodically resets its database and deletes records created by external users (such as `Mariana Alves Duarte` / `F34-150103`). I investigated the live API/UI, identified OrangeHRM's official built-in seed employees (`0007` Peter Mac Anderson, `0034` Russel Hamilton, `0042` Rebecca Harmony), updated `data/employees.js` to use those persistent seed records, and re-ran the suite—achieving **21/21 passed**.

### Q21. Why did you not write tests for Add, Edit, or Delete Employee?
**Answer:** Problem Statement 1 focuses specifically on **Employee Search**, and modifying or deleting records on a shared public demo would be destructive and could break other tests. All tests in this suite are strictly read-only.

### Q22. What if the Supervisor Name filter or Include dropdown needs testing?
**Answer:** `SearchFilterPage` already implements `fillSupervisorName(name)` and `selectInclude(includeOption)` so they are ready for use. In the current public demo seed data, `Current Employees Only` is the default and supervisor links vary, so the core 10 test cases focus on the populated fields.

---

## 6. Data-Driven Testing, Security & Reporting Questions

### Q23. How does Data-Driven Testing work in your project?
**Answer:** All test inputs and expected outputs are stored in `data/employees.js` as arrays of objects (e.g., `validEmployeeNames`, `validEmployeeIds`, `invalidSearchTerms`, `jobTitleFilters`, `subUnitFilters`, `multiFilterCombinations`). Inside `tests/employee-search.spec.js`, `for...of` loops dynamically register a separate Playwright `test(...)` for each data item.

### Q24. How are credentials managed securely?
**Answer:** Credentials are read from environment variables (`ORANGEHRM_URL`, `ORANGEHRM_USERNAME`, `ORANGEHRM_PASSWORD`) via `dotenv` in `utils/testHelpers.js`. A template is provided in `.env.example`, and `.env` is excluded from Git via `.gitignore` so secrets are never committed. Default fallback values are included only because `Admin`/`admin123` are the public OrangeHRM demo credentials.

### Q25. Where are your test reports and screenshots stored?
**Answer:**
- **HTML Report:** `playwright-report/index.html` (opened via `npm run report`)
- **Execution Evidence Screenshots:** `screenshots/tc01-*.png` through `screenshots/tc10-*.png`
- **Failure Artifacts:** `test-results/` (generated automatically on any failure)

### Q26. What are the limitations and future scope of this project?
**Answer:**
- **Limitations:** Dependent on internet access and the availability/state of the shared public OrangeHRM demo; runs sequentially (`workers: 1`) to avoid server rate limits.
- **Future Scope:** Add cross-browser testing (Firefox, WebKit), CI/CD integration with GitHub Actions, and pagination traversal tests for datasets exceeding 50 rows.

---

## 7. Quick Live Demo Commands for Evaluation

Run these in `employee-search-automation/` during your evaluation:

```bash
# 1. Run a single test in headed mode (visible browser) for quick live demo
npx playwright test -g "TC08" --headed

# 2. Run the full 21-test suite
npm test

# 3. Open the HTML test report
npm run report
```

