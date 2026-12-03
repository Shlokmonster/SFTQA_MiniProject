package tests;

import base.BaseTest;
import com.aventstack.extentreports.Status;
import data.EmployeeDataProvider;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.EmployeeSearchPage;
import pages.SearchResultPage.EmployeeRecord;
import utils.WaitHelper;

import java.util.List;
import java.util.Map;

/**
 * Problem Statement 1: Employee Search Project
 * Implements TC01 - TC10 using TestNG, DataProviders, ExtentReports, and POM.
 */
public class EmployeeSearchTest extends BaseTest {

    @Test(priority = 1, description = "TC01: Navigate to PIM -> Employee List and verify page load")
    public void tc01_employeeListNavigation() {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.openPIM();
        employeeSearchPage.openEmployeeList();

        Assert.assertTrue(employeeSearchPage.verifyPageLoaded(), "Employee List page did not load properly");
        Assert.assertTrue(employeeSearchPage.getResults().getRowCount() > 0, "Expected employee rows on initial load");

        WaitHelper.captureScreenshot(driver, "tc01_employee_list_navigation");
        test.log(Status.PASS, "Navigated to PIM -> Employee List and verified table loaded");
    }

    @Test(priority = 2, dataProvider = "validEmployeeNames", dataProviderClass = EmployeeDataProvider.class,
            description = "TC02: Search by Employee Name (Data-Driven)")
    public void tc02_searchByEmployeeName(String searchTerm, String expectedId, String expectedFirstMiddle, String expectedLast) {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.navigateToEmployeeList();
        employeeSearchPage.searchEmployees(searchTerm, null, null, null, null);

        List<EmployeeRecord> records = employeeSearchPage.getResults().getEmployeeRecords();
        Assert.assertTrue(records.size() > 0, "Expected matching records for name: " + searchTerm);
        Assert.assertTrue(employeeSearchPage.getResults().hasRecordById(expectedId),
                "Expected employee ID " + expectedId + " in results");
        for (EmployeeRecord r : records) {
            Assert.assertTrue(r.getFullName().toLowerCase().contains(searchTerm.toLowerCase()),
                    "Record name '" + r.getFullName() + "' does not contain '" + searchTerm + "'");
        }

        if ("0007".equals(expectedId)) {
            WaitHelper.captureScreenshot(driver, "tc02_search_by_name_peter");
        }
        test.log(Status.PASS, "Verified Employee Name search for: " + searchTerm);
    }

    @Test(priority = 3, dataProvider = "validEmployeeIds", dataProviderClass = EmployeeDataProvider.class,
            description = "TC03: Search by Employee ID (Data-Driven)")
    public void tc03_searchByEmployeeId(String employeeId, String expectedFirstMiddle, String expectedLast) {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.navigateToEmployeeList();
        employeeSearchPage.searchEmployees(null, employeeId, null, null, null);

        List<EmployeeRecord> records = employeeSearchPage.getResults().getEmployeeRecords();
        Assert.assertEquals(records.size(), 1, "Expected exactly 1 employee for ID: " + employeeId);
        Assert.assertEquals(records.get(0).getId(), employeeId);
        Assert.assertEquals(records.get(0).getFirstMiddleName(), expectedFirstMiddle);
        Assert.assertEquals(records.get(0).getLastName(), expectedLast);

        if ("0007".equals(employeeId)) {
            WaitHelper.captureScreenshot(driver, "tc03_search_by_id_0007");
        }
        test.log(Status.PASS, "Verified Employee ID search for: " + employeeId);
    }

    @Test(priority = 4, dataProvider = "invalidSearchTerms", dataProviderClass = EmployeeDataProvider.class,
            description = "TC04: Invalid Employee Search (Data-Driven)")
    public void tc04_invalidEmployeeSearch(String type, String value) {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.navigateToEmployeeList();

        if ("name".equals(type)) {
            employeeSearchPage.searchEmployees(value, null, null, null, null);
        } else {
            employeeSearchPage.searchEmployees(null, value, null, null, null);
        }

        Assert.assertTrue(employeeSearchPage.getResults().isNoRecordsFound(),
                "Expected 'No Records Found' for invalid " + type + ": " + value);
        Assert.assertEquals(employeeSearchPage.getResults().getRowCount(), 0, "Expected 0 rows for invalid search");

        if ("name".equals(type)) {
            WaitHelper.captureScreenshot(driver, "tc04_invalid_employee_search");
        }
        test.log(Status.PASS, "Verified empty result message for invalid " + type + ": " + value);
    }

    @Test(priority = 5, dataProvider = "jobTitleFilters", dataProviderClass = EmployeeDataProvider.class,
            description = "TC05: Search by Job Title (Data-Driven)")
    public void tc05_searchByJobTitle(String jobTitle) {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.navigateToEmployeeList();
        employeeSearchPage.searchEmployees(null, null, null, jobTitle, null);

        List<EmployeeRecord> records = employeeSearchPage.getResults().getEmployeeRecords();
        Assert.assertTrue(records.size() > 0, "Expected records for Job Title: " + jobTitle);
        for (EmployeeRecord r : records) {
            Assert.assertEquals(r.getJobTitle(), jobTitle, "Mismatch in Job Title column");
        }

        if ("QA Engineer".equals(jobTitle)) {
            WaitHelper.captureScreenshot(driver, "tc05_search_by_job_title");
        }
        test.log(Status.PASS, "Verified Job Title filter: " + jobTitle);
    }

