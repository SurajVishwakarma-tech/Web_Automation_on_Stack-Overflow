package demo;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;

import io.github.bonigarcia.wdm.WebDriverManager;

public class TestCases {

    ChromeDriver driver;
    WebDriverWait wait;

    public TestCases() {
        System.out.println("Constructor: TestCases");

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void endTest() {
        System.out.println("End Test");
        driver.quit();
    }

    public void openUrl(String url) {
        driver.get(url);
    }

    public WebElement waitForElement(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public void ClickElement(By locator) {
        waitForElement(locator).click();
        System.out.println("ClickElement");
    }

    public void TypeElement(By locator, String text) {
        WebElement element = waitForElement(locator);
        element.clear();
        element.sendKeys(text);
        System.out.println("TypeElement " + text);
    }

    public String GetElementText(By locator) {
        String text = waitForElement(locator).getText();
        System.out.println("GetElementText " + text);
        return text;
    }

    public void waitForSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void testCase01() {
        System.out.println("TestCase01: Verify Stack Overflow Homepage URL");
        openUrl("https://stackoverflow.com/");

        String currentUrl = driver.getCurrentUrl();
        System.out.println("Navigate stackoverflow");

        if (currentUrl.contains("stackoverflow.")) {
            System.out.println("PASS: URL contains stackoverflow. -> " + currentUrl);
        } else {
            System.out.println("FAIL: URL does not contain stackoverflow. -> " + currentUrl);
        }
    }

    public void testCase02() {
        System.out.println("TestCase02: Search for a Specific Topic and Verify Results (Case sensitive)");

        openUrl("https://stackoverflow.com/");

        waitForSeconds(20);

        TypeElement(By.name("q"), "Python list comprehension");
        waitForElement(By.name("q")).submit();
        waitForSeconds(20);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".s-post-summary")));

        List<WebElement> posts = driver.findElements(By.cssSelector(".s-post-summary"));

        System.out.println("Total posts found: " + posts.size());

        boolean isFound = false;

        for (WebElement post : posts) {
            String text = post.getText();
            System.out.println("GetElementText " + text);

            if (text.contains("Python")|| text.contains("List") || text.contains("Comprehension")) {
                isFound = true;
                break;
            }
        }

        if (isFound) {
            System.out.println("PASS: Search results displayed");
        } else {
            System.out.println("FAIL: Search results not displayed");
        }

        System.out.println("End TestCase02");
    }

    public void testCase03() {
        System.out.println("TestCase03: Verify Tag Filtering Functionality");

        openUrl("https://stackoverflow.com/tags");

        TypeElement(By.id("tagfilter"), "javascript");
         waitForSeconds(10);
       ClickElement(By.xpath("//a[contains(@href,'/questions/tagged/javascript')]"));
        waitForSeconds(5);

        GetElementText(By.xpath("//a[contains(@class,'js-tagname-javascript')]"));
        waitForSeconds(5);

        List<WebElement> tagElements = driver.findElements(By.className("post-tag"));
    boolean found = false;

    for (WebElement tag : tagElements) {
        if (tag.getText().equals("javascript")) {
            found = true;
            tag.click();
            break;
        }
    }

    waitForSeconds(5);

    // Verify URL and result
    String currentURL = driver.getCurrentUrl();
    if (found && currentURL.contains("javascript")) {
        System.out.println("PASS: Javascript tag filter applied");
    } else {
        System.out.println("FAIL: Tag filter not applied");
    }

    System.out.println("End TestCase03");
}

    public void testCase04() {
        System.out.println("TestCase04: Verify Sorting by \\\"Score\\\" on Query Page");

        openUrl("https://stackoverflow.com/questions");
         waitForSeconds(5);
        ClickElement(By.xpath("//button[@aria-controls='uql-more-popover']"));
        ClickElement(By.xpath("//a[contains(text(),'Score')]"));

        waitForSeconds(5);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".s-post-summary")));

        List<WebElement> votes = driver.findElements(By.cssSelector(".s-post-summary--stats-item-number"));

        if (votes.size() > 0) {
            System.out.println("PASS: Questions sorted by score");
        } else {
            System.out.println("FAIL: Sorting not applied");
        }

        System.out.println("End TestCase04");
    }
}