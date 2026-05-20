package end2end.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import end2end.base.BasePage;

public class DashboardPage extends BasePage {

    public DashboardPage(Page page) {
        super(page);
    }

    // Quick actions
    private final Locator depositCard = page.locator("xpath=//div[@class='action-card'][.//div[@class='action-label' and text()='Indbetal']]");
    private final Locator withdrawCard = page.locator("xpath=//div[@class='action-card'][.//div[@class='action-label' and text()='Hæv']]");
    private final Locator transferCard = page.locator("xpath=//div[@class='action-card'][.//div[@class='action-label' and text()='Overfør']]");
    private final Locator loanCard = page.locator("xpath=//div[@class='action-card'][.//div[@class='action-label' and text()='Låneberegner']]");

    // Deposit modal
    private final Locator depositAmount = page.locator("xpath=//input[@id='depositAmount']");
    private final Locator depositDesc = page.locator("xpath=//input[@id='depositDesc']");
    private final Locator depositSubmit = page.locator("xpath=//button[text()='Indbetal']");

    // Withdraw modal
    private final Locator withdrawAmount = page.locator("xpath=//input[@id='withdrawAmount']");
    private final Locator withdrawDesc = page.locator("xpath=//input[@id='withdrawDesc']");
    private final Locator withdrawSubmit = page.locator("xpath=//button[text()='Hæv']");

    // Transfer modal
    private final Locator transferTo = page.locator("xpath=//input[@id='transferTo']");
    private final Locator transferAmount = page.locator("xpath=//input[@id='transferAmount']");
    private final Locator transferDesc = page.locator("xpath=//input[@id='transferDesc']");
    private final Locator transferSubmit = page.locator("xpath=//button[text()='Overfør']");

    // Currency converter
    private final Locator currencySelect = page.locator("xpath=//select[@id='currencySelect']");
    private final Locator currencyButton = page.locator("xpath=//button[text()='Omregn saldo']");
    private final Locator currencyResult = page.locator("xpath=//div[@id='currencyResult']");

    // Loan calculator
    private final Locator loanNavItem  = page.locator("xpath=//a[@id='navLoan']");
    private final Locator loanAmount = page.locator("xpath=//input[@id='loanAmount']");
    private final Locator loanRate = page.locator("xpath=//input[@id='loanRate']");
    private final Locator loanYears = page.locator("xpath=//input[@id='loanYears']");
    private final Locator loanSubmit = page.locator("xpath=//button[text()='Beregn']");
    private final Locator loanMonthly = page.locator("xpath=//div[@id='loanMonthly']");

    private final Locator logoutButton = page.locator("xpath=//a[contains(.,'Log ud')]");

    public void deposit(double amount, String description) {
        depositCard.click();
        depositAmount.fill(String.valueOf(amount));
        if(description != null) depositDesc.fill(description);
        depositSubmit.click();
    }

    public void withdraw(double amount, String description) {
        withdrawCard.click();
        withdrawAmount.fill(String.valueOf(amount));
        if(description != null) withdrawDesc.fill(description);
        withdrawSubmit.click();
    }

    public void transfer(String toAccountId, double amount, String description) {
        transferCard.click();
        transferTo.fill(toAccountId);
        transferAmount.fill(String.valueOf(amount));
        if(description != null) transferDesc.fill(description);
        transferSubmit.click();
    }

    public String convertCurrency(String currency) {
        currencySelect.selectOption(currency);
        currencyButton.click();
        currencyResult.waitFor();
        return currencyResult.innerText();
    }

    public String calculateLoan(double amount, double rate, int years) {
        loanNavItem.click();
        loanAmount.fill(String.valueOf(amount));
        loanRate.fill(String.valueOf(rate));
        loanYears.fill(String.valueOf(years));
        loanSubmit.click();
        loanMonthly.waitFor();
        return loanMonthly.innerText();
    }

    public void logout() {
        logoutButton.click();
    }
}
