package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Business Page Object 3: SearchResultPage
 * Encapsulates the OrangeHRM Employee List results table, records banner,
 * empty-state handling, and row parsing.
 */
public class SearchResultPage {

    private final WebDriver driver;
    private final WaitHelper wait;

    private final By table = By.cssSelector(".oxd-table");
    private final By tableRows = By.cssSelector(".oxd-table-body .oxd-table-row");
    private final By tableCells = By.cssSelector(".oxd-table-cell");
    private final By recordsFoundBanner = By.cssSelector(".orangehrm-horizontal-padding span.oxd-text");
    private final By loadingSpinner = By.cssSelector(".oxd-loading-spinner");

    public static class EmployeeRecord {
        private final String id;
        private final String firstMiddleName;
        private final String lastName;
        private final String jobTitle;
        private final String employmentStatus;
        private final String subUnit;
        private final String supervisor;

        public EmployeeRecord(String id, String firstMiddleName, String lastName,
                              String jobTitle, String employmentStatus, String subUnit, String supervisor) {
            this.id = id;
            this.firstMiddleName = firstMiddleName;
            this.lastName = lastName;
            this.jobTitle = jobTitle;
            this.employmentStatus = employmentStatus;
            this.subUnit = subUnit;
            this.supervisor = supervisor;
        }

        public String getId() { return id; }
        public String getFirstMiddleName() { return firstMiddleName; }
        public String getLastName() { return lastName; }
        public String getFullName() { return (firstMiddleName + " " + lastName).trim(); }
        public String getJobTitle() { return jobTitle; }
        public String getEmploymentStatus() { return employmentStatus; }
        public String getSubUnit() { return subUnit; }
        public String getSupervisor() { return supervisor; }
    }

    public SearchResultPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitHelper(driver);
    }

    public void waitForResultsLoaded() {
        wait.waitForInvisibility(loadingSpinner);
        wait.waitForVisible(recordsFoundBanner);
    }

    public boolean isTableVisible() {
        return wait.waitForVisible(table).isDisplayed();
    }

    public String getRecordsFoundText() {
        waitForResultsLoaded();
        return wait.waitForVisible(recordsFoundBanner).getText().trim();
    }

    public int getRowCount() {
        waitForResultsLoaded();
        return driver.findElements(tableRows).size();
    }

    public boolean isNoRecordsFound() {
        String banner = getRecordsFoundText();
        return banner.contains("No Records Found") && getRowCount() == 0;
    }

    public List<EmployeeRecord> getEmployeeRecords() {
        waitForResultsLoaded();
        List<WebElement> rows = driver.findElements(tableRows);
        List<EmployeeRecord> records = new ArrayList<>();

        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(tableCells);
            String id = cells.size() > 1 ? cells.get(1).getText().trim() : "";
            String firstMiddle = cells.size() > 2 ? cells.get(2).getText().trim() : "";
            String lastName = cells.size() > 3 ? cells.get(3).getText().trim() : "";
            String jobTitle = cells.size() > 4 ? cells.get(4).getText().trim() : "";
            String empStatus = cells.size() > 5 ? cells.get(5).getText().trim() : "";
            String subUnit = cells.size() > 6 ? cells.get(6).getText().trim() : "";
            String supervisor = cells.size() > 7 ? cells.get(7).getText().trim() : "";
            records.add(new EmployeeRecord(id, firstMiddle, lastName, jobTitle, empStatus, subUnit, supervisor));
        }
        return records;
    }

    public boolean hasRecordById(String employeeId) {
        return getEmployeeRecords().stream().anyMatch(r -> r.getId().equals(employeeId));
    }

    public boolean hasRecordByName(String name) {
        String target = name.toLowerCase();
        return getEmployeeRecords().stream()
                .anyMatch(r -> r.getFullName().toLowerCase().contains(target));
    }

    public EmployeeRecord getRecordById(String employeeId) {
        return getEmployeeRecords().stream()
                .filter(r -> r.getId().equals(employeeId))
                .findFirst()
                .orElse(null);
    }
}

