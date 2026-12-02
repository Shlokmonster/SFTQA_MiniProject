/**
 * Verified test data for OrangeHRM PIM -> Employee List.
 * Uses official built-in OrangeHRM seed employees observed directly on the
 * live demo application (https://opensource-demo.orangehrmlive.com/).
 */

module.exports = {
  // Valid employee name searches (Data-Driven TC02)
  validEmployeeNames: [
    {
      searchTerm: 'Peter',
      expectedId: '0007',
      expectedFirstMiddle: 'Peter Mac',
      expectedLastName: 'Anderson',
    },
    {
      searchTerm: 'Russel',
      expectedId: '0034',
      expectedFirstMiddle: 'Russel',
      expectedLastName: 'Hamilton',
    },
    {
      searchTerm: 'Rebecca',
      expectedId: '0042',
      expectedFirstMiddle: 'Rebecca',
      expectedLastName: 'Harmony',
    },
  ],

  // Valid employee ID searches (Data-Driven TC03)
  validEmployeeIds: [
    {
      employeeId: '0007',
      expectedFirstMiddle: 'Peter Mac',
      expectedLastName: 'Anderson',
      expectedJobTitle: 'Chief Financial Officer',
      expectedEmploymentStatus: 'Full-Time Probation',
      expectedSubUnit: 'Administration',
    },
    {
      employeeId: '0034',
      expectedFirstMiddle: 'Russel',
      expectedLastName: 'Hamilton',
      expectedJobTitle: 'Software Engineer',
      expectedEmploymentStatus: 'Full-Time Permanent',
      expectedSubUnit: 'Development',
    },
    {
      employeeId: '0042',
      expectedFirstMiddle: 'Rebecca',
      expectedLastName: 'Harmony',
      expectedJobTitle: 'QA Engineer',
      expectedEmploymentStatus: 'Full-Time Contract',
      expectedSubUnit: 'Quality Assurance',
    },
  ],

  // Invalid / nonexistent search terms (Data-Driven TC04)
  invalidSearchTerms: [
    {
      type: 'name',
      value: 'NonExistentEmployeeXYZ123',
      description: 'Nonexistent employee name',
    },
    {
      type: 'id',
      value: '999999999',
      description: 'Nonexistent employee ID',
    },
  ],

  // Valid Job Title dropdown values (Data-Driven TC05)
  jobTitleFilters: [
    { jobTitle: 'Chief Financial Officer' },
    { jobTitle: 'Software Engineer' },
    { jobTitle: 'QA Engineer' },
  ],

  // Valid Employment Status dropdown values (Data-Driven TC06)
  employmentStatusFilters: [
    { employmentStatus: 'Full-Time Probation' },
    { employmentStatus: 'Full-Time Permanent' },
  ],

  // Valid Sub Unit / Department dropdown values (Data-Driven TC07)
  subUnitFilters: [
    { subUnit: 'Administration' },
    { subUnit: 'Development' },
    { subUnit: 'Quality Assurance' },
  ],

  // Multi-filter combinations (Data-Driven TC08)
  multiFilterCombinations: [
    {
      description: 'Job Title + Employment Status + Sub Unit for Peter Mac Anderson',
      filters: {
        jobTitle: 'Chief Financial Officer',
        employmentStatus: 'Full-Time Probation',
        subUnit: 'Administration',
      },
      expectedId: '0007',
    },
    {
      description: 'Job Title + Sub Unit for QA Engineer in Quality Assurance',
      filters: {
        jobTitle: 'QA Engineer',
        subUnit: 'Quality Assurance',
      },
      expectedId: '0042',
    },
  ],

  // Reset filter test data (TC09)
  resetSampleInput: {
    employeeName: 'Peter',
    employeeId: '0007',
    employmentStatus: 'Full-Time Probation',
    jobTitle: 'Chief Financial Officer',
    subUnit: 'Administration',
  },

  // Detailed employee validation record (TC10)
  detailedValidationEmployee: {
    employeeId: '0007',
    firstMiddleName: 'Peter Mac',
    lastName: 'Anderson',
    jobTitle: 'Chief Financial Officer',
    employmentStatus: 'Full-Time Probation',
    subUnit: 'Administration',
  },
};
