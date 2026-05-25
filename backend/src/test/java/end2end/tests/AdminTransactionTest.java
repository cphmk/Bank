package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AdminTransactionTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("admin@ka.dk", "admin123");
    }

    @Test
    @Description("Tests that clicking Transaktioner opens the transaction panel")
    void testOpenTransactionPanel() {
        getAdminPage().openTransactionsForUser("Hans Jensen");
        Assert.assertTrue(getAdminPage().isTransactionPanelVisible(), "Transaction panel should be visible");
    }

    @Test
    @Description("Tests that the transaction panel can be closed")
    void testCloseTransactionPanel() {
        getAdminPage().openTransactionsForUser("Hans Jensen");
        getAdminPage().closeTransactionPanel();
        Assert.assertFalse(getAdminPage().isTransactionPanelVisible(), "Transaction panel should be closed");
    }
}
