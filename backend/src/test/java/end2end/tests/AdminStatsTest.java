package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AdminStatsTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("admin@ka.dk", "admin123");
    }

    @Test
    @Description("Tests that the user count stat loads with a value")
    void testUserCountLoads() {
        Assert.assertNotEquals(getAdminPage().getUserCount(), "–", "User count should be loaded");
    }

    @Test
    @Description("Tests that the account count stat loads with a value")
    void testAccountCountLoads() {
        Assert.assertNotEquals(getAdminPage().getAccountCount(), "–", "Account count should be loaded");
    }

    @Test
    @Description("Tests that the total balance stat loads with a value")
    void testTotalBalanceLoads() {
        Assert.assertNotEquals(getAdminPage().getTotalBalance(), "–", "Total balance should be loaded");
    }

    @Test
    @Description("Tests that the average balance stat loads with a value")
    void testAvgBalanceLoads() {
        Assert.assertNotEquals(getAdminPage().getAvgBalance(), "–", "Average balance should be loaded");
    }

    @Test
    @Description("Tests that the accounts table is visible")
    void testAccountsTableVisible() throws InterruptedException {
        Thread.sleep(2000);
        Assert.assertTrue(getAdminPage().isAccountsTableVisible(), "Accounts table should be visible");
    }
}
