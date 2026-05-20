package end2end.base;

import com.microsoft.playwright.*;
import end2end.pages.AuthPage;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

public class BaseTest {
    private final String url = "http://localhost:3000";
    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    private AuthPage authPage;

    @BeforeClass
    public void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false)
        );
    }

    @BeforeMethod
    public void createContextAndPage() {
        context = browser.newContext(new Browser.NewContextOptions()
                .setBaseURL(url)
                .setViewportSize(1280, 720)
        );
        page = context.newPage();
        page.navigate(url);
    }

    @AfterMethod
    public void closeContext() {
        context.close();
    }

    @AfterClass
    public void closeBrowser() {
        browser.close();
        playwright.close();
    }

    protected AuthPage getAuthPage() {
        if (authPage == null) authPage = new AuthPage(page);
        return authPage;
    }
}
