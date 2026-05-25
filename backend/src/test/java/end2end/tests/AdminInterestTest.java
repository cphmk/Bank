package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AdminInterestTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("admin@ka.dk", "admin123");
    }

    @Test
    @Description("Tests that interest can be applied to a user account")
    void testApplyInterestValid() {
        getAdminPage().applyInterest("Hans Jensen", 5.0);
    }

    @Test
    @Description("Tests that a low interest rate can be applied")
    void testApplyInterestLowRate() {
        getAdminPage().applyInterest("Mette Nielsen", 0.1);
    }

    @Test
    @Description("Tests that a high interest rate can be applied")
    void testApplyInterestHighRate() {
        getAdminPage().applyInterest("Lars Pedersen", 99.9);
    }
}
