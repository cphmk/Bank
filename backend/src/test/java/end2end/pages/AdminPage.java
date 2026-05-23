package end2end.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import end2end.base.BasePage;

public class AdminPage extends BasePage {

    public AdminPage(Page page) {
        super(page);
    }

    // Stats
    private final Locator statUsers = page.locator("xpath=//div[@id='statUsers']");
    private final Locator statAccounts = page.locator("xpath=//div[@id='statAccounts']");
    private final Locator statTotal = page.locator("xpath=//div[@id='statTotal']");
    private final Locator statAvg = page.locator("xpath=//div[@id='statAvg']");

    // Accounts table
    private final Locator accountsBody = page.locator("xpath=//tbody[@id='accountsBody']");

    // Interest modal
    private final Locator interestRateField = page.locator("xpath=//input[@id='interestRate']");
    private final Locator interestSubmit = page.locator("xpath=//div[contains(@class,'modal')]//button[text()='Tilskriv rente']");
    private final Locator interestCancelBtn = page.locator("xpath=//button[text()='Annuller']");

    // Transaction panel
    private final Locator txCard = page.locator("xpath=//div[@id='txCard']");
    private final Locator txList = page.locator("xpath=//div[@id='txList']");
    private final Locator closeTxButton = page.locator("xpath=//button[contains(text(),'Luk')]");

    // Logout
    private final Locator logoutButton = page.locator("xpath=//a[contains(.,'Log ud')]");

    private Locator transactionButtonForUser(String email) {
        return page.locator("xpath=//tr[td[text()='" + email + "']]//button[text()='Transaktioner']");
    }

    private Locator interestButtonForUser(String email) {
        return page.locator("xpath=//tr[td[text()='" + email + "']]//button[text()='Tilskriv rente']");
    }

    public String getUserCount() {
        statUsers.waitFor();
        return statUsers.innerText();
    }

    public String getAccountCount() {
        return statAccounts.innerText();
    }

    public String getTotalBalance() {
        return statTotal.innerText();
    }

    public String getAvgBalance() {
        return statAvg.innerText();
    }

    public boolean isAccountsTableVisible() {
        return accountsBody.isVisible();
    }

    public void openTransactionsForUser(String email) {
        transactionButtonForUser(email).click();
        txCard.waitFor();
    }

    public boolean isTransactionPanelVisible() {
        return txCard.isVisible();
    }

    public void closeTransactionPanel() {
        closeTxButton.click();
    }

    public void applyInterest(String email, double rate) {
        interestButtonForUser(email).click();
        interestRateField.fill(String.valueOf(rate));
        interestSubmit.click();
    }

    public void logout() {
        logoutButton.click();
    }
}
