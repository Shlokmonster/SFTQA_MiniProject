const { expect } = require('@playwright/test');
const { waitForSpinnerToDisappear } = require('../utils/testHelpers');

/**
 * Page Object representing the Employee List results table and status banner
 * on the OrangeHRM PIM -> Employee List page.
 */
class SearchResultPage {
  /**
   * @param {import('@playwright/test').Page} page
   */
  constructor(page) {
    this.page = page;
    this.table = page.locator('.oxd-table');
    this.tableBody = page.locator('.oxd-table-body');
    this.rows = page.locator('.oxd-table-body .oxd-table-row');
    this.recordsFoundBanner = page.locator('.orangehrm-horizontal-padding span.oxd-text').first();
    this.noRecordsToast = page.locator('.oxd-toast');
    this.paginationItems = page.locator('.oxd-pagination__ul li');
  }

  /**
   * Waits for the results table to finish loading (spinner detached and banner visible).
   */
  async waitForResultsLoaded() {
    await waitForSpinnerToDisappear(this.page);
    await this.recordsFoundBanner.waitFor({ state: 'visible', timeout: 20000 });
  }

  /**
   * Returns the text of the records count banner (e.g., "(1) Record Found" or "No Records Found").
   * @returns {Promise<string>}
   */
  async getRecordsFoundText() {
    await this.waitForResultsLoaded();
    return (await this.recordsFoundBanner.innerText()).trim();
  }

  /**
   * Returns the number of visible rows in the current table page.
   * @returns {Promise<number>}
   */
  async getRowCount() {
    await this.waitForResultsLoaded();
    return await this.rows.count();
  }

  /**
   * Checks whether the "No Records Found" state is displayed.
   * @returns {Promise<boolean>}
   */
  async isNoRecordsFound() {
    const bannerText = await this.getRecordsFoundText();
    const rowCount = await this.rows.count();
    return bannerText.includes('No Records Found') && rowCount === 0;
  }

  /**
   * Extracts all visible employee rows from the results table.
   * @returns {Promise<Array<{
   *   id: string,
   *   firstMiddleName: string,
   *   lastName: string,
   *   jobTitle: string,
   *   employmentStatus: string,
   *   subUnit: string,
   *   supervisor: string
   * }>>}
   */
  async getEmployeeRecords() {
    await this.waitForResultsLoaded();
    const count = await this.rows.count();
    if (count === 0) {
      return [];
    }

    return await this.rows.evaluateAll((rowElements) => {
      return rowElements.map((row) => {
        const cells = Array.from(row.querySelectorAll('.oxd-table-cell')).map((cell) =>
          cell.innerText.trim()
        );
        return {
          id: cells[1] || '',
          firstMiddleName: cells[2] || '',
          lastName: cells[3] || '',
          jobTitle: cells[4] || '',
          employmentStatus: cells[5] || '',
          subUnit: cells[6] || '',
          supervisor: cells[7] || '',
        };
      });
    });
  }

  /**
   * Checks if an employee with the exact Employee ID is present in the results.
   * @param {string} employeeId
   * @returns {Promise<boolean>}
   */
  async hasRecordById(employeeId) {
    const records = await this.getEmployeeRecords();
    return records.some((record) => record.id === employeeId);
  }

  /**
   * Checks if an employee whose full name contains the given term is present.
   * @param {string} name
   * @returns {Promise<boolean>}
   */
  async hasRecordByName(name) {
    const records = await this.getEmployeeRecords();
    const target = name.toLowerCase();
    return records.some((record) =>
      `${record.firstMiddleName} ${record.lastName}`.toLowerCase().includes(target)
    );
  }

  /**
   * Retrieves the first matching employee record by Employee ID, or null if not found.
   * @param {string} employeeId
   */
  async getRecordById(employeeId) {
    const records = await this.getEmployeeRecords();
    return records.find((record) => record.id === employeeId) || null;
  }

  /**
   * Verifies that the results table is visible and contains at least one record.
   */
  async verifyResultsPresent() {
    await expect(this.table).toBeVisible();
    const rowCount = await this.getRowCount();
    expect(rowCount).toBeGreaterThan(0);
  }

  /**
   * Verifies that no records are returned and "No Records Found" is displayed.
   */
  async verifyNoRecordsFound() {
    await expect(this.recordsFoundBanner).toHaveText('No Records Found');
    await expect(this.rows).toHaveCount(0);
  }
}

module.exports = SearchResultPage;

