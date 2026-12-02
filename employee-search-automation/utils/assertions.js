const { expect } = require('@playwright/test');

/**
 * Asserts that at least one employee record is returned and matches the expected ID or name.
 * @param {Array<Object>} records
 * @param {{ id?: string, name?: string }} expected
 */
function assertMatchingRecordExists(records, expected) {
  expect(records.length, 'Expected at least one employee record in search results').toBeGreaterThan(0);

  if (expected.id) {
    const foundById = records.some((r) => r.id === expected.id);
    expect(foundById, `Expected employee with ID "${expected.id}" in results`).toBe(true);
  }

  if (expected.name) {
    const target = expected.name.toLowerCase();
    const foundByName = records.some((r) =>
      `${r.firstMiddleName} ${r.lastName}`.toLowerCase().includes(target)
    );
    expect(foundByName, `Expected employee matching name "${expected.name}" in results`).toBe(true);
  }
}

/**
 * Asserts that all returned records satisfy every specified filter criterion.
 * @param {Array<Object>} records
 * @param {{ employeeName?: string, employeeId?: string, jobTitle?: string, employmentStatus?: string, subUnit?: string }} criteria
 */
function assertAllRecordsSatisfyFilters(records, criteria) {
  expect(records.length, 'Expected non-empty results to validate filter criteria').toBeGreaterThan(0);

  for (const record of records) {
    if (criteria.employeeId) {
      expect(record.id).toBe(criteria.employeeId);
    }
    if (criteria.employeeName) {
      const fullName = `${record.firstMiddleName} ${record.lastName}`.toLowerCase();
      expect(fullName).toContain(criteria.employeeName.toLowerCase());
    }
    if (criteria.jobTitle) {
      expect(record.jobTitle).toBe(criteria.jobTitle);
    }
    if (criteria.employmentStatus) {
      expect(record.employmentStatus).toBe(criteria.employmentStatus);
    }
    if (criteria.subUnit) {
      expect(record.subUnit).toBe(criteria.subUnit);
    }
  }
}

/**
 * Asserts that all filter fields have been reset to their default values.
 * @param {{ employeeName: string, employeeId: string, supervisorName: string, employmentStatus: string, include: string, jobTitle: string, subUnit: string }} values
 */
function assertFiltersResetToDefault(values) {
  expect(values.employeeName).toBe('');
  expect(values.employeeId).toBe('');
  expect(values.supervisorName).toBe('');
  expect(values.employmentStatus).toBe('-- Select --');
  expect(values.include).toBe('Current Employees Only');
  expect(values.jobTitle).toBe('-- Select --');
  expect(values.subUnit).toBe('-- Select --');
}

module.exports = {
  assertMatchingRecordExists,
  assertAllRecordsSatisfyFilters,
  assertFiltersResetToDefault,
};

