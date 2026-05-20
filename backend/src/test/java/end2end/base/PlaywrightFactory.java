package end2end.base;

import com.microsoft.playwright.*;


public class PlaywrightFactory {
    private static final ThreadLocal<Playwright> playwright = new ThreadLocal<>();
    private static final ThreadLocal<Browser> browser = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> context = new ThreadLocal<>();
    private static final ThreadLocal<Page> page = new ThreadLocal<>();

    public static BrowserContext getContext() { return context.get(); }
    public static Page getPage() { return page.get(); }

    public static void initBrowser() {
        Playwright pw = Playwright.create();
        Browser br    = pw.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        playwright.set(pw);
        browser.set(br);
    }

    public static void initPage() {
        BrowserContext ctx = browser.get().newContext(new Browser.NewContextOptions()
                .setBaseURL("http://localhost:3000")
                .setViewportSize(1280, 720)
        );
        Page pg = ctx.newPage();
        pg.navigate("http://localhost:3000");
        context.set(ctx);
        page.set(pg);
    }

    public static void teardownPage() {
        if (context.get() != null) { context.get().close(); context.remove(); }
        page.remove();
    }

    public static void teardownBrowser() {
        if (browser.get()    != null) { browser.get().close();    browser.remove(); }
        if (playwright.get() != null) { playwright.get().close(); playwright.remove(); }
    }
}
