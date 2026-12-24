package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ChatbotPage extends BasePage {

    // Locators מבוססים על ה-HTML האמיתי
    private By chatbotTab = By.xpath("//button[text()='Chatbot']");
    private By chatInput = By.id("chat-input");
    private By sendBtn = By.id("send-button");
    private By clearBtn = By.xpath("//button[contains(.,'Clear')]");
    private By downloadBtn = By.xpath("//button[contains(.,'Download')]");
    private By lastResponse = By.xpath("(//div[contains(@class,'bg-slate-100') and not(contains(.,'Joke Selection'))])[last()]");
    
    public ChatbotPage(WebDriver driver) {
        super(driver);
    }

    public void openChatbotTab() {
        click(chatbotTab);
    }

    public void sendMessage(String message) {
        writeText(chatInput, message);
        click(sendBtn);
    }

    public String getLastBotResponse() {
        return readText(lastResponse);
    }

    public void clickClearHistory() {
        click(clearBtn);
    }

    public void clickDownloadHistory() {
        click(downloadBtn);
    }
}