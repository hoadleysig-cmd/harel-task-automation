import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Listeners(fExtentReportListener.class)

public class HarelTask {
    private WebDriver driver;
    private String baseUrl = "https://digital.harel-group.co.il/travel-policy";

    @BeforeClass
    public void setUp() {
        System.setProperty("webdriver.chrome.driver","C:\\dev\\harel-task\\Testing101__\\Testing101__\\drivers\\chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
    }

    @Test(priority = 1, description = "Purchasing travel insurance page")
    public void openPurchasePage() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);

        WebElement shopElement = driver.findElement(By.xpath("//button[@data-hrl-bo='purchase-for-new-customer']"));
        shopElement.click();
        Thread.sleep(20000);

    }
    @Test(priority = 2, dependsOnMethods = "openPurchasePage", description = "Select USA destination")
    public void selectDestination() throws InterruptedException {


        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight * 0.15)");
        WebElement usa = driver.findElement(By.xpath("//div[@id='destination-0']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", usa);
        Thread.sleep(2000);

        boolean isSelected = usa.getAttribute("aria-checked").equals("true");
        Assert.assertEquals(usa.getAttribute("aria-checked"), "true", "USA not selected");
    }
    @Test(priority = 3, dependsOnMethods = "selectDestination", description = "Select travel dates")
    public void selectDates() throws InterruptedException {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(1));
        WebElement nextButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[@data-hrl-bo='wizard-next-button']")
                )
        );
        nextButton.click();

        Thread.sleep(5000);
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight * 0.15)");

        WebElement dateInputStart = driver.findElement(By.xpath("//input[@id='travel_start_date']"));
        dateInputStart.clear();
        LocalDate targetDate = LocalDate.now().plusDays(7);
        String formattedDate = targetDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String xpath = String.format("//button[@data-hrl-bo='%s']", formattedDate);
        WebElement dateButton = driver.findElement(By.xpath(xpath));
        dateButton.click();

        Thread.sleep(5000);
        WebElement dateInputEnd = driver.findElement(By.xpath("//input[@id='travel_end_date']"));
        dateInputEnd.clear();

        Thread.sleep(10000);
        //WebElement nextMonthButton = driver.findElement(By.xpath("//button[@data-hrl-bo='arrow-forward']"));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait for the visible and clickable arrow-forward button
        WebElement nextMonthButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@data-hrl-bo='arrow-forward' and not(@aria-disabled='true') and @data-hide='false']")
        ));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextMonthButton);
        nextMonthButton.click();

        Thread.sleep(5000);

        LocalDate endDate = targetDate.plusDays(29);
        formattedDate = endDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        xpath = String.format("//button[@data-hrl-bo='%s']", formattedDate);
        WebElement dateButton2 = driver.findElement(By.xpath(xpath));
        dateButton2.click();

        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight * 0.15)");
        WebElement totalDaysSpan = driver.findElement(By.xpath("//span[@data-hrl-bo='total-days']"));
        Assert.assertEquals(Integer.parseInt(totalDaysSpan.getText().replaceAll("[^0-9]", "")), 30, "Total days is not 30");
    }
    @Test(priority = 4, dependsOnMethods = "selectDates", description = "Verify next page loads")
    public void verifyNextPageLoaded() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(1));
        WebElement nextPageButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("nextButton")
        ));

        nextPageButton.click();

        new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                webDriver -> ((org.openqa.selenium.JavascriptExecutor) webDriver)
                        .executeScript("return document.readyState").equals("complete")
        );
        System.out.println("Page fully loaded");


        Thread.sleep(10000);

    }
    @AfterClass
    public void tearDown() {
        driver.quit();
    }
}
