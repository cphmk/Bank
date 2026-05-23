package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.UUID;

public class RegisterTest extends BaseTest {

    @Test
    @Description("""
            Tests that a new user can register, sees a success toast,
            and can then log in with the newly created credentials.
            """)
    void testRegisterAndLogin() {
        String randomEmail = UUID.randomUUID() + "@email.dk";
        getAuthPage().register("Lukas Ronberg", randomEmail, "abekat123", "abekat123");
        Assert.assertEquals(getAuthPage().getToastMessage(), "Konto oprettet!");
        getAuthPage().login(randomEmail, "abekat123");
        getAuthPage().wait(1500);
        Assert.assertTrue(getAuthPage().isDashboardLoaded(),
                "Dashboard was not loaded");
    }

    @Test
    @Description("Tests that registration fails when passwords do not match")
    void testRegisterPasswordMismatch() {
        getAuthPage().register("Lukas Ronberg", "mismatch@email.dk", "abekat123", "differentpass");
        Assert.assertFalse(getAuthPage().getRegisterError().isEmpty(), "Error message should be visible");
    }

    @Test
    @Description("Tests that registration fails with an already existing email")
    void testRegisterDuplicateEmail() {
        getAuthPage().register("Hans Jensen", "hans@ka.dk", "hans123", "hans123");
        Assert.assertFalse(getAuthPage().getRegisterError().isEmpty(), "Error message should be visible");
    }

    @Test
    @Description("Tests that registration fails with a password shorter than 6 characters")
    void testRegisterShortPassword() {
        getAuthPage().register("Test User", "test@email.dk", "abc", "abc");
        getAuthPage().wait(1500);
        Assert.assertFalse(getAuthPage().isDashboardLoaded(),
                "Dashboard was not loaded");
    }
}
