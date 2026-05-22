# Black box 

**Data provider metode:**  
En data provider er en metode, der leverer testdata til testen. 

**Parameterized test metode:**  
En parameterized test method er selve testen, som kører flere gange med forskellige data fra data provideren.

**Positive test:** Du tester med **valid/gyldig data**, hvor du forventer, at systemet virker.  

**Negative test:** Du tester med **invalid/ugyldig data**, hvor du forventer, at systemet afviser data eller kaster en fejl. Det handler om at verificere, at systemet håndterer uventede eller forkerte input på den specificerede måde

**Triple A mønsteret**, også kaldet Arrange Act Assert, er en konvention til at strukturere unit tests i tre tydelige faser. Vi vil anvende mønsteret alle steder, det er meningsfuldt. 

**Mocking**: brug af mocking i unit test og Mockito biblioteket hvor det giver mening

**Valg af black box teknikker:** 

* Equivalence partitioning analysis, including the resulting test cases  
* Boundary value analysis, including the resulting test cases

**F1**

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis | Test case values |
| ----- | ----- | ----- | ----- | ----- |
| V: Account exists, amount: 0.01 – MAX | AccountId 1: 500.00 | New balance: Saldo \+ 500.00 | 0.00, 0.01, 0.02 | AccountId 1: 0.00, 0.01, 0.02, 500.00 |
| I: Amount: 0.00 | AccountId 1: 0.00 | IllegalArgumentException | \-0.01, 0.00, 0.01 | AccountId 1: \-0.01, 0.00, 0.01 |
| I: Amount: MIN – \-0.01 | AccountId 1: \-100 | IllegalArgumentException | \-0.02, \-0.01, 0.00 | AccountId 1: \-0.02, \-0.01, 0.00, \-100.00 |
| I: AccountId not found | AccountId 99: 200.00 | AccountNotFoundException | Not a boundary value case | AccountId 99: 200.00 |

**8 testcase værdier (format: accountId, amount):**  
(1, \-0.02) (1, \-0.01) (1, 0.00) (1, 0.01) (1, 0.02) (1, 500.00) (1, \-100.00) (99, 200.00)

**F2** 

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis | Test case values |
| ----- | ----- | ----- | ----- | ----- |
| V: Account exists, amount: 0.01 – saldo | AccountId 1: Saldo 1000.00, Amount 200.00 | New balance: Saldo \- 200.00 \= 800.00 | 0.00, 0.01, 0.02 | AccountId 1: 0.00, 0.01, 0.02, 200.00 |
| V: Account exists, amount \= saldo | AccountId 1: Saldo 1000.00, Amount 1000.00 | New balance: 0.00 | 999.99, 1000.00, 1000.01 | AccountId 1: 999.99, 1000.00 |
| I: Amount: 0.00 | AccountId 1: Amount 0.00 | IllegalArgumentException | \-0.01, 0.00, 0.01 | AccountId 1: \-0.01, 0.00, 0.01 |
| I: Amount: MIN – \-0.01 | AccountId 1: Amount \-50.00 | IllegalArgumentException | \-0.02, \-0.01, 0.00 | AccountId 1: \-0.02, \-0.01, 0.00, \-50.00 |
| I: Amount \> saldo: 1000.01 – MAX | AccountId 1: saldo 1000.00, amount 1000.01 | InsufficientFundsException | 1000.00, 1000.01, 1000.02 | AccountId 1: 1000.00, 1000.01, 1000.02 |
| I: AccountId not found | AccountId 99: 200.00 | AccountNotFoundException | Not a boundary value case | AccountId 99: 200.00 |

**12 testcase værdier (format: accountId, saldo, amount):**  
(1, 1000.00, \-0.02) (1, 1000.00, \-0.01) (1, 1000.00, 0.00) (1, 1000.00, 0.01) (1, 1000.00, 0.02) (1, 1000.00, 200.00) (1, 1000.00, 999.99) (1, 1000.00, 1000.00) (1, 1000.00, 1000.01) (1, 1000.00, 1000.02) (1, 1000.00, \-50.00) (99, 1000.00, 200.00)

