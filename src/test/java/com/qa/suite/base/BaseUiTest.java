package com.qa.suite.base;

import com.qa.suite.config.ConfigReader;
import com.qa.suite.driver.DriverFactory;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class BaseUiTest {

    /**
     * Always fetch the driver of the CURRENT thread. Never keep it in a field:
     * with parallel execution one test-class instance is shared by all threads.
     */
    protected WebDriver driver() {
        return DriverFactory.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        WebDriver d = DriverFactory.init();
        d.get(ConfigReader.get("ui.base.url"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver d = DriverFactory.get();
        // SKIP is included because a test that will be retried is reported as SKIP
        boolean failed = result.getStatus() == ITestResult.FAILURE || result.getStatus() == ITestResult.SKIP;
        if (failed && d != null) {
            try {
                byte[] png = ((TakesScreenshot) d).getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment("Failure screenshot", "image/png", new ByteArrayInputStream(png), "png");

                Path dest = Path.of("target", "screenshots", result.getName() + "_" + System.currentTimeMillis() + ".png");
                Files.createDirectories(dest.getParent());
                Files.write(dest, png);
            } catch (Exception e) {
                System.err.println("Screenshot failed: " + e.getMessage());
            }
        }
        DriverFactory.quit();
    }
}