package end2end.base;

import com.microsoft.playwright.Page;
import end2end.pages.AdminPage;
import end2end.pages.AuthPage;
import end2end.pages.DashboardPage;
import org.testng.annotations.*;
import io.qameta.allure.Allure;
import org.testng.ITestResult;
import java.io.ByteArrayInputStream;

public class BaseTest {

    private static final ThreadLocal<AuthPage> authPage = new ThreadLocal<>();
    private static final ThreadLocal<DashboardPage> dashboardPage = new ThreadLocal<>();
    private static final ThreadLocal<AdminPage> adminPage = new ThreadLocal<>();

    @BeforeClass
    public void launchBrowser() {
        PlaywrightFactory.initBrowser();
    }

    @BeforeMethod
    public void setUp() {
        PlaywrightFactory.initPage();
        authPage.remove();
        dashboardPage.remove();
        adminPage.remove();
    }

    @AfterMethod
    public void closePage(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            Page page = PlaywrightFactory.getPage();
            if (page != null) {
                byte[] screenshot = page.screenshot(
                        new Page.ScreenshotOptions().setFullPage(true)
                );
                Allure.addAttachment(
                        "Screenshot – " + result.getName(),
                        "image/png",
                        new ByteArrayInputStream(screenshot),
                        "png"
                );
            }
        }
        PlaywrightFactory.teardownPage();
    }

    @AfterClass
    public void closeBrowser() {
        PlaywrightFactory.teardownBrowser();
    }

    protected AuthPage getAuthPage() {
        if (authPage.get() == null) authPage.set(new AuthPage(PlaywrightFactory.getPage()));
        return authPage.get();
    }

    protected DashboardPage getDashboardPage() {
        if (dashboardPage.get() == null) dashboardPage.set(new DashboardPage(PlaywrightFactory.getPage()));
        return dashboardPage.get();
    }

    protected AdminPage getAdminPage() {
        if (adminPage.get() == null) adminPage.set(new AdminPage(PlaywrightFactory.getPage()));
        return adminPage.get();
    }
}
