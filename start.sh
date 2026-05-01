#!/bin/zsh

echo "🚀 Starter backend..."
(cd backend && mvn spring-boot:run > /dev/null 2>&1) &
BACKEND_PID=$!

echo "🚀 Starter frontend..."
(cd frontend && npx serve . > /dev/null 2>&1) &
FRONTEND_PID=$!

echo "✅ Backend PID: $BACKEND_PID"
echo "✅ Frontend PID: $FRONTEND_PID"
echo ""
echo "Stop dem med: kill $BACKEND_PID $FRONTEND_PID"
echo "Gå til frontend på: http://localhost:3000"