**F3**

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis | Test case values |
| ----- | ----- | ----- | ----- | ----- |
| V: From ≠ to, amount 0.01 – saldo(from) | 1, 2, 1000, 300 | OK, From \= 700, To \+= 300 | 0.00, 0.01, 0.02 | 0.00, 0.01, 0.02, 300 |
| I: From \= To | 1, 1, 500, 100 | IllegalArgumentException | Not boundary | 100 |
| I: Amount 0.00 | 1, 2, 500, 0.00 | IllegalArgumentException | \-0.01, 0.00, 0.01 | \-0.01, 0.00, 0.01 |
| I: Amount MIN – \-0.01 | 1, 2, 500, \-100 | IllegalArgumentException | \-0.02, \-0.01, 0.00 | \-0.02, \-0.01, 0.00, \-100 |
| I: Amount saldo(from) \+ 0.01 – MAX | 1, 2, 200, 500 | InsufficientFundsException | 200.00, 200.01, 200.02 | 200.00, 200.01, 200.02, 500 |
| I: accountId not found | 99, 2, 500, 200 | AccountNotFoundException | Not boundary | 200 |

**13 testcase værdier (format: fromAccountId, toAccountId, saldoFrom, amount):**  
(1, 2, 1000.00, \-0.02) (1, 2, 1000.00, \-0.01) (1, 2, 1000.00, 0.00) (1, 2, 1000.00, 0.01) (1, 2, 1000.00, 0.02) (1, 2, 1000.00, 300.00) (1, 1, 500.00, 100.00) (1, 2, 500.00, \-100.00) (1, 2, 200.00, 200.00) (1, 2, 200.00, 200.01) (1, 2, 200.00, 200.02) (1, 2, 200.00, 500.00) (99, 2, 500.00, 200.00)

**F4**

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis  | Test case values |
| :---- | :---- | :---- | :---- | :---- |
| V: 1 \- MAX LONG | 5 | Users Balance (ex. 750.00 DKK) | 0 1 2 | 0 1 2 5 |
| I: \=\< 0 | \-10 | AccountNotFoundException | \-1 0 1 | \-10 \-1 0 1 |
| I: valid Long, not in DB | 99 | AccountNotFoundException |  | 99 |

**7 testcase værdier:**  
\-10, \-1, 0, 1, 2, 5, 99

**F5**

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis  | Test case values |
| :---- | :---- | :---- | :---- | :---- |
| V: 1 \- MAX LONG (account with transactions) | 3 | List of transactions, newest first | 0 1 2 | 0 1 2 3 |
| V: 1 \- MAX LONG (account with no transactions) | 4 | Empty list | 0 1 2 | 0 1 2 4 |
| I: \=\< 0 | \-10 | AccountNotFoundException | \-1 0 1 | \-10 \-1 0 1 |
| I: valid Long, not in DB | 99 | AccountNotFoundException |  | 99 |

**7 testcase værdier:**  
\-10, \-1, 0, 1, 3, 4, 99

**F6**  
**Table for NAME input**

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis  | Test case values |
| :---- | :---- | :---- | :---- | :---- |
| V: Non-empty string | "Hans" | User object |  | "Hans" |
| I: Empty string | "" | IllegalArgumentException |  | "" |
| I: null | null | IllegalArgumentException |  | null |

**List of test case values:**  
"Hans" "" null

**Table for EMAIL input**

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis  | Test case values |
| :---- | :---- | :---- | :---- | :---- |
| V: String with @ | "hans@bank.dk" | User object |  | "hans@bank.dk" |
| I: String without @ | "hansbankdk" | IllegalArgumentException |  | "hansbankdk" |
| I: Already exists in DB | "hans@bank.dk" | EmailAlreadyExistsException |  | "hans@bank.dk" |

**List of test case values:**  
"[hans@bank.dk](mailto:hans@bank.dk)" "hansbankdk"

**Table for PASSWORD input**

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis | Test case values |
| ----- | ----- | ----- | ----- | ----- |
| V: 6 – MAX CHARS | "secret" | User object | 5, 6, 7 | "hi123", "secret", "secret1" |
| I: 0 – 5 chars | "hi" | IllegalArgumentException | 4, 5, 6 | "hej1", "hi123", "secret" |

**5 testcase værdier:** "hi", "hej1", "hi123", "secret", "secret1"

**F7**

funktion \- login(String email, String password)

