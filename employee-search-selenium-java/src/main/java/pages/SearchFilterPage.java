package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitHelper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Business Page Object 2: SearchFilterPage
 * Encapsulates all search filters, dropdowns, Search, and Reset controls
 * in the OrangeHRM PIM -> Employee List filter panel.
 */
public class SearchFilterPage {

    private final WebDriver driver;
    private final WaitHelper wait;

    private final By filterContainer = By.cssSelector(".oxd-table-filter");
    private final By btnSearch = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private final By btnReset = By.xpath("//button[@type='reset' and normalize-space()='Reset']");
    private final By dropdownList = By.cssSelector(".oxd-select-dropdown");
    private final By loadingSpinner = By.cssSelector(".oxd-loading-spinner");

    public SearchFilterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitHelper(driver);
    }

    private By getInputByLabel(String label) {
        return By.xpath("//div[contains(@class,'oxd-table-filter')]//div[contains(@class,'oxd-input-group')][.//label[normalize-space()='" + label + "']]//input");
    }

    private By getDropdownTriggerByLabel(String label) {
        return By.xpath("//div[contains(@class,'oxd-table-filter')]//div[contains(@class,'oxd-input-group')][.//label[normalize-space()='" + label + "']]//div[contains(@class,'oxd-select-text')]");
    }

    public boolean isFilterPanelVisible() {
        return wait.waitForVisible(filterContainer).isDisplayed();
    }

    public void fillEmployeeName(String name) {
        WebElement input = wait.waitForVisible(getInputByLabel("Employee Name"));
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.clear();
        input.sendKeys(name);
    }

    public void fillEmployeeId(String id) {
        WebElement input = wait.waitForVisible(getInputByLabel("Employee Id"));
        input.clear();
        input.sendKeys(id);
    }

    public void fillSupervisorName(String name) {
        WebElement input = wait.waitForVisible(getInputByLabel("Supervisor Name"));
        input.clear();
        input.sendKeys(name);
    }

    public void selectDropdownOption(String label, String optionText) {
        By triggerLocator = getDropdownTriggerByLabel(label);
        wait.waitForClickable(triggerLocator).click();
        wait.waitForVisible(dropdownList);

        By optionLocator = By.xpath(
                "//div[contains(@class,'oxd-select-dropdown')]//div[contains(@class,'oxd-select-option')][normalize-space()='" + optionText + "']"
        );
        wait.waitForClickable(optionLocator).click();
        wait.waitForTextPresent(triggerLocator, optionText);
    }

    public void selectEmploymentStatus(String status) {
        selectDropdownOption("Employment Status", status);
    }

    public void selectInclude(String includeOption) {
        selectDropdownOption("Include", includeOption);
    }

    public void selectJobTitle(String jobTitle) {
        selectDropdownOption("Job Title", jobTitle);
    }

    public void selectSubUnit(String subUnit) {
        selectDropdownOption("Sub Unit", subUnit);
    }

    public void applyFilters(String employeeName, String employeeId, String employmentStatus, String jobTitle, String subUnit) {
        if (employeeName != null && !employeeName.isEmpty()) {
            fillEmployeeName(employeeName);
        }
        if (employeeId != null && !employeeId.isEmpty()) {
            fillEmployeeId(employeeId);
        }
        if (employmentStatus != null && !employmentStatus.isEmpty()) {
            selectEmploymentStatus(employmentStatus);
        }
        if (jobTitle != null && !jobTitle.isEmpty()) {
            selectJobTitle(jobTitle);
        }
        if (subUnit != null && !subUnit.isEmpty()) {
            selectSubUnit(subUnit);
        }
    }

    public void clickSearch() {
        wait.waitForClickable(btnSearch).click();
        wait.waitForSpinnerCycle(loadingSpinner);
    }

    public void clickReset() {
        wait.waitForClickable(btnReset).click();
        wait.waitForSpinnerCycle(loadingSpinner);
    }

    public Map<String, String> getFilterValues() {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("employeeName", wait.waitForVisible(getInputByLabel("Employee Name")).getAttribute("value"));
        values.put("employeeId", wait.waitForVisible(getInputByLabel("Employee Id")).getAttribute("value"));
        values.put("supervisorName", wait.waitForVisible(getInputByLabel("Supervisor Name")).getAttribute("value"));
        values.put("employmentStatus", wait.waitForVisible(getDropdownTriggerByLabel("Employment Status")).getText().trim());
        values.put("include", wait.waitForVisible(getDropdownTriggerByLabel("Include")).getText().trim());
        values.put("jobTitle", wait.waitForVisible(getDropdownTriggerByLabel("Job Title")).getText().trim());
        values.put("subUnit", wait.waitForVisible(getDropdownTriggerByLabel("Sub Unit")).getText().trim());
        return values;
    }
}
