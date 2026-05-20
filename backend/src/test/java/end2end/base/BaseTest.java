package end2end.base;

import com.microsoft.playwright.*;
import end2end.pages.AdminPage;
import end2end.pages.AuthPage;
import end2end.pages.DashboardPage;
import org.testng.annotations.*;

public class BaseTest {

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    private AuthPage authPage;
    private DashboardPage dashboardPage;
    private AdminPage adminPage;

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
                .setBaseURL("http://localhost:3000")
                .setViewportSize(1280, 720)
        );
        page = context.newPage();
        page.navigate("http://localhost:3000");

        authPage = null;
        dashboardPage = null;
        adminPage = null;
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

    protected DashboardPage getDashboardPage() {
        if (dashboardPage == null) dashboardPage = new DashboardPage(page);
        return dashboardPage;
    }

    protected AdminPage getAdminPage() {
        if (adminPage == null) adminPage = new AdminPage(page);
        return adminPage;
    }
}
