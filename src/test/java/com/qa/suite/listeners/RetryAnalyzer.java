package com.qa.suite.listeners;

import com.qa.suite.config.ConfigReader;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Re-runs a failed test up to retry.count extra times. */
public class RetryAnalyzer implements IRetryAnalyzer {
    private final int maxRetries = ConfigReader.getInt("retry.count");
    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempt < maxRetries) {
            attempt++;
            System.out.printf("[RETRY] %s failed - attempt %d of %d%n", result.getName(), attempt, maxRetries);
            return true;
        }
        return false;
    }
}
