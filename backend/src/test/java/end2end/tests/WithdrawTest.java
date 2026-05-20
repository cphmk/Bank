package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class WithdrawTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("hans@ka.dk", "hans123");
    }

    @Test
    @Description("Tests that a valid withdrawal completes successfully")
    void testWithdrawValid() {
        getDashboardPage().withdraw(100.00, "Test hævning");
    }

    @Test
    @Description("Tests that a withdrawal with no description completes successfully")
    void testWithdrawNoDescription() {
        getDashboardPage().withdraw(50.00, null);
    }

    @Test
    @Description("Tests that a withdrawal exceeding the balance fails gracefully")
    void testWithdrawInsufficientFunds() {
        getDashboardPage().withdraw(999999999.00, "Overskrid saldo");
    }
}
