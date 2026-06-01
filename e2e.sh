#!/bin/zsh

echo "========================================="
echo "  E2E Tests (Playwright + TestNG)"
echo "========================================="
echo ""
echo "Forudsaetninger:"
echo "  - Backend koerer paa port 8080"
echo "  - Frontend koerer paa port 3000"
echo "  - MySQL-database koerer i Docker"
echo ""

cd "$(dirname "$0")/backend" || exit 1

# Tjek at backend og frontend koerer
if ! lsof -i :8080 > /dev/null 2>&1; then
    echo "ADVARSEL: Intet koerer paa port 8080 - start backend foerst (./start.sh)"
    exit 1
fi

if ! lsof -i :3000 > /dev/null 2>&1; then
    echo "ADVARSEL: Intet koerer paa port 3000 - start frontend foerst (./start.sh)"
    exit 1
fi

echo "Backend og frontend koerer - starter E2E tests..."
echo ""

mvn clean test -Pe2e

STATUS=$?

echo ""
if [ $STATUS -eq 0 ]; then
    echo "ALLE E2E TESTS BESTAAET"
else
    echo "NOGLE E2E TESTS FEJLEDE (se output ovenfor)"
fi

exit $STATUS
