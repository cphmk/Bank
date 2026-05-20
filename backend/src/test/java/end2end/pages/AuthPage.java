package end2end.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import end2end.base.BasePage;

public class AuthPage extends BasePage {
    public AuthPage(Page page) {
        super(page);
    }

    private final Locator loginButton = page.locator("xpath=//div[@data-tab='login']");
    private final Locator loginEmailField = page.locator("xpath=//input[@id='loginEmail']");
    private final Locator loginPasswordField = page.locator("xpath=//input[@id='loginPassword']");
    private final Locator submitLoginButton = page.locator("xpath=//button[@id='loginBtn']");

    private final Locator registerButton = page.locator("xpath=//div[@data-tab='register']");
    private final Locator registerNameField = page.locator("xpath=//input[@id='regName']");
    private final Locator registerEmailField = page.locator("xpath=//input[@id='regEmail']");
    private final Locator registerPasswordField = page.locator("xpath=//input[@id='regPassword']");
    private final Locator registerPasswordRepeatField = page.locator("xpath=//input[@id='regPassword2']");

    public void login(String email, String password) {
        if(!isLoginActive()) {
            loginButton.click();
        }
        loginEmailField.fill(email);
        loginPasswordField.fill(password);
        submitLoginButton.click();
    }

    public void register(String name, String email, String password, String passwordRepeat) {
        if(isLoginActive()) {
            registerButton.click();
        }
        registerNameField.fill("Example");
        registerEmailField.fill("Example@Example.example");
        registerPasswordField.fill("ExampleExample");
        registerPasswordRepeatField.fill("ExampleExample");
    }

    public boolean isLoginActive() {
        return loginButton.getAttribute("class").contains("active");
    }
}
