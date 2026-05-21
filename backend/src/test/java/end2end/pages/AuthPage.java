package end2end.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import end2end.base.BasePage;

import java.util.UUID;

public class AuthPage extends BasePage {
    public AuthPage(Page page) {
        super(page);
    }

    private final Locator loginTab = page.locator("xpath=//div[@data-tab='login']");
    private final Locator loginEmailField = page.locator("xpath=//input[@id='loginEmail']");
    private final Locator loginPasswordField = page.locator("xpath=//input[@id='loginPassword']");
    private final Locator submitLoginButton = page.locator("xpath=//button[@id='loginBtn']");
    private final Locator loginError = page.locator("xpath=//div[@id='loginError']");

    private final Locator registerTab = page.locator("xpath=//div[@data-tab='register']");
    private final Locator registerButton = page.locator("xpath=//button[@id='registerBtn']");
    private final Locator registerNameField = page.locator("xpath=//input[@id='regName']");
    private final Locator registerEmailField = page.locator("xpath=//input[@id='regEmail']");
    private final Locator registerPasswordField = page.locator("xpath=//input[@id='regPassword']");
    private final Locator registerPasswordRepeatField = page.locator("xpath=//input[@id='regPassword2']");

    private final Locator registerError = page.locator("xpath=//div[@id='registerError']");
    private final Locator registerSuccess = page.locator("xpath=//div[@id='registerSuccess']");
    private final Locator toast = page.locator("xpath=//div[@class='toast success' or @class='toast error']");
    private final Locator dashboardPage = page.locator("xpath=//div[@class='app-shell']");

    public void login(String email, String password) {
        if(!isLoginActive()) {
            loginTab.click();
        }
        loginEmailField.fill(email);
        loginPasswordField.fill(password);
        submitLoginButton.click();
    }

    public void register(String name, String email, String password, String passwordRepeat) {
        if(isLoginActive()) {
            registerTab.click();
        }

        registerNameField.fill(name);
        registerEmailField.fill(email);
        registerPasswordField.fill(password);
        registerPasswordRepeatField.fill(passwordRepeat);
        registerButton.click();
    }

    public boolean isDashboardLoaded() {
        return dashboardPage.isVisible();
    }

    public boolean isLoginActive() {
        return loginTab.getAttribute("class").contains("active");
    }

    public String getToastMessage() {
        toast.waitFor();
        return toast.innerText().replace("✓", "").replace("✕", "").trim();
    }

    public boolean isLoginErrorVisible() {
        loginError.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return loginError.isVisible();
    }

    public String getRegisterError() {
        registerError.waitFor();
        return registerError.innerText();
    }

    public String getRegisterSuccess() {
        registerSuccess.waitFor();
        return registerSuccess.innerText();
    }
}
