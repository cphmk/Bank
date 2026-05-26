-- Oprydning af testdata fra Gatling stress tests og manuelle tests.
-- Sletter brugere med @loadtest.com, @test.dk og @email.dk
-- samt deres tilhørende konti og transaktioner.

USE bankapp;

DELETE t FROM transactions t
    INNER JOIN accounts a ON t.account_id = a.id
    INNER JOIN users u ON a.user_id = u.id
WHERE u.email LIKE '%@loadtest.com'
   OR u.email LIKE '%@test.dk'
   OR u.email LIKE '%@email.dk';

DELETE a FROM accounts a
    INNER JOIN users u ON a.user_id = u.id
WHERE u.email LIKE '%@loadtest.com'
   OR u.email LIKE '%@test.dk'
   OR u.email LIKE '%@email.dk';

DELETE FROM users
WHERE email LIKE '%@loadtest.com'
   OR email LIKE '%@test.dk'
   OR email LIKE '%@email.dk';
