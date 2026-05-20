package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test
    @Description("Tests if the login functionality works as intended")
    void testLogin() {
        getAuthPage().login("sofia@ka.dk", "sofia123");
    }
}
