package end2end.tests;

import end2end.base.BaseTest;
import org.springframework.context.annotation.Description;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class CurrencyTest extends BaseTest {

    @BeforeMethod
    public void login() {
        getAuthPage().login("hans@ka.dk", "hans123");
    }

    @DataProvider(name = "currencies")
    public Object[][] currencies() {
        return new Object[][] {
                { "EUR" },
                { "USD" },
                { "GBP" },
                { "SEK" },
                { "NOK" },
        };
    }

    @Test(dataProvider = "currencies")
    @Description("Tests that currency conversion returns a result for each supported currency")
    void testCurrencyConvert(String currency) {
        String result = getDashboardPage().convertCurrency(currency);
        Assert.assertFalse(result.isEmpty(), "Result should not be empty for currency: " + currency);
        Assert.assertNotEquals(result, "Omregning ikke tilgængelig", "Conversion should succeed for: " + currency);
    }
}
