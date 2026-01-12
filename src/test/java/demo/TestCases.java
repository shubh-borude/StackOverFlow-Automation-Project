package demo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeoutException;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import org.openqa.selenium.JavascriptExecutor;

import java.time.Duration;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider { // Lets us read the data
        ChromeDriver driver;

        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */

        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */
        @BeforeTest
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                // NOT NEEDED FOR SELENIUM MANAGER
                // WebDriverManager.chromedriver().timeout(30).setup();

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);

                driver.manage().window().maximize();
        }

        // Test Case 1:
        @Test(description = "Verifying the About link on YouTube homepage")
        public void testCase01() {
                System.out.println("Test Case 1 Started");
                SoftAssert softAssert = new SoftAssert();
                Wrappers.openUrl(driver, "https://www.youtube.com/");

                String currentUrl = driver.getCurrentUrl();
                softAssert.assertEquals(currentUrl, "https://www.youtube.com/", "URL does not match");
                System.out.println("Current URL: " + currentUrl);

                WebElement aboutLink = driver.findElement(By.xpath("//a[text()='About']"));
                Wrappers.clickElement(driver, aboutLink);

                // Wait for the page to load and display the message
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[contains(text(),'About')]")));
                System.out.println("About page opened successfully.");

                List<WebElement> aboutPageContent = driver.findElements(By.xpath("//*[contains(@class,'lb-font-display')]"));
                for (WebElement element : aboutPageContent) {
                        System.out.println("About Page Content: " + element.getText());
                }

                softAssert.assertAll();
                System.out.println("Test Case 1 Completed");
        }

        // Test Case 2:
        @Test(description = "Verifying the last movie in Top Selling section of Films tab")
        public void testCase02() throws InterruptedException {
                System.out.println("Test Case 2 Started");

                Wrappers.openUrl(driver, "https://www.youtube.com/");
                System.out.println("Navigated to YouTube.com");

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));

                SoftAssert softAssert = new SoftAssert();

                WebElement filmsTab = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                                "//a[contains(@title,'Movies') or contains(@title,'Films') or contains(text(),'Movies') or contains(text(),'Films')]")));
                Wrappers.clickElement(driver, filmsTab);
                System.out.println("Navigated to Films Tab");

                WebElement topSellingElement = wait.until(ExpectedConditions
                                .visibilityOfElementLocated(By.xpath("//a/span[text()='Top selling']")));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", topSellingElement);
                Thread.sleep(2000);
                System.out.println("Scrolled to Top Selling Section");

                WebElement rightArrow = driver
                                .findElement(By.xpath(
                                                "//a/span[text()='Top selling']/ancestor::div[@id='dismissible']//button[@aria-label=\"Next\"]"));

                wait.until(ExpectedConditions.elementToBeClickable(rightArrow));
                while (rightArrow.isDisplayed()) {
                        rightArrow.click();
                        System.out.println("Clicked Right Arrow");
                        Thread.sleep(1000);
                }
                System.out.println("Clicked Right Arrow 5 times");

                WebElement lastMovie = driver.findElement(By.xpath(
                                "//a/span[text()='Top selling']/ancestor::div[@id='dismissible']//ytd-grid-movie-renderer[last()]"));
                System.out.println("Located the last movie in the Top Selling section");

                WebElement ageRating = driver.findElement(By
                                .xpath("//a/span[text()='Top selling']/ancestor::div[@id='dismissible']//ytd-grid-movie-renderer[last()]//p[contains(text(),'A') or contains(text(),'U/A') or contains(text(),'U')]"));
                String ratingText = ageRating.getText();
                System.out.println("Movie Rating: " + ratingText);

                // softasser check if "A" exists
                softAssert.assertTrue(ratingText.contains("A"), "Movie is not marked 'A' for Mature!");

                WebElement category = driver.findElement(By.xpath(
                                "//a/span[text()='Top selling']/ancestor::div[@id='dismissible']//ytd-grid-movie-renderer[last()]//span[contains(text(),'Comedy') or contains(text(),'Animation') or contains(text(),'Drama')]"));
                String categoryText = category.getText().trim();
                System.out.println("Movie Category: " + categoryText);

                // Soft assert: Category exists
                softAssert.assertTrue(
                                categoryText.matches(".*(Comedy|Animation|Drama).*"),
                                "Category not found among Comedy, Animation, Drama!");

                // Collect all soft assertion results
                softAssert.assertAll();
                System.out.println("Test Case 2 Completed");
        }

        // Test Case 3:
        @Test(description="Verifying the number of songs in the rightmost playlist in Music tab")
        public void testCase03() throws InterruptedException {
                System.out.println("Test Case 3 Started");
                SoftAssert softAssert = new SoftAssert();

                // Open YouTube
                Wrappers.openUrl(driver, "https://www.youtube.com/");
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
                JavascriptExecutor js = (JavascriptExecutor) driver;

                // Navigate to Music Tab
                WebElement musicTab = wait.until(
                                ExpectedConditions.elementToBeClickable(By.xpath("//a[@title='Music']")));
                Wrappers.clickElement(driver, musicTab);
                System.out.println("Navigated to Music Tab");

                // Wait for page load
                Thread.sleep(5000);

                // Scroll multiple times to trigger lazy loading
                js.executeScript("window.scrollBy(0, 2000);");
                Thread.sleep(2000);
                System.out.println("Scrolled to load playlists");

                // Wait for playlists to appear
                List<WebElement> lisOfPlayList = new ArrayList<>();

                lisOfPlayList = wait.until(
                                ExpectedConditions.presenceOfAllElementsLocatedBy(
                                                By.xpath("//ytd-rich-item-renderer[not(@hidden)]")));

                System.out.println("Total Playlists found: " + lisOfPlayList.size());

                // Get last playlist details safely
                WebElement rightMostPlaylist = lisOfPlayList.get(lisOfPlayList.size() - 1);

                WebElement titleOfPlaylist = rightMostPlaylist.findElement(By.xpath(".//h3"));
                String playlistTitle = titleOfPlaylist.getText().trim();
                System.out.println("Title of the playlist: " + playlistTitle);

                // Get song count safely
                WebElement songCountElement = null;

                songCountElement = rightMostPlaylist
                                .findElement(By.xpath(".//div[@class='yt-badge-shape__text']"));

                String songCount = songCountElement.getText().replaceAll("[^0-9]", "");
                int count = songCount.isEmpty() ? 0 : Integer.parseInt(songCount);
                System.out.println("Number of songs in the playlist: " + count);

                // Soft Assertion
                softAssert.assertTrue(count <= 50, "More than 50 songs found in the playlist!");
                softAssert.assertAll();

                System.out.println("Test Case 3 Completed Successfully");
        }

        // Test Case 4:
        @Test(description = "Printing the titles of 1st three news post and sum of likes")
        public void testCase04() throws InterruptedException {
                // startTest();
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
                Wrappers.openUrl(driver, "https://www.youtube.com/");
                System.out.println("Navigated to YouTube.com");
                Thread.sleep(5000);
                // Locating the News link
                WebElement news = driver.findElement(By.xpath("//a[@title='News']"));
                // Scrolling the sidebar till the News link is visible.
                driver.executeScript("arguments[0].scrollIntoView(true)", news);
                Wrappers.clickElement(driver, news);
                System.out.println("Clicked on News link");

                // Fetching the Latest postsint scrollCount = 0;
                int scrollCount = 0;
                JavascriptExecutor js = (JavascriptExecutor) driver;
                List<WebElement> listOfPosts = new ArrayList<>();

                while (scrollCount < 10) { // Scroll max 10 times
                        js.executeScript("window.scrollBy(0, 2500);");
                        Thread.sleep(2000);

                        listOfPosts = driver.findElements(By.id("home-content-text"));
                        if (listOfPosts.size() > 0) {
                                System.out.println("Found 'Latest news posts' after scrolling " + (scrollCount + 1)
                                                + " times.");
                                break;
                        }
                        scrollCount++;
                }

                // Wait until posts are visible
                if (listOfPosts.isEmpty()) {
                        listOfPosts = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                                        By.id("home-content-text")));
                }

                System.out.println(" count of Latest News Posts:- " + listOfPosts.size());
                // Fetching the first three post's Titles.
                for (int i = 0; i < 3; i++) {
                        String title = listOfPosts.get(i).getText();
                        System.out.print("Title of " + (i + 1) + " post:- ");
                        System.out.println(title);
                }
                // Fetching the likes of posts.
                List<WebElement> likes = driver.findElements(By.id("vote-count-middle"));
                // likesSum method used for fetching the sum of first 3 post's likes
                int sum = Wrappers.likesSum(likes);

                System.out.println("Sum of 1st three post likes:- " + sum);
                Thread.sleep(10000);
        }

        @AfterTest
        public void endTest() {
                driver.close();
                driver.quit();

        }
}