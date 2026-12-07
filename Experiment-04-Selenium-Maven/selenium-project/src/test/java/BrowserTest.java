import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class BrowserTest {

    @Test
    public void testWebsite() {

        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("-headless");

        WebDriver driver = new FirefoxDriver(options);

        try {
            driver.get("https://example.com");

            assertEquals("Example Domain", driver.getTitle());

            System.out.println("Test Passed");

        } finally {
            driver.quit();
        }
    }
}
