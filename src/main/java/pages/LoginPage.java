package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.WaitHelper;

/**
 * StarterKit Framework Page Object for OrangeHRM Login.
 */
public class LoginPage {

    private final WebDriver driver;
    private final WaitHelper wait;

    private final By txtUsername = By.name("username");
    private final By txtPassword = By.name("password");
    private final By btnLogin = By.xpath("//button[@type='submit']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitHelper(driver);
    }

    public void loginAsAdmin() {
        String username = System.getenv("ORANGEHRM_USERNAME") != null
                ? System.getenv("ORANGEHRM_USERNAME")
                : "Admin";
        String password = System.getenv("ORANGEHRM_PASSWORD") != null
                ? System.getenv("ORANGEHRM_PASSWORD")
                : "admin123";

        wait.waitForVisible(txtUsername).sendKeys(username);
        wait.waitForVisible(txtPassword).sendKeys(password);
        wait.waitForClickable(btnLogin).click();
        wait.waitForUrlContains("/dashboard/");
    }
}

