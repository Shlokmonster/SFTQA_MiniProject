const { expect } = require('@playwright/test');

/**
 * Page Object representing the Employee Information search filter panel
 * on the OrangeHRM PIM -> Employee List page.
 */
class SearchFilterPage {
  /**
   * @param {import('@playwright/test').Page} page
   */
  constructor(page) {
    this.page = page;
    this.filterContainer = page.locator('.oxd-table-filter');
    this.searchButton = page.getByRole('button', { name: 'Search' });
    this.resetButton = page.getByRole('button', { name: 'Reset' });
    this.dropdownList = page.locator('.oxd-select-dropdown');
  }

  /**
   * Returns the `.oxd-input-group` locator for a given field label.
   * @param {string} labelText
   */
  getFilterGroup(labelText) {
    return this.filterContainer
      .locator('.oxd-input-group')
      .filter({ has: this.page.locator('label', { hasText: new RegExp(`^${labelText}$`) }) });
  }

  /**
   * Fills the Employee Name autocomplete input.
   * @param {string} name
   */
  async fillEmployeeName(name) {
    const input = this.getFilterGroup('Employee Name').locator('input');
    await input.waitFor({ state: 'visible' });
    await input.fill(name);
  }

  /**
   * Fills the Employee Id input.
   * @param {string} id
   */
  async fillEmployeeId(id) {
    const input = this.getFilterGroup('Employee Id').locator('input');
    await input.waitFor({ state: 'visible' });
    await input.fill(id);
  }

  /**
   * Fills the Supervisor Name autocomplete input.
   * @param {string} name
   */
  async fillSupervisorName(name) {
    const input = this.getFilterGroup('Supervisor Name').locator('input');
    await input.waitFor({ state: 'visible' });
    await input.fill(name);
  }

  /**
   * Selects an option from an OrangeHRM custom `.oxd-select` dropdown by label.
   * @param {string} labelText
   * @param {string} optionText
   */
  async selectDropdownOption(labelText, optionText) {
    const selectTrigger = this.getFilterGroup(labelText).locator('.oxd-select-text');
    await selectTrigger.waitFor({ state: 'visible' });
    await selectTrigger.click();

    await this.dropdownList.waitFor({ state: 'visible' });
    const option = this.dropdownList
      .locator('.oxd-select-option')
      .filter({ hasText: new RegExp(`^${optionText.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}$`) });

    await option.waitFor({ state: 'visible' });
    await option.click();
    await expect(selectTrigger).toHaveText(optionText);
  }

  async selectEmploymentStatus(status) {
    await this.selectDropdownOption('Employment Status', status);
  }

  async selectInclude(includeOption) {
    await this.selectDropdownOption('Include', includeOption);
  }

  async selectJobTitle(jobTitle) {
    await this.selectDropdownOption('Job Title', jobTitle);
  }

  async selectSubUnit(subUnit) {
    await this.selectDropdownOption('Sub Unit', subUnit);
  }

  /**
   * Applies one or more filter criteria in a single call.
   * @param {{
   *   employeeName?: string,
   *   employeeId?: string,
   *   employmentStatus?: string,
   *   include?: string,
   *   supervisorName?: string,
   *   jobTitle?: string,
   *   subUnit?: string
   * }} criteria
   */
  async applyFilters(criteria) {
    if (criteria.employeeName !== undefined) {
      await this.fillEmployeeName(criteria.employeeName);
    }
    if (criteria.employeeId !== undefined) {
      await this.fillEmployeeId(criteria.employeeId);
    }
    if (criteria.employmentStatus !== undefined) {
      await this.selectEmploymentStatus(criteria.employmentStatus);
    }
    if (criteria.include !== undefined) {
      await this.selectInclude(criteria.include);
    }
    if (criteria.supervisorName !== undefined) {
      await this.fillSupervisorName(criteria.supervisorName);
    }
    if (criteria.jobTitle !== undefined) {
      await this.selectJobTitle(criteria.jobTitle);
    }
    if (criteria.subUnit !== undefined) {
      await this.selectSubUnit(criteria.subUnit);
    }
  }

  /**
   * Clicks the Search button and waits for the employee search API response.
   */
  async clickSearch() {
    await this.searchButton.waitFor({ state: 'visible' });
    const responsePromise = this.page.waitForResponse(
      (res) => res.url().includes('/api/v2/pim/employees') && res.request().method() === 'GET',
      { timeout: 25000 }
    );
    await this.searchButton.click();
    await responsePromise;
  }

  /**
   * Clicks the Reset button and waits for the refreshed employee list response.
   */
  async clickReset() {
    await this.resetButton.waitFor({ state: 'visible' });
    const responsePromise = this.page.waitForResponse(
      (res) => res.url().includes('/api/v2/pim/employees') && res.request().method() === 'GET',
      { timeout: 25000 }
    );
    await this.resetButton.click();
    await responsePromise;
  }

  /**
   * Reads the current values of all search filter fields.
   */
  async getFilterValues() {
    return {
      employeeName: await this.getFilterGroup('Employee Name').locator('input').inputValue(),
      employeeId: await this.getFilterGroup('Employee Id').locator('input').inputValue(),
      supervisorName: await this.getFilterGroup('Supervisor Name').locator('input').inputValue(),
      employmentStatus: (await this.getFilterGroup('Employment Status').locator('.oxd-select-text').innerText()).trim(),
      include: (await this.getFilterGroup('Include').locator('.oxd-select-text').innerText()).trim(),
      jobTitle: (await this.getFilterGroup('Job Title').locator('.oxd-select-text').innerText()).trim(),
      subUnit: (await this.getFilterGroup('Sub Unit').locator('.oxd-select-text').innerText()).trim(),
    };
  }
}

module.exports = SearchFilterPage;