forudsætning \- bruger nummer 3 findes i databasen

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis  | Test case values |
| :---- | :---- | :---- | :---- | :---- |
| V: Email exists AND password matches | email: "mette@ka.dk" password: "mette123" | returnerer mette jensen |  | "mette@ka.dk", "mette123" |
| I: Email not found | email: "ukendt@ka.dk" password: "mette123" | InvalidCredentialsException |  | "ukendt@ka.dk", "mette123" |
| I: Email exists, password does not match | email: "mette@ka.dk" password: "forkert123" | InvalidCredentialsException |  | "mette@ka.dk", "forkert123" |
| I (edge): Email is null | email: null password: "mette123" | InvalidCredentialsException  |  | null, "mette123" |
| I (edge): Email is empty string | email: "" password: "mette123" | InvalidCredentialsException  |  | "", "mette123" |
| I (edge): Password is null | email: "mette@ka.dk" password: null | ugyldige loginoplysninger | boundary \- null i stedet for en valid streng |  "mette@ka.dk" password: null |
| I (edge): Password is empty string | email: "mette@ka.dk" password: "" | ugyldige loginoplysninger | boundary \- tom streng i stedet for en valid streng | "mette@ka.dk" password:"" |

**7 testcase værdier.**

Format: (email, password)

("mette@ka.dk", "mette123") ("ukendt@ka.dk", "mette123") ("mette@ka.dk", "forkert123") (null, "mette123") ("", "mette123") ("mette@ka.dk", null) ("mette@ka.dk", "")

**F8**  
funktion \- createAccount(Long userId)

forudsætninger \- bruger 2 findes, bruger 3 findes, bruger 99 findes ikke

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis  | Test case values |
| :---- | :---- | :---- | :---- | :---- |
| V: User exists AND has no account | userId: 3 | returnerer en konto | Ingen numerisk boundary | 3 |
| I: User not found | userId: 99 | bruger findes ikke | Ingen numerisk boundary | 99 |
| I: User exists, already has account | userId: 2 | bruger har en konto | Ingen numerisk boundary | 2 |
| I (edge): userId is null | userId: null | fejl ved null | Boundary: null ikke valid Long | null |
| I (edge): userId omkring 0/1 boundary | userId: 0 | ingen brugere kan have id 0 | \-1, 0, 1 | \-1, 0, 1 |
| I (edge): userId is negative | userId: \-1 | brugere kan ikke have negativt id | \-2, \-1, 0 | \-2, \-1, 0 |

**8 testcase værdier:** 

format: (userId)

(3) (99) (2) (null) (-2) (-1) (0) (1)

**F9**

funktion \- calculateInterest(Long accountId, double annualRatePercent)

Testdata forudsætninger:  
Konto id 2 findes med en balance \= 1000.00 kr, Konto id 4 findes med en balance \= 0.00 kr, Konto id 99 findes ikke**,** konto 1 er admin konto

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis  | Test case values |
| ----- | ----- | ----- | ----- | ----- |
| **Equivalence partitioning** | **Test Case Values** | **Expected Output** | **Boundary Value Analysis** | **Test case values** |
| V: Account exists, rate: 0 \< x \<= 100 | accountId: 2, rate: 5.0 | Returns 50.00, balance → 1050.00, transaction saved | 0 (lower), 0.01, 0.02; 99.99, 100, 100.01 (upper) | (2, 0.01), (2, 0.02), (2, 5.0), (2, 99.99), (2, 100\) |
| I: rate \<= 0 | accountId: 2, rate: \-10 | IllegalArgumentException | \-0.01, 0, 0.01 | (2, \-0.01), (2, 0), (2, \-10) |
| I: rate \> 100 | accountId: 2, rate: 150 | IllegalArgumentException | 100, 100.01, 100.02 | (2, 100.01), (2, 100.02), (2, 150\) |
| I: Account not found | accountId: 99, rate: 5.0 | konto findes ikke | Not a boundary value case | (99, 5.0) |
| Branch: balance \= 0 | accountId: 4, rate: 5.0 | 0 | balance \= 0 | (4, 5.0) |

14 testcase værdier: 

Format: (accountId, annualRatePercent)

(2, \-0.01) (2, 0\) (2, 0.01) (2, 0.02) (2, 5.0) (2, 99.99) (2, 100\) (2, 100.01) (2, 100.02) (2, \-10) (2, 150\) (99, 5.0) (4, 5.0) (null, 5.0)

**F \- LoanService.calculateLoan**

funktion \- calculateLoan(BigDecimal amount, double annualRatePercent, int termYears)

forudsætninger \- denne funktion gør ikke andet end at vise en beregning og kræver derfor ikke noget særligt. Den viser blot beregningen i GUI. Der er ikke implementeret logik hvor brugerne kan optage lån.  

**Valide ranges pr. parameter:** 

| Parameter | Type | Valid range | Note |
| ----- | ----- | ----- | ----- |
| amount | BigDecimal | (0, 10.000.000\] | Asymmetrisk 0 er ikke inkluderet |
| annualRatePercent | double | (0, 100\]  | Asymmetrisk 0 er ikke inkluderet |
| termYears | int | \[1, 30\] | Begge endepunkter inklusive |

