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
        Assert.assertTrue(result.contains("kr"), "Result should contain DKK amount");
        Assert.assertTrue(result.contains("="), "Result should contain conversion equals sign");
        Assert.assertTrue(result.contains(currency), "Result should contain the target currency code");
    }
}
