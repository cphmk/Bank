package end2end.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import end2end.base.BasePage;

public class DashboardPage extends BasePage {

    public DashboardPage(Page page) {
        super(page);
    }

    private final Locator depositCard  = page.locator("xpath=//div[@class='action-card'][.//div[@class='action-label' and text()='Indbetal']]");
    private final Locator withdrawCard = page.locator("xpath=//div[@class='action-card'][.//div[@class='action-label' and text()='Hæv']]");
    private final Locator transferCard = page.locator("xpath=//div[@class='action-card'][.//div[@class='action-label' and text()='Overfør']]");

    private final Locator depositAmount = page.locator("xpath=//input[@id='depositAmount']");
    private final Locator depositDesc = page.locator("xpath=//input[@id='depositDesc']");
    private final Locator depositSubmit = page.locator("xpath=//button[text()='Indbetal']");

    private final Locator withdrawAmount = page.locator("xpath=//input[@id='withdrawAmount']");
    private final Locator withdrawDesc = page.locator("xpath=//input[@id='withdrawDesc']");
    private final Locator withdrawSubmit = page.locator("xpath=//button[text()='Hæv']");

    private final Locator transferTo  = page.locator("xpath=//input[@id='transferTo']");
    private final Locator transferAmount = page.locator("xpath=//input[@id='transferAmount']");
    private final Locator transferDesc = page.locator("xpath=//input[@id='transferDesc']");
    private final Locator transferSubmit = page.locator("xpath=//button[text()='Overfør']");

    private final Locator txList = page.locator("xpath=//div[@id='dashTxList']");
    private final Locator txRows = page.locator("xpath=//div[@id='dashTxList']//div[@class='tx-row']");
    private final Locator firstTxName = page.locator("xpath=//div[@id='dashTxList']//div[@class='tx-row'][1]//div[@class='tx-name']");
    private final Locator firstTxAmount = page.locator("xpath=//div[@id='dashTxList']//div[@class='tx-row'][1]//div[contains(@class,'tx-amount')]");

    private final Locator balanceGrid = page.locator("xpath=//div[@id='balanceGrid']");

    private final Locator currencySelect = page.locator("xpath=//select[@id='currencySelect']");
    private final Locator currencyButton = page.locator("xpath=//button[text()='Omregn saldo']");
    private final Locator currencyResult = page.locator("xpath=//div[@id='currencyResult']");

    private final Locator loanNavItem = page.locator("xpath=//a[@id='navLoan']");
    private final Locator loanAmount = page.locator("xpath=//input[@id='loanAmount']");
    private final Locator loanRate = page.locator("xpath=//input[@id='loanRate']");
    private final Locator loanYears = page.locator("xpath=//input[@id='loanYears']");
    private final Locator loanSubmit = page.locator("xpath=//button[text()='Beregn']");
    private final Locator loanMonthly = page.locator("xpath=//div[@id='loanMonthly']");
    private final Locator loanSummary = page.locator("xpath=//div[@id='loanSummary']");

    private final Locator toast = page.locator("xpath=//div[@class='toast success' or @class='toast error']");

    private final Locator logoutButton = page.locator("xpath=//a[contains(.,'Log ud')]");

    public void deposit(double amount, String description) {
        depositCard.click();
        depositAmount.fill(String.valueOf(amount));
        if (description != null) depositDesc.fill(description);
        depositSubmit.click();
    }

    public void withdraw(double amount, String description) {
        withdrawCard.click();
        withdrawAmount.fill(String.valueOf(amount));
        if (description != null) withdrawDesc.fill(description);
        withdrawSubmit.click();
    }

    public void transfer(String toAccountId, double amount, String description) {
        transferCard.click();
        transferTo.fill(toAccountId);
        transferAmount.fill(String.valueOf(amount));
        if (description != null) transferDesc.fill(description);
        transferSubmit.click();
    }

    public String convertCurrency(String currency) {
        currencySelect.selectOption(currency);
        currencyButton.click();
        wait(1000);
        currencyResult.waitFor();
        return currencyResult.innerText();
    }

    public String calculateLoan(double amount, double rate, int years, boolean testingErrorMessage) {
        loanNavItem.click();
        loanAmount.fill(String.valueOf(amount));
        loanRate.fill(String.valueOf(rate));
        loanYears.fill(String.valueOf(years));
        loanSubmit.click();
        if(!testingErrorMessage) loanSummary.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return loanMonthly.innerText();
    }

    public String getToastMessage() {
        toast.last().waitFor();
        return toast.last().innerText().replace("✓", "").replace("✕", "").trim();
    }

    public boolean isToastVisible() {
        return toast.last().isVisible();
    }

    public int getTransactionCount() {
        txList.waitFor();
        return txRows.count();
    }

    public String getFirstTransactionName() {
        txRows.first().waitFor();
        return firstTxName.innerText();
    }

    public String getFirstTransactionAmount() {
        txRows.first().waitFor();
        return firstTxAmount.innerText();
    }

    public boolean isBalanceVisible() {
        balanceGrid.waitFor();
        return balanceGrid.isVisible();
    }

    public void logout() {
        logoutButton.click();
    }
}
