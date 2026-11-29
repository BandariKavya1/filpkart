package demo.wrappers;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Wrappers {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void openUrl(String url) {
        driver.get(url);
    }

    public void closeLoginPopupIfPresent() {
        List<WebElement> closeButtons = driver.findElements(
            By.xpath("//button[contains(text(),'✕') or contains(text(),'X')]")
        );

        if (!closeButtons.isEmpty()) {
            closeButtons.get(0).click();
        }
    }

    public void searchProduct(String product) {
        By searchBox = By.cssSelector("input[name='q']");
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchBox));

        input.clear();
        input.sendKeys(product);
        input.sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div[data-id]")));
    }

    public void sortByPopularity() {
        By popularity = By.xpath("//*[normalize-space()='Popularity']");

        wait.until(ExpectedConditions.elementToBeClickable(popularity)).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div[data-id]")));
    }

    public void selectFourStarsAndAbove() {
        By ratingFilter = By.xpath(
            "//*[contains(normalize-space(),'4') and contains(normalize-space(),'above')]"
        );

        wait.until(ExpectedConditions.elementToBeClickable(ratingFilter)).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div[data-id]")));
    }

    public int getCountOfProductsWithRatingAtMostFour() {
        int count = 0;
        int numberOfCards = getProductCards().size();

        for (int index = 0; index < numberOfCards; index++) {
            String cardText = getCardTextAtIndex(index);
            double rating = extractRating(cardText);

            if (rating > 0 && rating <= 4.0) {
                count++;
            }
        }

        return count;
    }

    public List<ProductDetails> getProductsWithDiscountGreaterThan(int discountLimit) {
        List<ProductDetails> matchedProducts = new ArrayList<>();

        for (WebElement card : getProductCards()) {
            String cardText = card.getText();
            int discount = extractDiscount(cardText);

            if (discount > discountLimit) {
                String title = getProductTitle(card);
                matchedProducts.add(new ProductDetails(title, "", 0, discount));
            }
        }

        return matchedProducts;
    }

    public List<ProductDetails> getTopProductsByReviews(int limit) {
        List<ProductDetails> products = new ArrayList<>();

        for (WebElement card : getProductCards()) {
            String title = getProductTitle(card);
            String imageUrl = getImageUrl(card);
            int reviews = extractReviews(card.getText());

            if (!title.isEmpty() && !imageUrl.isEmpty()) {
                products.add(new ProductDetails(title, imageUrl, reviews, 0));
            }
        }

        products.sort(Comparator.comparingInt(ProductDetails::getReviews).reversed());

        return products.subList(0, Math.min(limit, products.size()));
    }

    private List<WebElement> getProductCards() {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div[data-id]")));
        return driver.findElements(By.cssSelector("div[data-id]"));
    }

    private String getCardTextAtIndex(int index) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                List<WebElement> cards = getProductCards();

                if (index < cards.size()) {
                    return cards.get(index).getText();
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }

        return "";
    }

    private String getProductTitle(WebElement card) {
        String title = getTextFromCard(
            card,
            "div.KzDlHZ, a.WKTcLC, div._4rR01T, a.s1Q9rs"
        );

        if (!title.isEmpty()) {
            return title;
        }

        List<WebElement> titleLinks = card.findElements(By.cssSelector("a[title]"));

        if (!titleLinks.isEmpty()) {
            return titleLinks.get(0).getAttribute("title");
        }

        String cardText = card.getText();

        if (!cardText.isEmpty()) {
            return cardText.split("\\R")[0];
        }

        return "";
    }

    private String getImageUrl(WebElement card) {
        List<WebElement> images = card.findElements(By.cssSelector("img[src]"));

        if (images.isEmpty()) {
            return "";
        }

        return images.get(0).getAttribute("src");
    }

    private String getTextFromCard(WebElement card, String selectors) {
        for (String selector : selectors.split(",")) {
            List<WebElement> elements = card.findElements(By.cssSelector(selector.trim()));

            if (!elements.isEmpty() && !elements.get(0).getText().trim().isEmpty()) {
                return elements.get(0).getText().trim();
            }
        }

        return "";
    }

    private double extractRating(String value) {
        Matcher matcher = Pattern.compile(
            "(?m)^\\s*([0-5](?:\\.\\d)?)\\s*(?:★)?\\s*$"
        ).matcher(value);

        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }

        return 0;
    }

    private int extractDiscount(String value) {
        Matcher matcher = Pattern.compile(
            "(\\d{1,2})\\s*%\\s*off",
            Pattern.CASE_INSENSITIVE
        ).matcher(value);

        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }

        return 0;
    }

    private int extractReviews(String reviewText) {
        Matcher matcher = Pattern.compile(
            "(?:[\\d,]+\\s*Ratings\\s*&\\s*)?([\\d,]+)\\s*Reviews",
            Pattern.CASE_INSENSITIVE
        ).matcher(reviewText);

        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1).replace(",", ""));
        }

        return 0;
    }

    public static class ProductDetails {
        private final String title;
        private final String imageUrl;
        private final int reviews;
        private final int discount;

        public ProductDetails(String title, String imageUrl, int reviews, int discount) {
            this.title = title;
            this.imageUrl = imageUrl;
            this.reviews = reviews;
            this.discount = discount;
        }

        public String getTitle() {
            return title;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public int getReviews() {
            return reviews;
        }

        public int getDiscount() {
            return discount;
        }
    }
}