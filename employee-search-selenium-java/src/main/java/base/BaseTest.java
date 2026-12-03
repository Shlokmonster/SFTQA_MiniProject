package base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import pages.LoginPage;
import utils.DriverFactory;
import utils.ExtentManager;
import utils.WaitHelper;

import java.lang.reflect.Method;

/**
 * StarterKit BaseTest providing WebDriver lifecycle, Admin login, and ExtentReports integration.
 */
public class BaseTest {

    protected WebDriver driver;
    protected static ExtentReports extent;
    protected ExtentTest test;

    @BeforeSuite
    public void initReports() {
        extent = ExtentManager.getInstance();
    }

    @BeforeMethod
    public void setup(Method method) {
        test = extent.createTest(method.getName());
        driver = DriverFactory.getDriver();

        String baseUrl = System.getenv("ORANGEHRM_URL") != null
                ? System.getenv("ORANGEHRM_URL")
                : "https://opensource-demo.orangehrmlive.com/";
        driver.get(baseUrl);

        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginAsAdmin();
        test.log(Status.INFO, "Logged in to OrangeHRM as Admin");
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            String screenshotPath = WaitHelper.captureScreenshot(driver, result.getName() + "_FAILED");
            test.log(Status.FAIL, "Test Failed: " + result.getThrowable());
            test.addScreenCaptureFromPath("../" + screenshotPath);
        } else if (result.getStatus() == ITestResult.SKIP) {
            test.log(Status.SKIP, "Test Skipped");
        } else {
            test.log(Status.PASS, "Test Passed");
        }
        DriverFactory.quitDriver();
    }

    @AfterSuite
    public void flushReports() {
        if (extent != null) {
            extent.flush();
        }
    }
}

