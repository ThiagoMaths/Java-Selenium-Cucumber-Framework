package com.tutorialsninja.automation.stepdef;

import com.tutorialsninja.automation.base.Base;
import com.tutorialsninja.automation.config.PropertyFileReader;
import com.tutorialsninja.automation.framework.Browser;

import com.tutorialsninja.automation.framework.DriverManager;
import com.tutorialsninja.automation.utils.SQLiteHandler;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Duration;
import java.io.IOException;
import com.tutorialsninja.automation.fixtures.LocalStorefront;

public class Hooks {
    private static Logger log = LoggerFactory.getLogger(Hooks.class);
    private LocalStorefront fixture;
    private String previousUrl;

    @Before
    public void setUp(Scenario scenario) throws IOException {

        log.info("Scenario Started: {}", scenario.getName());
        if (scenario.getSourceTagNames().contains("@local")) {
            previousUrl = System.getProperty("app.url");
            fixture = new LocalStorefront();
            System.setProperty("app.url", fixture.url());
        }
        Base.reader = new PropertyFileReader();
        String browser = Base.reader.getBrowser();
        WebDriver driver = Browser.startBrowser(browser);
        DriverManager.setDriver(driver);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Base.reader.getPageLoadTimeOut()));
        DriverManager.getDriver().manage().window().maximize();
        SQLiteHandler.getConnection();
    }

    @After
    public void closeBrowser(Scenario scenario) {

        if (scenario.isFailed()) {
            try {

                final byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", scenario.getName());

            } catch (final Exception e) {
                log.error("Error while screenshot: {}", e.getMessage(), e);
            }
        }

        log.info("Scenario Completed: {}", scenario.getName());
        log.info("Scenario Status is: {}", scenario.getName());

        try {
            DriverManager.quitDriver();
        } finally {
            if (fixture != null) {
                fixture.close();
                if (previousUrl == null) System.clearProperty("app.url");
                else System.setProperty("app.url", previousUrl);
            }
        }
    }

}
