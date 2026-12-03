# Employee Search Automation – Java, Selenium, TestNG & ExtentReports

Automated test suite for **Problem Statement 1 – Employee Search Project** against the live **OrangeHRM** demo application (`https://opensource-demo.orangehrmlive.com/`), built strictly following your assignment StarterKit (`BaseTest`, `LoginPage`, `NavigationBar`, `DriverFactory`, `ExtentManager`) and **Page Object Model (POM)** principles.

---

## Project Structure

```text
SFTQA_MiniProject/
├── .github/workflows/maven-ci.yml        # GitHub Actions CI workflow
├── pom.xml
├── testng.xml
├── src/
│   ├── main/java/
│   │   ├── base/
│   │   │   └── BaseTest.java            # StarterKit: setup, teardown & ExtentReports hooks
│   │   ├── pages/
│   │   │   ├── LoginPage.java           # StarterKit: Admin login
│   │   │   ├── NavigationBar.java       # StarterKit: Sidebar navigation
│   │   │   ├── EmployeeSearchPage.java  # Business Page Object 1
│   │   │   ├── SearchFilterPage.java    # Business Page Object 2
│   │   │   └── SearchResultPage.java    # Business Page Object 3
│   │   └── utils/
│   │       ├── DriverFactory.java       # ThreadLocal ChromeDriver (headless/headed)
│   │       ├── ExtentManager.java       # ExtentReports HTML configuration
│   │       └── WaitHelper.java          # Explicit WebDriverWait & Screenshot helper
│   └── test/java/
│       ├── data/
│       │   └── EmployeeDataProvider.java # TestNG @DataProvider datasets
│       └── tests/
│           └── EmployeeSearchTest.java   # TC01–TC10 TestNG test suite
├── screenshots/                          # Execution evidence screenshots (TC01–TC10)
├── reports/
│   └── ExtentReport.html                 # Generated ExtentReports HTML report
├── README.md
├── TEST_CASES.md
└── PROJECT_REPORT.md
```

---

## Prerequisites

- **Java JDK** 17 or higher (verified on Java `23.0.1` / `27`)
- **Apache Maven** 3.8+ (verified on Maven `3.9.16`)
- **Google Chrome** installed (Selenium Manager automatically resolves ChromeDriver)

---

## Running the Tests

1. Clone the repository and navigate to the project root:
   ```bash
   git clone https://github.com/Shlokmonster/SFTQA_MiniProject.git
   cd SFTQA_MiniProject
   ```
2. Run the full suite in **headless Chrome** (default):
   ```bash
   mvn test
   ```
3. Run the full suite in **headed Chrome** (visible browser window):
   ```bash
   mvn test -Dheadless=false
   ```
4. Run a single test method (e.g., `tc08_multipleFilterSearch`):
   ```bash
   mvn test -Dtest=EmployeeSearchTest#tc08_multipleFilterSearch
   ```

---

## Viewing Reports & Screenshots

- **Extent Report:** Open `reports/ExtentReport.html` in any browser.
- **TestNG Default Report:** Open `target/surefire-reports/index.html`.
- **Execution Screenshots:** Check `screenshots/` (`tc01_employee_list_navigation.png` through `tc10_employee_info_validation.png`).

