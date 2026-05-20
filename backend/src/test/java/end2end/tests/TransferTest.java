package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TransferTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("hans@ka.dk", "hans123");
    }

    @Test
    @Description("Tests that a valid transfer to another account completes successfully")
    void testTransferValid() {
        getDashboardPage().transfer("2", 50.00, "Test overførsel");
    }

    @Test
    @Description("Tests that a transfer with no description completes successfully")
    void testTransferNoDescription() {
        getDashboardPage().transfer("2", 25.00, null);
    }

    @Test
    @Description("Tests that a transfer to a non-existing account fails gracefully")
    void testTransferInvalidAccount() {
        getDashboardPage().transfer("99999", 50.00, "Ugyldig konto");
    }

    @Test
    @Description("Tests that a transfer exceeding the balance fails gracefully")
    void testTransferInsufficientFunds() {
        getDashboardPage().transfer("2", 999999999.00, "Overskrid saldo");
    }
}
