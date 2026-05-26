package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoanTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("hans@ka.dk", "hans123");
    }

    @Test
    @Description("Tests that the loan calculator returns a monthly payment for valid input")
    void testLoanCalculatorValid() {
        String monthly = getDashboardPage().calculateLoan(100000, 5.0, 10, false);
        Assert.assertNotEquals(monthly, "–", "Monthly payment should be calculated");
        Assert.assertFalse(monthly.isEmpty(), "Monthly payment should not be empty");
        Assert.assertTrue(monthly.contains("kr"), "Monthly payment should be in DKK");
    }

    @Test
    @Description("Tests the loan calculator with a short term of 1 year")
    void testLoanCalculatorShortTerm() {
        String monthly = getDashboardPage().calculateLoan(50000, 3.0, 1, false);
        Assert.assertNotEquals(monthly, "–", "Monthly payment should be calculated for short term");
        Assert.assertTrue(monthly.contains("kr"), "Monthly payment should be in DKK");
    }

    @Test
    @Description("Tests the loan calculator with a long term of 30 years")
    void testLoanCalculatorLongTerm() {
        String monthly = getDashboardPage().calculateLoan(500000, 4.5, 30, false);
        Assert.assertNotEquals(monthly, "–", "Monthly payment should be calculated for long term");
        Assert.assertTrue(monthly.contains("kr"), "Monthly payment should be in DKK");
    }

    @Test
    @Description("Tests that the loan calculator shows an error toast for zero amount")
    void testLoanCalculatorZeroAmount() {
        getDashboardPage().calculateLoan(0, 5.0, 10, true);
        Assert.assertTrue(getDashboardPage().getToastMessage().contains("gyldigt lånebeløb"), "Should show error for zero amount");
    }
}
