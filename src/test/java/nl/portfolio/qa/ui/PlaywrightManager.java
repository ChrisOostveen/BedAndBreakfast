package nl.portfolio.qa.ui;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import nl.portfolio.qa.config.ConfigReader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PlaywrightManager {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    public void startBrowser() {
        if (context != null) {
            return;
        }
        playwright = Playwright.create();

        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(ConfigReader.isHeadless())
                .setSlowMo(ConfigReader.getSlowMo());

        Path systemChromium = Paths.get("/usr/bin/chromium");
        if (Files.exists(systemChromium)) {
            launchOptions.setExecutablePath(systemChromium);
        }

        browser = playwright.chromium().launch(launchOptions);
        context = browser.newContext(
                new Browser.NewContextOptions()
                        .setBaseURL(ConfigReader.getBaseUrl())
                        .setViewportSize(1440, 900)
        );
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true));
        page = context.newPage();
        page.navigate("/");
    }

    public Page getPage() {
        if (page == null) {
            startBrowser();
        }
        return page;
    }

    public APIRequestContext getApiRequestContext() {
        if (context == null) {
            startBrowser();
        }
        return context.request();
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
            context = null;
        }
        if (browser != null) {
            browser.close();
            browser = null;
        }
        if (playwright != null) {
            playwright.close();
            playwright = null;
        }
        page = null;
    }
}
