package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DepositTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("hans@ka.dk", "hans123");
    }

    @Test
    @Description("Tests that a valid deposit completes successfully")
    void testDepositValid() {
        getDashboardPage().deposit(500.00, "Test indbetaling");
    }

    @Test
    @Description("Tests that a deposit with no description completes successfully")
    void testDepositNoDescription() {
        getDashboardPage().deposit(100.00, null);
    }

    @Test
    @Description("Tests that a deposit with a large amount completes successfully")
    void testDepositLargeAmount() {
        getDashboardPage().deposit(999999.99, "Stor indbetaling");
    }
}
