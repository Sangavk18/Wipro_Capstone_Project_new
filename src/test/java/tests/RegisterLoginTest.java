package tests;

import base.BaseTest;
import listeners.TestListener;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.RegisterPage;
import utils.DBUtil;
import utils.ScreenshotUtil;

import java.time.Duration;
import java.util.UUID;

@Listeners(TestListener.class)
public class RegisterLoginTest extends BaseTest {

    // Negative Test - Register with empty first name
    @Test
    public void registerWithEmptyFirstNameTest() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("https://parabank.parasoft.com/parabank/register.htm");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("customer.firstName")));

        // Fetch invalid user from DB (firstname is empty)
        String[] userData = DBUtil.getUserByUsername("invaliduser123");
        Assert.assertNotNull(userData, "User not found in DB");

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.registerWithEmptyFirstName(userData);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'First name is required')]")));

        ScreenshotUtil.captureScreenshot(driver, "empty_firstname_error");

        Assert.assertTrue(
                driver.getPageSource().contains("First name is required"),
                "Validation error not shown");

        System.out.println("Validation error shown for empty first name");
    }

    // Positive Test - Register with unique UUID username, details from DB, then login
    @Test
    public void registerAndLoginTest() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("https://parabank.parasoft.com/parabank/register.htm");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("customer.firstName")));

        // Fetch user details from DB
        String[] userData = DBUtil.getUserByUsername("validuser123");
        Assert.assertNotNull(userData, "User not found in DB");

        // Generate unique username using UUID - not from DB
        String uniqueUsername = "user" + UUID.randomUUID().toString().substring(0, 5);
        userData[8] = uniqueUsername;
        System.out.println("Generated unique username: " + uniqueUsername);

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.registerUserFromDB(userData);

        // Verify registration
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1")));
        Assert.assertTrue(
                driver.getPageSource().contains("Welcome"),
                "Registration failed");
        System.out.println("Registration successful for: " + uniqueUsername);

        // Logout
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Log Out")));
        driver.findElement(By.linkText("Log Out")).click();

        // Login with unique username and password from DB
        driver.get("https://parabank.parasoft.com/parabank/index.htm");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(uniqueUsername, userData[9]);

        // Verify login
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Accounts Overview")));
        Assert.assertTrue(
                driver.getPageSource().contains("Accounts Overview"),
                "Login failed");
        System.out.println("Login successful for: " + uniqueUsername);
    }
}