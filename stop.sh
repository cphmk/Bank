#!/bin/zsh

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "🧹 Rydder testdata op (loadtest, test.dk, email.dk)..."
docker exec -i bankapp-db mysql -ubankuser -pbankpass bankapp < "$SCRIPT_DIR/gatling-stresstest/cleanup.sql" 2>/dev/null
if [ $? -eq 0 ]; then
    echo "✅ Testdata slettet"
else
    echo "⚠️  Kunne ikke rydde op (kører MySQL-containeren?)"
fi

echo "🛑 Stopper backend (port 8080)..."
lsof -ti :8080 | xargs kill

echo "🛑 Stopper frontend (port 3000)..."
lsof -ti :3000 | xargs kill

echo "✅ Done!"
