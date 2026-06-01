#!/bin/zsh

echo "========================================="
echo "  Unit + Integration Tests"
echo "========================================="
echo ""

cd "$(dirname "$0")/backend" || exit 1

echo "Koerer unit- og integrationstests..."
echo ""

mvn clean test -Dspring.profiles.active=test

STATUS=$?

echo ""
if [ $STATUS -eq 0 ]; then
    echo "ALLE TESTS BESTAAET"
else
    echo "NOGLE TESTS FEJLEDE (se output ovenfor)"
fi

echo ""
echo "JaCoCo coverage-rapport: backend/target/site/jacoco/index.html"

exit $STATUS
