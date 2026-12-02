const { test, expect } = require('@playwright/test');
const EmployeeSearchPage = require('../pages/EmployeeSearchPage');
const testData = require('../data/employees');
const { loginAsAdmin, captureEvidence } = require('../utils/testHelpers');
const {
  assertMatchingRecordExists,
  assertAllRecordsSatisfyFilters,
  assertFiltersResetToDefault,
} = require('../utils/assertions');

test.describe('OrangeHRM PIM - Employee Search Automation Suite', () => {
  /** @type {EmployeeSearchPage} */
  let employeeSearchPage;

  test.beforeEach(async ({ page }) => {
    await loginAsAdmin(page);
    employeeSearchPage = new EmployeeSearchPage(page);
  });

  test('TC01: Employee List Navigation - should navigate to PIM -> Employee List and load table', async ({ page }) => {
    await employeeSearchPage.openPIM();
    await employeeSearchPage.openEmployeeList();
    await employeeSearchPage.verifyPageLoaded();

    const rowCount = await employeeSearchPage.results.getRowCount();
    expect(rowCount).toBeGreaterThan(0);

    await captureEvidence(page, 'tc01-employee-list-navigation');
  });

  test.describe('TC02: Search by Employee Name (Data-Driven)', () => {
    for (const emp of testData.validEmployeeNames) {
      test(`TC02: Search by Employee Name "${emp.searchTerm}" should return ${emp.expectedFirstMiddle} ${emp.expectedLastName}`, async ({ page }) => {
        await employeeSearchPage.navigateToEmployeeList();
        await employeeSearchPage.searchEmployees({ employeeName: emp.searchTerm });

        const records = await employeeSearchPage.results.getEmployeeRecords();
        assertMatchingRecordExists(records, {
          id: emp.expectedId,
          name: emp.searchTerm,
        });
        assertAllRecordsSatisfyFilters(records, { employeeName: emp.searchTerm });

        if (emp.expectedId === '0007') {
          await captureEvidence(page, 'tc02-search-by-name-peter');
        }
      });
    }
  });

  test.describe('TC03: Search by Employee ID (Data-Driven)', () => {
    for (const emp of testData.validEmployeeIds) {
      test(`TC03: Search by Employee ID "${emp.employeeId}" should return exact matching employee`, async ({ page }) => {
        await employeeSearchPage.navigateToEmployeeList();
        await employeeSearchPage.searchEmployees({ employeeId: emp.employeeId });

        const records = await employeeSearchPage.results.getEmployeeRecords();
        expect(records).toHaveLength(1);
        assertMatchingRecordExists(records, { id: emp.employeeId });
        expect(records[0].firstMiddleName).toBe(emp.expectedFirstMiddle);
        expect(records[0].lastName).toBe(emp.expectedLastName);

        if (emp.employeeId === '0007') {
          await captureEvidence(page, 'tc03-search-by-id-0007');
        }
      });
    }
  });

  test.describe('TC04: Invalid Employee Search (Data-Driven)', () => {
    for (const invalid of testData.invalidSearchTerms) {
      test(`TC04: Invalid search by ${invalid.description} ("${invalid.value}") should return No Records Found`, async ({ page }) => {
        await employeeSearchPage.navigateToEmployeeList();

        if (invalid.type === 'name') {
          await employeeSearchPage.searchEmployees({ employeeName: invalid.value });
        } else {
          await employeeSearchPage.searchEmployees({ employeeId: invalid.value });
        }

        await employeeSearchPage.results.verifyNoRecordsFound();
        const isEmpty = await employeeSearchPage.results.isNoRecordsFound();
        expect(isEmpty).toBe(true);

        if (invalid.type === 'name') {
          await captureEvidence(page, 'tc04-invalid-employee-search');
        }
      });
    }
  });

  test.describe('TC05: Search by Job Title (Data-Driven)', () => {
    for (const item of testData.jobTitleFilters) {
      test(`TC05: Search by Job Title "${item.jobTitle}" should return matching employees`, async ({ page }) => {
        await employeeSearchPage.navigateToEmployeeList();
        await employeeSearchPage.searchEmployees({ jobTitle: item.jobTitle });

        const records = await employeeSearchPage.results.getEmployeeRecords();
        assertAllRecordsSatisfyFilters(records, { jobTitle: item.jobTitle });

        if (item.jobTitle === 'QA Engineer') {
          await captureEvidence(page, 'tc05-search-by-job-title');
        }
      });
    }
  });

  test.describe('TC06: Search by Employment Status', () => {
    for (const item of testData.employmentStatusFilters) {
      test(`TC06: Search by Employment Status "${item.employmentStatus}" should return matching employees`, async ({ page }) => {
        await employeeSearchPage.navigateToEmployeeList();
        await employeeSearchPage.searchEmployees({ employmentStatus: item.employmentStatus });

        const records = await employeeSearchPage.results.getEmployeeRecords();
        assertAllRecordsSatisfyFilters(records, { employmentStatus: item.employmentStatus });

        await captureEvidence(page, 'tc06-search-by-employment-status');
      });
    }
  });

  test.describe('TC07: Search by Department / Sub Unit (Data-Driven)', () => {
    for (const item of testData.subUnitFilters) {
      test(`TC07: Search by Sub Unit "${item.subUnit}" should return matching employees`, async ({ page }) => {
        await employeeSearchPage.navigateToEmployeeList();
        await employeeSearchPage.searchEmployees({ subUnit: item.subUnit });

        const records = await employeeSearchPage.results.getEmployeeRecords();
        assertAllRecordsSatisfyFilters(records, { subUnit: item.subUnit });

        if (item.subUnit === 'Quality Assurance') {
          await captureEvidence(page, 'tc07-search-by-sub-unit');
        }
      });
    }
  });

  test.describe('TC08: Multiple Filter Search (Data-Driven)', () => {
    for (const combo of testData.multiFilterCombinations) {
      test(`TC08: ${combo.description}`, async ({ page }) => {
        await employeeSearchPage.navigateToEmployeeList();
        await employeeSearchPage.searchEmployees(combo.filters);

        const records = await employeeSearchPage.results.getEmployeeRecords();
        assertMatchingRecordExists(records, { id: combo.expectedId });
        assertAllRecordsSatisfyFilters(records, combo.filters);

        if (combo.expectedId === '0007') {
          await captureEvidence(page, 'tc08-multiple-filter-search');
        }
      });
    }
  });

  test('TC09: Reset Search - should restore all filter fields to default values', async ({ page }) => {
    await employeeSearchPage.navigateToEmployeeList();

    await employeeSearchPage.filters.applyFilters(testData.resetSampleInput);
    const filledValues = await employeeSearchPage.filters.getFilterValues();
    expect(filledValues.employeeName).toBe(testData.resetSampleInput.employeeName);
    expect(filledValues.employeeId).toBe(testData.resetSampleInput.employeeId);
    expect(filledValues.jobTitle).toBe(testData.resetSampleInput.jobTitle);

    await employeeSearchPage.resetSearch();

    const resetValues = await employeeSearchPage.filters.getFilterValues();
    assertFiltersResetToDefault(resetValues);

    await captureEvidence(page, 'tc09-reset-search');
  });

  test('TC10: Employee Information Validation - should verify displayed ID, name, job title, status, and sub unit', async ({ page }) => {
    const target = testData.detailedValidationEmployee;
    await employeeSearchPage.navigateToEmployeeList();
    await employeeSearchPage.searchEmployees({ employeeId: target.employeeId });

    const record = await employeeSearchPage.results.getRecordById(target.employeeId);
    expect(record, `Expected employee record for ID ${target.employeeId}`).not.toBeNull();
    expect(record.id).toBe(target.employeeId);
    expect(record.firstMiddleName).toBe(target.firstMiddleName);
    expect(record.lastName).toBe(target.lastName);
    expect(record.jobTitle).toBe(target.jobTitle);
    expect(record.employmentStatus).toBe(target.employmentStatus);
    expect(record.subUnit).toBe(target.subUnit);

    await captureEvidence(page, 'tc10-employee-info-validation');
  });
});

