package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class WithdrawTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("hans@ka.dk", "hans123");
    }

    @Test
    @Description("Tests that a valid withdrawal shows a success toast and appears in the transaction list")
    void testWithdrawValid() {
        getDashboardPage().withdraw(100.00, "Test hævning");
        Assert.assertTrue(getDashboardPage().getToastMessage().contains("hævet"), "Toast should confirm withdrawal");
        getDashboardPage().wait(1500);
        Assert.assertTrue(getDashboardPage().getTransactionCount() > 0, "Transaction list should not be empty");
        Assert.assertEquals(getDashboardPage().getFirstTransactionName(), "Test hævning", "Latest transaction should match description");
        Assert.assertTrue(getDashboardPage().getFirstTransactionAmount().contains("-"), "Withdrawal should show as negative");
    }

    @Test
    @Description("Tests that a withdrawal with no description shows type label in transaction list")
    void testWithdrawNoDescription() {
        getDashboardPage().withdraw(50.00, null);
        Assert.assertTrue(getDashboardPage().getToastMessage().contains("hævet"), "Toast should confirm withdrawal");
        getDashboardPage().wait(1500);
        Assert.assertEquals(getDashboardPage().getFirstTransactionName(), "Hævning", "Should fall back to type label");
    }

    @Test
    @Description("Tests that a withdrawal exceeding the balance shows an error toast")
    void testWithdrawInsufficientFunds() {
        getDashboardPage().withdraw(999999999.00, null);
        Assert.assertFalse(getDashboardPage().getToastMessage().contains("hævet"), "Toast should not confirm withdrawal");
    }

    @Test
    @Description("Tests that a withdrawal with amount zero shows an error toast")
    void testWithdrawZeroAmount() {
        getDashboardPage().withdraw(0, null);
        Assert.assertTrue(getDashboardPage().getToastMessage().contains("Ugyldigt beløb"), "Toast should show error for zero amount");
    }
}
