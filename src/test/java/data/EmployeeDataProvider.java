package data;

import org.testng.annotations.DataProvider;

/**
 * TestNG DataProviders containing verified OrangeHRM seed employee records
 * and dropdown filter values.
 */
public class EmployeeDataProvider {

    @DataProvider(name = "validEmployeeNames")
    public static Object[][] validEmployeeNames() {
        return new Object[][]{
                {"Peter", "0007", "Peter Mac", "Anderson"},
                {"Russel", "0034", "Russel", "Hamilton"},
                {"Rebecca", "0042", "Rebecca", "Harmony"}
        };
    }

    @DataProvider(name = "validEmployeeIds")
    public static Object[][] validEmployeeIds() {
        return new Object[][]{
                {"0007", "Peter Mac", "Anderson"},
                {"0034", "Russel", "Hamilton"},
                {"0042", "Rebecca", "Harmony"}
        };
    }

    @DataProvider(name = "invalidSearchTerms")
    public static Object[][] invalidSearchTerms() {
        return new Object[][]{
                {"name", "NonExistentEmployeeXYZ123"},
                {"id", "999999999"}
        };
    }

    @DataProvider(name = "jobTitleFilters")
    public static Object[][] jobTitleFilters() {
        return new Object[][]{
                {"Chief Financial Officer"},
                {"Software Engineer"},
                {"QA Engineer"}
        };
    }

    @DataProvider(name = "employmentStatusFilters")
    public static Object[][] employmentStatusFilters() {
        return new Object[][]{
                {"Full-Time Probation"},
                {"Full-Time Permanent"}
        };
    }

    @DataProvider(name = "subUnitFilters")
    public static Object[][] subUnitFilters() {
        return new Object[][]{
                {"Administration"},
                {"Development"},
                {"Quality Assurance"}
        };
    }

    @DataProvider(name = "multiFilterCombinations")
    public static Object[][] multiFilterCombinations() {
        return new Object[][]{
                {"Chief Financial Officer", "Full-Time Probation", "Administration", "0007"},
                {"QA Engineer", null, "Quality Assurance", "0042"}
        };
    }
}

