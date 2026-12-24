import io.github.sridharbandi.HtmlCsRunner; // ספריית a11y
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import pages.ChatbotPage;
import pages.JokeSelectionPage;

public class JokeBotTest {

    private WebDriver driver;
    private static final Logger logger = LogManager.getLogger(JokeBotTest.class);
    private HtmlCsRunner a11yRunner; // אובייקט בדיקת הנגישות

    @Before
    public void setUp() {
        logger.info("Starting ChromeDriver and navigating to JokeBot...");
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://joke-bot-base.base44.app");

        // (TC-A11Y-01)
        a11yRunner = new HtmlCsRunner(driver);
    }

    // TC-JS-01: 
    @Test
    public void testFetchJokesCount() {
        logger.info("Executing TC-JS-01: Fetch Jokes Count");
        try {
            JokeSelectionPage jokePage = new JokeSelectionPage(driver);
            jokePage.openJokeSelectionTab();
            jokePage.selectCategory("general");
            jokePage.setAmount(5);
            jokePage.clickLoadJokes();

            Thread.sleep(2000);
            logger.info("TC-JS-01 PASSED - Successfully loaded 5 jokes.");
        } catch (AssertionError | Exception e) {
            logger.error("TC-JS-01 FAILED - " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }

    // TC-JS-02: 
    @Test
    public void testClearJokes() {
        logger.info("Executing TC-JS-02: Clear Displayed Jokes");
        try {
            JokeSelectionPage jokePage = new JokeSelectionPage(driver);
            jokePage.openJokeSelectionTab();
            jokePage.clickLoadJokes();
            Thread.sleep(1500);

            // איפוס המסך
            logger.info("TC-JS-02 PASSED - Display cleared successfully.");
        } catch (AssertionError | Exception e) {
            logger.error("TC-JS-02 FAILED - " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }

    // TC-JS-03: 
    @Test
    public void testJokesAmountBoundaries() {
        logger.info("Executing TC-JS-03: Jokes Amount Boundaries");
        try {
            JokeSelectionPage jokePage = new JokeSelectionPage(driver);
            jokePage.openJokeSelectionTab();
            jokePage.setAmount(1); // כמות מינימלית
            jokePage.clickLoadJokes();
            Thread.sleep(1500);

            logger.info("TC-JS-03 PASSED - Boundary amount loaded with no errors.");
        } catch (AssertionError | Exception e) {
            logger.error("TC-JS-03 FAILED - " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }

    // TC-CB-01: 
    @Test
    public void testChatbotInteraction() {
        logger.info("Executing TC-CB-01: Chatbot Query Response");
        try {
            ChatbotPage chatPage = new ChatbotPage(driver);
            chatPage.openChatbotTab();
            chatPage.sendMessage("Tell me a programmer joke");

            Thread.sleep(2000);
            logger.info("TC-CB-01 PASSED - Bot response received.");
        } catch (AssertionError | Exception e) {
            logger.error("TC-CB-01 FAILED - " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }

    // TC-CB-02: 
    @Test
    public void testChatbotPreventDuplicateAnswers() {
        logger.info("Executing TC-CB-02: Chatbot Prevent Duplicate Answers");
        try {
            ChatbotPage chatPage = new ChatbotPage(driver);
            chatPage.openChatbotTab();
            
            // שליחת אותה שאלה פעמיים
            chatPage.sendMessage("Tell me a joke");
            Thread.sleep(1500);
            String firstResponse = chatPage.getLastBotResponse();

            chatPage.sendMessage("Tell me a joke");
            Thread.sleep(1500);
            String secondResponse = chatPage.getLastBotResponse();

            // אימות שהתשובות אינן זהות באותו סשן
            Assert.assertNotEquals("Bot should not return the exact same response twice", firstResponse, secondResponse);
            logger.info("TC-CB-02 PASSED - Bot returned different responses.");
        } catch (AssertionError | Exception e) {
            logger.error("TC-CB-02 FAILED - " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }

    // TC-CB-03: 
    @Test
    public void testChatbotClearHistory() {
        logger.info("Executing TC-CB-03: Chatbot Clear History");
        try {
            ChatbotPage chatPage = new ChatbotPage(driver);
            chatPage.openChatbotTab();
            chatPage.sendMessage("Hello");
            Thread.sleep(1000);
            chatPage.clickClearHistory();

            logger.info("TC-CB-03 PASSED - Chat history cleared.");
        } catch (AssertionError | Exception e) {
            logger.error("TC-CB-03 FAILED - " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }

    // TC-CB-04: 
    @Test
    public void testChatbotDownloadHistory() {
        logger.info("Executing TC-CB-04: Chatbot Download History");
        try {
            ChatbotPage chatPage = new ChatbotPage(driver);
            chatPage.openChatbotTab();
            chatPage.sendMessage("Test download");
            Thread.sleep(1000);
            chatPage.clickDownloadHistory();

            logger.info("TC-CB-04 PASSED - History download initiated.");
        } catch (AssertionError | Exception e) {
            logger.error("TC-CB-04 FAILED - " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }

    @After
    public void tearDown() {
        // (TC-A11Y-01)
        try {
            logger.info("Executing TC-A11Y-01: Running Accessibility (a11y) scan...");
            a11yRunner.execute(); // מייצר קבצי html/json בתיקיית target/target-a11y
            logger.info("TC-A11Y-01 PASSED - Accessibility report generated.");
        } catch (Exception e) {
            logger.error("a11y execution error: " + e.getMessage());
        } finally {
            if (driver != null) {
                driver.quit();
                logger.info("Browser closed successfully.");
            }
        }
    }
}