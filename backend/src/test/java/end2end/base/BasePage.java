package end2end.base;

import com.microsoft.playwright.Page;

public abstract class BasePage {
    protected Page page;
    public BasePage(Page page) {
        this.page = page;
    }

    public void wait(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {}
    }
}
