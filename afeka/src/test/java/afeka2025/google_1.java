package afeka2025;

import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.internal.TextListener;
import org.junit.runner.JUnitCore;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class google_1 {
	private WebDriver driver;
	  private Map<String, Object> vars;
	  JavascriptExecutor js;
	  @Before
	  public void setUp() {
	   
		//System.setProperty("webdriver.chrome.driver"
			//	,"C:\\Users\\acer\\Downloads\\chromedriver_win32\\chromedriver.exe");
	    driver = new ChromeDriver();
	    js = (JavascriptExecutor) driver;
	    vars = new HashMap<String, Object>();
	  }
	  @After
	  public void tearDown() {
//		  driver.quit();
	  }

	  
	 
	  @Test
	  public void untitled() {
	    // Test name: Untitled
	    // Step # | name | target | value
	    // 1 | open | / | 
	    driver.get("https://the-internet.herokuapp.com/checkboxes/");
	    // 2 | setWindowSize | 1024x670 | 
	    driver.manage().window().setSize(new Dimension(1024, 670));
	    // 3 | type | name=q | hermelin
	    //driver.findElement(By.xpath("//*[@id='checkboxes']/input[1]"));   
	    // 4 | sendKeys | name=q | ${KEY_ENTER}
	    driver.findElement(By.xpath("//*[@id='checkboxes']/input[1]")).click();
	    
	    // 3 | type | name=q | hermelin
//	    driver.findElement(By.name("password")).sendKeys("secret_sauce");   
//	    // 4 | sendKeys | name=q | ${KEY_ENTER}
//	    driver.findElement(By.name("password")).sendKeys(Keys.ENTER);
	    
	    
	  }


	public static void main(String args[]) {
		  JUnitCore junit = new JUnitCore();
		  junit.addListener(new TextListener(System.out));
		  org.junit.runner.Result result = junit.run(GoogleSearch.class); // Replace "SampleTest" with the name of your class
		  if (result.getFailureCount() > 0) {
		    System.out.println("Test failed.");
		    System.exit(1);
		  } else {
		    System.out.println("Test finished successfully.");
		    System.exit(0);
		  }
		}
}
