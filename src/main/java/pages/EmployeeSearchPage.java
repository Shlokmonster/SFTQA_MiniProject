package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.WaitHelper;

/**
 * Business Page Object 1: EmployeeSearchPage
 * Coordinates navigation to PIM -> Employee List, verifies page load,
 * and delegates filter/result operations to SearchFilterPage and SearchResultPage.
 */
public class EmployeeSearchPage {

    private final WebDriver driver;
    private final WaitHelper wait;
    private final NavigationBar navigationBar;
    private final SearchFilterPage filterPage;
    private final SearchResultPage resultPage;

    private final By employeeListTab = By.xpath("//a[normalize-space()='Employee List']");
    private final By pageHeading = By.xpath("//h5[normalize-space()='Employee Information']");

    public EmployeeSearchPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitHelper(driver);
        this.navigationBar = new NavigationBar(driver);
        this.filterPage = new SearchFilterPage(driver);
        this.resultPage = new SearchResultPage(driver);
    }

    public void openPIM() {
        navigationBar.openPIM();
    }

    public void openEmployeeList() {
        wait.waitForClickable(employeeListTab).click();
        wait.waitForUrlContains("/pim/viewEmployeeList");
    }

    public void navigateToEmployeeList() {
        openPIM();
        verifyPageLoaded();
    }

    public boolean verifyPageLoaded() {
        wait.waitForUrlContains("/pim/viewEmployeeList");
        boolean headingVisible = wait.waitForVisible(pageHeading).isDisplayed();
        boolean filterVisible = filterPage.isFilterPanelVisible();
        boolean tableVisible = resultPage.isTableVisible();
        resultPage.waitForResultsLoaded();
        return headingVisible && filterVisible && tableVisible;
    }

    public SearchFilterPage getFilters() {
        return filterPage;
    }

    public SearchResultPage getResults() {
        return resultPage;
    }

    public void searchEmployees(String employeeName, String employeeId, String employmentStatus, String jobTitle, String subUnit) {
        filterPage.applyFilters(employeeName, employeeId, employmentStatus, jobTitle, subUnit);
        filterPage.clickSearch();
        resultPage.waitForResultsLoaded();
    }

    public void resetSearch() {
        filterPage.clickReset();
        resultPage.waitForResultsLoaded();
    }
}

