package end2end.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import end2end.base.BasePage;

public class DashboardPage extends BasePage {
    public DashboardPage(Page page) {
        super(page);
    }

    private Locator quickActions(String action) {
        return page.locator("xpath=//div[@class='action-label' and contains(text(),'" + action + "')]");
    }
    private final Locator depositAmountField = page.locator("xpath=//input[@id='depositAmount']");
    private final Locator depositAmountButton = page.locator("xpath=//button[contains(text(),'Indbetal')]");

    public void deposit(double amount) {
        quickActions("Indbetal").click();
        depositAmountField.fill(String.valueOf(amount));

        depositAmountButton.click();
    }

}
