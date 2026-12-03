package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.WaitHelper;

/**
 * StarterKit Framework Page Object for OrangeHRM Left Navigation Bar.
 */
public class NavigationBar {

    private final WebDriver driver;
    private final WaitHelper wait;

    public NavigationBar(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitHelper(driver);
    }

    public void openPIM() {
        wait.waitForClickable(By.xpath("//span[text()='PIM']")).click();
        wait.waitForUrlContains("/pim/viewEmployeeList");
    }

    public void openAdmin() {
        wait.waitForClickable(By.xpath("//span[text()='Admin']")).click();
    }

    public void openLeave() {
        wait.waitForClickable(By.xpath("//span[text()='Leave']")).click();
    }

    public void openDirectory() {
        wait.waitForClickable(By.xpath("//span[text()='Directory']")).click();
    }

    public void openRecruitment() {
        wait.waitForClickable(By.xpath("//span[text()='Recruitment']")).click();
    }

    public void openMyInfo() {
        wait.waitForClickable(By.xpath("//span[text()='My Info']")).click();
    }
}

