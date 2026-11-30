package com.tutorialsninja.automation.framework;

import java.lang.reflect.Proxy;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import static org.junit.Assert.*;

public class DriverManagerTest {
    @Test
    public void removesStaleReferenceWhenBrowserQuitFails() {
        WebDriver failingBrowser = (WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(), new Class<?>[]{WebDriver.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("quit")) throw new WebDriverException("Simulated closed session");
                    return null;
                });
        DriverManager.setDriver(failingBrowser);
        try {
            DriverManager.quitDriver();
            fail("Quit failure must propagate");
        } catch (WebDriverException expected) {
            assertNull("A closed browser must not leak into the next scenario", DriverManager.getDriver());
        }
    }

    @Test
    public void cleanupWithoutBrowserIsSafeToRepeat() {
        DriverManager.quitDriver();
        DriverManager.quitDriver();
        assertNull(DriverManager.getDriver());
    }
}
