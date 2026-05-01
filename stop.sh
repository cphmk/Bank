#!/bin/zsh

echo "🛑 Stopper backend (port 8080)..."
lsof -ti :8080 | xargs kill

echo "🛑 Stopper frontend (port 3000)..."
lsof -ti :3000 | xargs kill

echo "✅ Done!"
