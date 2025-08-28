#!/bin/bash

# Test push notifications using curl commands
# Make sure your backend server is running on localhost:3000

echo "🧪 Testing Push Notifications via REST API"
echo "=========================================="

USER_ID="jDxIspEXb9caKvyKfmAJyQyt95H3"
BASE_URL="http://localhost:3000"

echo ""
echo "📱 Test 1: Server Join Notification"
curl -X POST "$BASE_URL/send-server-notification" \
  -H "Content-Type: application/json" \
  -d '{
    "targetUserIds": ["'$USER_ID'"],
    "type": "SERVER_JOINED",
    "serverId": "test-server-123",
    "serverName": "Test Server via API",
    "username": "APITestUser"
  }'

echo ""
echo ""
echo "📱 Test 2: Channel Created Notification"
curl -X POST "$BASE_URL/send-channel-notification" \
  -H "Content-Type: application/json" \
  -d '{
    "targetUserIds": ["'$USER_ID'"],
    "type": "CHANNEL_CREATED",
    "channelId": "test-channel-123",
    "channelName": "api-test-channel",
    "channelType": "text",
    "serverId": "test-server-123",
    "serverName": "Test Server via API",
    "username": "APITestUser"
  }'

echo ""
echo ""
echo "📱 Test 3: General Notification"
curl -X POST "$BASE_URL/send-notification" \
  -H "Content-Type: application/json" \
  -d '{
    "userIds": ["'$USER_ID'"],
    "title": "API Test Notification",
    "message": "This notification was sent directly via REST API!",
    "type": "GENERAL",
    "data": {
      "source": "REST_API",
      "testId": "api-test-001"
    }
  }'

echo ""
echo ""
echo "🎉 All API tests completed!"
echo "💡 Check your phone for notifications with Flow icon"
