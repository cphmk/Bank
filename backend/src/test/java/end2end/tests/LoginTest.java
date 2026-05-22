package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test
    @Description("Tests if the login functionality works as intended")
    void testLogin() {
        getAuthPage().login("sofia@ka.dk", "sofia123");
        Assert.assertEquals(getAuthPage().getToastMessage(), "Logget ind! Omdirigerer…");
        getAuthPage().wait(1500);
        Assert.assertTrue(getAuthPage().isDashboardLoaded(),
                "Dashboard was not loaded");
    }

    @Test
    @Description("Tests that login fails with a wrong password and shows an error")
    void testLoginWrongPassword() {
        getAuthPage().login("hans@ka.dk", "wrongpassword");
        Assert.assertTrue(getAuthPage().isLoginErrorVisible(), "Error message should be visible");
    }

    @Test
    @Description("Tests that login fails with a non-existing email and shows an error")
    void testLoginUnknownEmail() {
        getAuthPage().login("unknown@ka.dk", "hans123");
        Assert.assertTrue(getAuthPage().isLoginErrorVisible(), "Error message should be visible");
    }

    @Test
    @Description("Tests that login fails with an invalid email format and shows an error")
    void testLoginInvalidEmail() {
        getAuthPage().login("notanemail", "hans123");
        Assert.assertFalse(getAuthPage().isDashboardLoaded(),
                "Dashboard should not be loaded");
    }
}
