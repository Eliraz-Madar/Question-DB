package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import java.util.List;

public class JokeSelectionPage extends BasePage {

    // Locators מבוססים על ה-HTML האמיתי
    private By jokeSelectionTab = By.xpath("//button[contains(text(),'Joke Selection')]");
    private By categorySelect = By.id("category-dropdown");
    private By amountInput = By.id("joke-count-input");
    private By loadJokesBtn = By.id("load-jokes-button");
    private By jokeCards = By.cssSelector(".joke-card, div.border.rounded-xl"); // מזהה קילס/כרטיס בדיחה

    public JokeSelectionPage(WebDriver driver) {
        super(driver);
    }

    public void openJokeSelectionTab() {
        click(jokeSelectionTab);
    }

    public void selectCategory(String category) {
        Select select = new Select(driver.findElement(categorySelect));
        select.selectByVisibleText(category);
    }

    public void setAmount(int amount) {
        writeText(amountInput, String.valueOf(amount));
    }

    public void clickLoadJokes() {
        click(loadJokesBtn);
    }

    public int getDisplayedJokesCount() {
        List<WebElement> jokes = driver.findElements(jokeCards);
        return jokes.size();
    }
}