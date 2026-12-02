const { expect } = require('@playwright/test');
const SearchFilterPage = require('./SearchFilterPage');
const SearchResultPage = require('./SearchResultPage');

/**
 * Primary coordinator Page Object for the OrangeHRM PIM -> Employee List page.
 * Responsible for navigating to PIM / Employee List, verifying page load,
 * and coordinating SearchFilterPage and SearchResultPage.
 */
class EmployeeSearchPage {
  /**
   * @param {import('@playwright/test').Page} page
   */
  constructor(page) {
    this.page = page;
    this.pimMenuLink = page.getByRole('link', { name: 'PIM' });
    this.employeeListTab = page.getByRole('link', { name: 'Employee List' });
    this.pageHeading = page.getByRole('heading', { name: 'Employee Information' });
    this.filters = new SearchFilterPage(page);
    this.results = new SearchResultPage(page);
  }

  /**
   * Opens the PIM module from the left navigation sidebar.
   */
  async openPIM() {
    await this.pimMenuLink.waitFor({ state: 'visible', timeout: 20000 });
    await this.pimMenuLink.click();
    await this.page.waitForURL('**/pim/viewEmployeeList', { timeout: 25000 });
  }

  /**
   * Clicks the Employee List tab in the PIM topbar.
   */
  async openEmployeeList() {
    await this.employeeListTab.waitFor({ state: 'visible', timeout: 15000 });
    await this.employeeListTab.click();
    await this.page.waitForURL('**/pim/viewEmployeeList', { timeout: 25000 });
  }

  /**
   * Navigates to PIM -> Employee List and waits until the page is ready.
   */
  async navigateToEmployeeList() {
    await this.openPIM();
    await this.verifyPageLoaded();
  }

  /**
   * Verifies that the Employee List page, filter panel, and results table are loaded.
   */
  async verifyPageLoaded() {
    await expect(this.page).toHaveURL(/.*\/pim\/viewEmployeeList/);
    await expect(this.pageHeading).toBeVisible();
    await expect(this.filters.filterContainer).toBeVisible();
    await expect(this.results.table).toBeVisible();
    await this.results.waitForResultsLoaded();
  }

  /**
   * Applies the given search filters and clicks Search.
   * @param {Object} criteria
   */
  async searchEmployees(criteria) {
    await this.filters.applyFilters(criteria);
    await this.filters.clickSearch();
    await this.results.waitForResultsLoaded();
  }

  /**
   * Resets all search filters to their default state.
   */
  async resetSearch() {
    await this.filters.clickReset();
    await this.results.waitForResultsLoaded();
  }
}

module.exports = EmployeeSearchPage;

