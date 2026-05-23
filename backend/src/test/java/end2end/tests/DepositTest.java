package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DepositTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("hans@ka.dk", "hans123");
    }

    @Test
    @Description("Tests that a valid deposit shows a success toast and appears in the transaction list")
    void testDepositValid() {
        getDashboardPage().deposit(500.00, "Test indbetaling");
        Assert.assertTrue(getDashboardPage().getToastMessage().contains("indsat"), "Toast should confirm deposit");
        getDashboardPage().wait(1500);
        Assert.assertTrue(getDashboardPage().getTransactionCount() > 0, "Transaction list should not be empty");
        Assert.assertEquals(getDashboardPage().getFirstTransactionName(), "Test indbetaling", "Latest transaction should match description");
        Assert.assertTrue(getDashboardPage().getFirstTransactionAmount().contains("+"), "Deposit should show as positive");
    }

    @Test
    @Description("Tests that a deposit with no description shows type label in transaction list")
    void testDepositNoDescription() {
        getDashboardPage().deposit(100.00, null);
        Assert.assertTrue(getDashboardPage().getToastMessage().contains("indsat"), "Toast should confirm deposit");
        getDashboardPage().wait(1500);
        Assert.assertEquals(getDashboardPage().getFirstTransactionName(), "Indbetaling", "Should fall back to type label");
    }

    @Test
    @Description("Tests that a deposit with amount zero shows an error toast")
    void testDepositZeroAmount() {
        getDashboardPage().deposit(0, null);
        Assert.assertTrue(getDashboardPage().getToastMessage().contains("Ugyldigt beløb"), "Toast should show error for zero amount");
    }
}
