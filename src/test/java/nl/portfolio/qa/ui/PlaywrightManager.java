package nl.portfolio.qa.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import nl.portfolio.qa.config.ConfigReader;

import java.nio.file.Path;

public class PlaywrightManager {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    public void startBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(ConfigReader.isHeadless())
                        .setSlowMo(ConfigReader.getSlowMo())
        );
        context = browser.newContext(
                new Browser.NewContextOptions()
                        .setBaseURL(ConfigReader.getBaseUrl())
                        .setViewportSize(1440, 900)
        );
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true));
        page = context.newPage();
    }

    public Page getPage() {
        if (page == null) {
            throw new IllegalStateException("Playwright Page has not been initialized. Ensure @ui or @hybrid tag is present.");
        }
        return page;
    }

    public byte[] takeScreenshot() {
        if (page == null) {
            return new byte[0];
        }
        return page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
    }

    public void stopBrowser(boolean failed, Path traceOutputPath) {
        if (context != null) {
            if (failed && traceOutputPath != null) {
                context.tracing().stop(new Tracing.StopOptions().setPath(traceOutputPath));
            } else {
                context.tracing().stop();
            }
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
