package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;

/**
 * Configures and provides a singleton ExtentReports instance generating reports/ExtentReport.html.
 */
public class ExtentManager {

    private static ExtentReports extent;

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            File reportsDir = new File("reports");
            if (!reportsDir.exists()) {
                reportsDir.mkdirs();
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter("reports/ExtentReport.html");
            sparkReporter.config().setTheme(Theme.STANDARD);
            sparkReporter.config().setDocumentTitle("OrangeHRM Employee Search Automation Report");
            sparkReporter.config().setReportName("Problem Statement 1 - Employee Search Test Suite");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
            extent.setSystemInfo("Application", "OrangeHRM Demo");
            extent.setSystemInfo("Module", "PIM -> Employee List");
            extent.setSystemInfo("Framework", "Selenium WebDriver + TestNG + POM");
            extent.setSystemInfo("Language", "Java 17");
        }
        return extent;
    }
}

