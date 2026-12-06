// File: SimpleSelenium4Demo.java
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.remote.RemoteWebDriver;

public class SimpleSelenium4Demo {
    public static void main(String[] args) {
        // 1. Programming to the WebDriver Interface (Runtime Polymorphism)
        // Selenium Manager automatically finds your Chrome version & configures chromedriver!
        WebDriver driver = new ChromeDriver();

        try {
            // 2. Every WebDriver call sends an HTTP command over the W3C WebDriver Protocol
            driver.manage().window().maximize();
            driver.get("https://the-internet.herokuapp.com/login");

            // 3. Inspect the live W3C Session ID created between Java and ChromeDriver
            String sessionId = ((RemoteWebDriver) driver).getSessionId().toString();
            System.out.println("Active W3C Session ID: " + sessionId);
            System.out.println("Page Title: " + driver.getTitle());

            // 4. Locate elements and interact (each call = W3C HTTP request -> Chrome -> HTTP response)
            WebElement usernameBox = driver.findElement(By.id("username"));
            usernameBox.sendKeys("tomsmith");

            driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
            driver.findElement(By.cssSelector("button[type='submit']")).click();

            // 5. Verify login success banner
            String bannerText = driver.findElement(By.id("flash")).getText();
            System.out.println("Login Result: " + bannerText.trim());

        } finally {
            // 6. Always terminate the W3C session so chromedriver.exe doesn't leak in background memory
            driver.quit();
            System.out.println("Browser and W3C session closed cleanly.");
        }
    }
}