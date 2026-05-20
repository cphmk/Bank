package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.annotations.Test;

public class RegisterTest extends BaseTest {

    @Test
    @Description("""
            Tests if the Register functionality works as intended.
            Registers a new user and then attemps to login with
            newly created user.
            """)
    void testRegister() {
        getAuthPage().register(
                "Lukas Ronberg",
                "lukasronberg@email.dk",
                "abekat123",
                "abekat123");
        getAuthPage().login("lukasronberg@email.dk", "abekat123");

    }
}
