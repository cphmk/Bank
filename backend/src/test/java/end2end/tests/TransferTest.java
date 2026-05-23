package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TransferTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("hans@ka.dk", "hans123");
    }

    @Test
    @Description("Tests that a valid transfer shows a success toast and appears in the transaction list")
    void testTransferValid() {
        getDashboardPage().transfer("4", 50.00, "Test overførsel");
        Assert.assertTrue(getDashboardPage().getToastMessage().contains("overført"), "Toast should confirm transfer");
        getDashboardPage().wait(1500);
        Assert.assertTrue(getDashboardPage().getTransactionCount() > 0, "Transaction list should not be empty");
        Assert.assertTrue(getDashboardPage().getFirstTransactionAmount().contains("-"), "Transfer should show as negative");
    }

    @Test
    @Description("Tests that a transfer with no description shows type label in transaction list")
    void testTransferNoDescription() {
        getDashboardPage().transfer("4", 25.00, null);
        Assert.assertTrue(getDashboardPage().getToastMessage().contains("overført"), "Toast should confirm transfer");
        getDashboardPage().wait(1500);
        Assert.assertEquals(getDashboardPage().getFirstTransactionName(), "Overførsel", "Should fall back to type label");
    }

    @Test
    @Description("Tests that a transfer to a non-existing account shows an error toast")
    void testTransferInvalidAccount() {
        getDashboardPage().transfer("99999", 50.00, null);
        Assert.assertFalse(getDashboardPage().getToastMessage().contains("overført"), "Toast should not confirm transfer to invalid account");
    }

    @Test
    @Description("Tests that a transfer exceeding the balance shows an error toast")
    void testTransferInsufficientFunds() {
        getDashboardPage().transfer("2", 999999999.00, null);
        Assert.assertFalse(getDashboardPage().getToastMessage().contains("overført"), "Toast should not confirm transfer with insufficient funds");
    }
}
