#!/bin/zsh

echo "========================================="
echo "  Gatling Stress Tests"
echo "========================================="
echo ""
echo "Forudsaetninger:"
echo "  - Backend koerer paa port 8080"
echo "  - MySQL-database koerer i Docker"
echo ""

cd "$(dirname "$0")/gatling-stresstest" || exit 1

# Tjek at backend koerer
if ! lsof -i :8080 > /dev/null 2>&1; then
    echo "ADVARSEL: Intet koerer paa port 8080 - start backend foerst (./start.sh)"
    exit 1
fi

SIMULATIONS=(
    "bankapp.simulations.LoadTestSimulation"
    "bankapp.simulations.StressTestSimulation"
    "bankapp.simulations.SpikeTestSimulation"
    "bankapp.simulations.SoakTestSimulation"
)

echo "Tilgaengelige simulationer:"
echo ""
for i in {1..${#SIMULATIONS[@]}}; do
    echo "  $i) ${SIMULATIONS[$i]##*.}"
done
echo "  0) Koer alle"
echo ""

read "CHOICE?Vaelg simulation (0-${#SIMULATIONS[@]}): "

echo ""

if [ "$CHOICE" = "0" ]; then
    echo "Koerer alle simulationer..."
    mvn gatling:test
    STATUS=$?
elif [ "$CHOICE" -ge 1 ] 2>/dev/null && [ "$CHOICE" -le ${#SIMULATIONS[@]} ]; then
    SIM="${SIMULATIONS[$CHOICE]}"
    echo "Koerer ${SIM##*.}..."
    mvn gatling:test -Dgatling.simulationClass="$SIM"
    STATUS=$?
else
    echo "Ugyldigt valg"
    exit 1
fi

echo ""
if [ $STATUS -eq 0 ]; then
    echo "GATLING TEST FAERDIG"
    echo "Rapport: gatling-stresstest/target/gatling/"
else
    echo "GATLING TEST FEJLEDE (se output ovenfor)"
fi

exit $STATUS
