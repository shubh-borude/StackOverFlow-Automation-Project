package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */

    public static void clickElement(WebDriver driver, WebElement element) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            element.click();
        } catch (TimeoutException e) {
            System.out.println("Element not clickable: " + element);
        }
    }

    public static void openUrl(WebDriver driver, String url) {
        driver.get(url);
    }

    public static int likesSum(List<WebElement> likes) {
        int sum = 0;
        try {
            for (int i = 0; i < 3 && i < likes.size(); i++) {
                String text = likes.get(i).getText().replaceAll("[^0-9]", "");
                if (!text.isEmpty()) {
                    sum += Integer.parseInt(text);
                }
            }
            System.out.println("Calculated sum of first 3 likes: " + sum);
        } catch (Exception e) {
            System.err.println("Error calculating likes sum: " + e.getMessage());
        }
        return sum;
    }
}
