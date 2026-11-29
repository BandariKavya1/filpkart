package demo.wrappers;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Wrappers {
    private final WebDriver driver;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
    }

    public void openUrl(String url) {
        driver.get(url);
    }

    public void closeLoginPopupIfPresent() {
        List<WebElement> closeButtons = driver.findElements(By.xpath("//button[contains(text(),'✕') or contains(text(),'X')]"));
        if (!closeButtons.isEmpty()) {
            closeButtons.get(0).click();
        }
    }

    public void searchProduct(String product) {
        WebElement input = driver.findElement(By.cssSelector("input[name='q']"));
        input.clear();
        input.sendKeys(product);
        input.sendKeys(Keys.ENTER);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div[data-id]")));
    }

    public void sortByPopularity() {
        driver.findElement(By.xpath("//*[normalize-space()='Popularity']")).click();
        driver.findElement(By.cssSelector("div[data-id]"));
    }

    public void selectFourStarsAndAbove() {
        driver.findElement(By.xpath("//*[contains(normalize-space(),'4') and contains(normalize-space(),'above')]")).click();
        driver.findElement(By.cssSelector("div[data-id]"));
    }

    public int getCountOfProductsWithRatingAtMostFour() {
        int count = 0;
        int numberOfCards = getProductCards().size();
        for (int index = 0; index < numberOfCards; index++) {
            double rating = getRating(getCardTextAtIndex(index));
            if (rating > 0 && rating <= 4.0) {
                count++;
            }
        }
        return count;
    }

    public List<ProductDetails> getProductsWithDiscountGreaterThan(int discountLimit) {
        List<ProductDetails> products = new ArrayList<>();
        for (WebElement card : getProductCards()) {
            int discount = getDiscount(card.getText());
            if (discount > discountLimit) {
                products.add(new ProductDetails(getProductTitle(card), "", 0, discount));
            }
        }
        return products;
    }

    public List<ProductDetails> getTopProductsByReviews(int limit) {
        List<ProductDetails> products = new ArrayList<>();
        for (WebElement card : getProductCards()) {
            String title = getProductTitle(card);
            String imageUrl = getImageUrl(card);
            if (!title.isEmpty() && !imageUrl.isEmpty()) {
                products.add(new ProductDetails(title, imageUrl, getReviewCount(card.getText()), 0));
            }
        }
        products.sort(Comparator.comparingInt(ProductDetails::getReviews).reversed());
        return products.subList(0, Math.min(limit, products.size()));
    }

    private List<WebElement> getProductCards() {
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
        List<WebElement> titles = card.findElements(By.cssSelector("div.KzDlHZ, a.WKTcLC, div._4rR01T, a.s1Q9rs, a[title]"));
        if (!titles.isEmpty()) {
            String title = titles.get(0).getText();
            if (!title.isEmpty()) {
                return title;
            }
            return titles.get(0).getAttribute("title");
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

    private double getRating(String text) {
        String[] values = text.replace('★', ' ').split(" ");
        for (String value : values) {
            try {
                double rating = Double.parseDouble(value.trim());
                if (rating >= 1.0 && rating <= 5.0) {
                    return rating;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return 0;
    }

    private int getDiscount(String text) {
        int percentIndex = text.indexOf('%');
        if (percentIndex < 1) {
            return 0;
        }
        String digits = "";
        for (int index = percentIndex - 1; index >= 0; index--) {
            char value = text.charAt(index);
            if (!Character.isDigit(value)) {
                break;
            }
            digits = value + digits;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private int getReviewCount(String text) {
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