    @Test(priority = 6, dataProvider = "employmentStatusFilters", dataProviderClass = EmployeeDataProvider.class,
            description = "TC06: Search by Employment Status (Data-Driven)")
    public void tc06_searchByEmploymentStatus(String employmentStatus) {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.navigateToEmployeeList();
        employeeSearchPage.searchEmployees(null, null, employmentStatus, null, null);

        List<EmployeeRecord> records = employeeSearchPage.getResults().getEmployeeRecords();
        Assert.assertTrue(records.size() > 0, "Expected records for Employment Status: " + employmentStatus);
        for (EmployeeRecord r : records) {
            Assert.assertEquals(r.getEmploymentStatus(), employmentStatus, "Mismatch in Employment Status column");
        }

        if ("Full-Time Probation".equals(employmentStatus)) {
            WaitHelper.captureScreenshot(driver, "tc06_search_by_employment_status");
        }
        test.log(Status.PASS, "Verified Employment Status filter: " + employmentStatus);
    }

    @Test(priority = 7, dataProvider = "subUnitFilters", dataProviderClass = EmployeeDataProvider.class,
            description = "TC07: Search by Department / Sub Unit (Data-Driven)")
    public void tc07_searchBySubUnit(String subUnit) {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.navigateToEmployeeList();
        employeeSearchPage.searchEmployees(null, null, null, null, subUnit);

        List<EmployeeRecord> records = employeeSearchPage.getResults().getEmployeeRecords();
        Assert.assertTrue(records.size() > 0, "Expected records for Sub Unit: " + subUnit);
        for (EmployeeRecord r : records) {
            Assert.assertEquals(r.getSubUnit(), subUnit, "Mismatch in Sub Unit column");
        }

        if ("Quality Assurance".equals(subUnit)) {
            WaitHelper.captureScreenshot(driver, "tc07_search_by_sub_unit");
        }
        test.log(Status.PASS, "Verified Sub Unit filter: " + subUnit);
    }

    @Test(priority = 8, dataProvider = "multiFilterCombinations", dataProviderClass = EmployeeDataProvider.class,
            description = "TC08: Multiple Filter Search (Data-Driven)")
    public void tc08_multipleFilterSearch(String jobTitle, String employmentStatus, String subUnit, String expectedId) {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.navigateToEmployeeList();
        employeeSearchPage.searchEmployees(null, null, employmentStatus, jobTitle, subUnit);

        List<EmployeeRecord> records = employeeSearchPage.getResults().getEmployeeRecords();
        Assert.assertTrue(records.size() > 0, "Expected records for combined filters");
        Assert.assertTrue(employeeSearchPage.getResults().hasRecordById(expectedId),
                "Expected employee ID " + expectedId + " in multi-filter results");

        for (EmployeeRecord r : records) {
            if (jobTitle != null) {
                Assert.assertEquals(r.getJobTitle(), jobTitle);
            }
            if (employmentStatus != null) {
                Assert.assertEquals(r.getEmploymentStatus(), employmentStatus);
            }
            if (subUnit != null) {
                Assert.assertEquals(r.getSubUnit(), subUnit);
            }
        }

        if ("0007".equals(expectedId)) {
            WaitHelper.captureScreenshot(driver, "tc08_multiple_filter_search");
        }
        test.log(Status.PASS, "Verified multi-filter search returning ID: " + expectedId);
    }

    @Test(priority = 9, description = "TC09: Reset Search - restore all filter fields to default values")
    public void tc09_resetSearch() {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.navigateToEmployeeList();

        employeeSearchPage.getFilters().applyFilters(
                "Peter", "0007", "Full-Time Probation", "Chief Financial Officer", "Administration"
        );
        Map<String, String> filled = employeeSearchPage.getFilters().getFilterValues();
        Assert.assertEquals(filled.get("employeeName"), "Peter");
        Assert.assertEquals(filled.get("employeeId"), "0007");

        employeeSearchPage.resetSearch();

        Map<String, String> reset = employeeSearchPage.getFilters().getFilterValues();
        Assert.assertEquals(reset.get("employeeName"), "", "Employee Name should be empty after Reset");
        Assert.assertEquals(reset.get("employeeId"), "", "Employee Id should be empty after Reset");
        Assert.assertEquals(reset.get("supervisorName"), "", "Supervisor Name should be empty after Reset");
        Assert.assertEquals(reset.get("employmentStatus"), "-- Select --");
        Assert.assertEquals(reset.get("include"), "Current Employees Only");
        Assert.assertEquals(reset.get("jobTitle"), "-- Select --");
        Assert.assertEquals(reset.get("subUnit"), "-- Select --");

        WaitHelper.captureScreenshot(driver, "tc09_reset_search");
        test.log(Status.PASS, "Verified Reset restored all filter fields to default values");
    }

    @Test(priority = 10, description = "TC10: Employee Information Validation")
    public void tc10_employeeInformationValidation() {
        EmployeeSearchPage employeeSearchPage = new EmployeeSearchPage(driver);
        employeeSearchPage.navigateToEmployeeList();
        employeeSearchPage.searchEmployees(null, "0007", null, null, null);

        EmployeeRecord record = employeeSearchPage.getResults().getRecordById("0007");
        Assert.assertNotNull(record, "Expected employee record for ID 0007");
        Assert.assertEquals(record.getId(), "0007");
        Assert.assertEquals(record.getFirstMiddleName(), "Peter Mac");
        Assert.assertEquals(record.getLastName(), "Anderson");
        Assert.assertEquals(record.getJobTitle(), "Chief Financial Officer");
        Assert.assertEquals(record.getEmploymentStatus(), "Full-Time Probation");
        Assert.assertEquals(record.getSubUnit(), "Administration");

        WaitHelper.captureScreenshot(driver, "tc10_employee_info_validation");
        test.log(Status.PASS, "Validated all displayed columns for employee 0007 (Peter Mac Anderson)");
    }
}