**Ækvivalenspartitionering og BVA**

| Equivalence partitioning | Test Case Values | Expected Output | Boundary Value Analysis | Test case values |
| ----- | ----- | ----- | ----- | ----- |
| V: All params valid | amount: 100000, rate: 5.0, term: 20 | LoanResponse | amount: 0.01, 0.02, 9999999.99, 10.000.000; rate: 0.01, 0.02, 99.99, 100; term: 1, 2, 29, 30 | (100000, 5.0, 20), (0.01, 5.0, 20), (0.02, 5.0, 20), (9999999.99, 5.0, 20), (10000000, 5.0, 20), (100000, 0.01, 20), (100000, 0.02, 20), (100000, 99.99, 20), (100000, 100, 20), (100000, 5.0, 1), (100000, 5.0, 2), (100000, 5.0, 29), (100000, 5.0, 30\) |
| I: amount is null | null, 5.0, 20 | IllegalArgumentException ("Lånebeløb må ikke være null") | null i stedet for valid decimal | (null, 5.0, 20\) |
| I: amount \<= 0 | \-100, 5.0, 20 | IllegalArgumentException ("Lånebeløb skal være positivt") | \-0.01, 0, 0.01 | (-0.01, 5.0, 20), (0, 5.0, 20), (-100, 5.0, 20\) |
| I: amount \> 10.000.000 | 50000000, 5.0, 20 | IllegalArgumentException ("Lån over 10.000.000 kr kræver personlig rådgivning…") | 10.000.000, 10000000.01, 10000000.02 | (10000000.01, 5.0, 20), (10000000.02, 5.0, 20), (50000000, 5.0, 20\) |
| I: rate is NaN | 100000, Double.NaN, 20 | IllegalArgumentException ("Rente er ikke et gyldigt tal") | Special double value | (100000, NaN, 20\) |
| I: rate \<= 0 | 100000, \-5, 20 | IllegalArgumentException ("Rente skal være mellem 0 og 100%") | \-0.01, 0, 0.01 | (100000, \-0.01, 20), (100000, 0, 20), (100000, \-5, 20\) |
| I: rate \> 100 | 100000, 150, 20 | IllegalArgumentException ("Rente skal være mellem 0 og 100%") | 100, 100.01, 100.02 | (100000, 100.01, 20), (100000, 100.02, 20), (100000, 150, 20\) |
| I: termYears \< 1 | 100000, 5.0, \-5 | IllegalArgumentException ("Løbetid skal være mellem 1 og 30 år") | \-1, 0, 1 | (100000, 5.0, \-1), (100000, 5.0, 0), (100000, 5.0, \-5) |
| I: termYears \> 30 | 100000, 5.0, 50 | IllegalArgumentException ("Løbetid skal være mellem 1 og 30 år") | 30, 31, 32 | (100000, 5.0, 31), (100000, 5.0, 32), (100000, 5.0, 50\) |

19 testcase værdier:

format: (amount, rate, term)

Valide testcases (13 stk):  
 (100000, 5.0, 20\) (0.01, 5.0, 20\) (0.02, 5.0, 20\) (9999999.99, 5.0, 20\) (10000000, 5.0, 20\) (100000, 0.01, 20\) (100000, 0.02, 20\) (100000, 99.99, 20\) (100000, 100, 20\) (100000, 5.0, 1\) (100000, 5.0, 2\) (100000, 5.0, 29\) (100000, 5.0, 30\)

Invalide testcases (19 stk):  
 (null, 5.0, 20\) (-0.01, 5.0, 20\) (0, 5.0, 20\) (-100, 5.0, 20\) (10000000.01, 5.0, 20\) (10000000.02, 5.0, 20\) (50000000, 5.0, 20\) (100000, NaN, 20\) (100000, \-0.01, 20\) (100000, 0, 20\) (100000, \-5, 20\) (100000, 100.01, 20\) (100000, 100.02, 20\) (100000, 150, 20\) (100000, 5.0, \-1) (100000, 5.0, 0\) (100000, 5.0, \-5) (100000, 5.0, 31\) (100000, 5.0, 32\) (100000, 5.0, 50\)

Vigtige hensyn: I funktionen  bruges afrunding i funktionen calculateLoan() og det skal der tages hensyn til i unit tests. Altså der skal være en fejlmargin når man vælger assert. 

