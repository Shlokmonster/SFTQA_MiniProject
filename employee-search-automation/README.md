# Employee Search Automation (OrangeHRM PIM)

Automated end-to-end test suite for **Problem Statement 1 – Employee Search Project** using **JavaScript**, **Node.js**, **Playwright Test**, and the **Page Object Model (POM)** design pattern against the live OrangeHRM demo application (`https://opensource-demo.orangehrmlive.com/`).

---

## Project Structure

```text
employee-search-automation/
├── pages/
│   ├── EmployeeSearchPage.js   # PIM navigation, page load verification & coordination
│   ├── SearchFilterPage.js     # Search filter inputs, dropdowns, Search & Reset actions
│   └── SearchResultPage.js     # Results table parsing, empty state & record validation
├── tests/
│   └── employee-search.spec.js # Functional & data-driven test suite (TC01–TC10)
├── data/
│   └── employees.js            # Externalized, verified test data for parameterized tests
├── utils/
│   ├── testHelpers.js          # Login helper, spinner wait & screenshot evidence utility
│   └── assertions.js           # Reusable domain assertions for search results & filters
├── screenshots/                # Execution evidence screenshots (TC01–TC10)
├── test-results/               # Playwright artifacts (failure screenshots/traces/videos)
├── playwright-report/          # Generated Playwright HTML report (index.html)
├── .env.example                # Environment variable template for credentials
├── .gitignore
├── playwright.config.js        # Playwright configuration (Chromium, timeouts, HTML reporter)
├── package.json
├── README.md
├── TEST_CASES.md
└── PROJECT_REPORT.md
```

---

## Prerequisites

- **Node.js** v18 or higher (verified on Node.js `v25.2.0`)
- **npm** (verified on npm `11.6.2`)
- Internet access to reach `https://opensource-demo.orangehrmlive.com/`

---

## Installation

1. Navigate to the project folder:
   ```bash
   cd employee-search-automation
   ```
2. Install npm dependencies:
   ```bash
   npm install
   ```
3. Install the Playwright Chromium browser:
   ```bash
   npx playwright install chromium
   ```
4. *(Optional)* Configure environment variables by copying `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
   > **Note:** If `.env` is not created, the suite defaults to the public OrangeHRM demo URL and credentials (`Admin` / `admin123`) so it works out of the box.

---

## Running the Tests

- **Run full suite (headless Chromium):**
  ```bash
  npm test
  ```
- **Run full suite (headed browser mode):**
  ```bash
  npm run test:headed
  ```
- **Run in Playwright debug mode:**
  ```bash
  npm run test:debug
  ```
- **Run a single test case (e.g., TC03):**
  ```bash
  npx playwright test -g "TC03"
  ```

---

## Viewing Test Reports & Evidence

- **Open the interactive HTML report:**
  ```bash
  npm run report
  ```
  Or open `playwright-report/index.html` directly in a browser.
- **View execution screenshots:**
  Check the `screenshots/` directory for PNG captures from `tc01-employee-list-navigation.png` through `tc10-employee-info-validation.png`.

