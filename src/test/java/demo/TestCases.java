package demo;

import java.util.List;
import java.util.logging.Level;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import demo.wrappers.Wrappers;
import demo.wrappers.Wrappers.ProductDetails;

public class TestCases {
    ChromeDriver driver;
    Wrappers wrappers;

    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");
        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");
        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wrappers = new Wrappers(driver);
    }

    // Finds popular washing machines rated four stars or lower.
    @Test
    public void testCase01() {
        wrappers.openUrl("https://www.flipkart.com/");
        wrappers.closeLoginPopupIfPresent();
        wrappers.searchProduct("Washing Machine");
        wrappers.sortByPopularity();
        int productCount = wrappers.getCountOfProductsWithRatingAtMostFour();
        System.out.println("Count of Washing Machines with rating less than or equal to 4: " + productCount);
    }

    // Prints iPhones discounted by more than seventeen percent.
    @Test
    public void testCase02() {
        wrappers.openUrl("https://www.flipkart.com/");
        wrappers.closeLoginPopupIfPresent();
        wrappers.searchProduct("iPhone");
        List<ProductDetails> products = wrappers.getProductsWithDiscountGreaterThan(17);
        for (ProductDetails product : products) {
            System.out.println("Title: " + product.getTitle() + " | Discount: " + product.getDiscount() + "%");
        }
    }

    // Prints five highly reviewed coffee mugs with their image URLs.
    @Test
    public void testCase03() {
        wrappers.openUrl("https://www.flipkart.com/");
        wrappers.closeLoginPopupIfPresent();
        wrappers.searchProduct("Coffee Mug");
        wrappers.selectFourStarsAndAbove();
        List<ProductDetails> products = wrappers.getTopProductsByReviews(5);
        for (ProductDetails product : products) {
            System.out.println("Title: " + product.getTitle() + " | Image URL: " + product.getImageUrl() + " | Reviews: " + product.getReviews());
        }
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();
    }
}
