// File: InterviewSeleniumArchitectureTrap.java
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.io.File;

public class InterviewSeleniumArchitectureTrap {
    public static void main(String[] args) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1280,800");

        // Upcasting ChromeDriver to WebDriver interface
        WebDriver driver = new ChromeDriver(options);

        try {
            driver.get("https://the-internet.herokuapp.com/");
            String parentTab = driver.getWindowHandle();

            // TRAP 1: Inspecting W3C Capabilities negotiated during session creation
            // WebDriver interface doesn't have getCapabilities(), so we cast to HasCapabilities
            Capabilities caps = ((HasCapabilities) driver).getCapabilities();
            System.out.println("1. Negotiated Browser: " + caps.getBrowserName()
                    + " | Version: " + caps.getBrowserVersion());

            // TRAP 2: Interface Segregation (WebDriver vs. TakesScreenshot)
            // driver.getScreenshotAs(...) would NOT compile because WebDriver doesn't declare it!
            // ChromeDriver implements BOTH WebDriver and TakesScreenshot, so downcasting works:
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            System.out.println("2. Temp Screenshot captured at: " + screenshot.getAbsolutePath());

            // TRAP 3: driver.close() vs. driver.quit() at the W3C Session level
            // Open a 2nd tab using Selenium 4's native newWindow() API (automatically switches focus to Tab 2)
            driver.switchTo().newWindow(WindowType.TAB);
            driver.get("https://the-internet.herokuapp.com/abtest");
            System.out.println("3. Opened Tab 2 Title: " + driver.getTitle());

            // driver.close() closes ONLY Tab 2. The W3C Session ID is STILL ALIVE!
            driver.close();
            System.out.println("4. After driver.close(), W3C Session ID is still: "
                    + ((RemoteWebDriver) driver).getSessionId());

            // SUBTLE BUG: Even though Tab 1 is still open and the session is alive,
            // WebDriver's focus is still pointing at the closed Tab 2 handle!
            try {
                driver.getTitle(); // Throws NoSuchWindowException!
            } catch (NoSuchWindowException e) {
                System.out.println("5. Caught Expected NoSuchWindowException: Focus was still on closed Tab 2!");
            }

            // Fix: Explicitly switch focus back to parentTab
            driver.switchTo().window(parentTab);
            System.out.println("6. Switched back to Tab 1 Title: " + driver.getTitle());

        } finally {
            // driver.quit() sends DELETE /session/{sessionId} over W3C protocol,
            // closing ALL tabs, killing chromedriver, and setting Session ID to null.
            driver.quit();

            try {
                driver.getTitle(); // Throws NoSuchSessionException!
            } catch (NoSuchSessionException e) {
                System.out.println("7. Caught Expected NoSuchSessionException after quit(): Session ID is now "
                        + ((RemoteWebDriver) driver).getSessionId());
            }
        }
    }
}