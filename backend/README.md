# Flow Notification Backend

A Node.js backend service for handling push notifications in the Flow app using Firebase Cloud Messaging (FCM).

## 🚀 Quick Start

### Prerequisites
- Node.js 16+ installed
- Firebase project with Admin SDK credentials
- Your Flow Android app running

### 1. Install Dependencies
```bash
cd backend
npm install
```

### 2. Firebase Setup
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your Flow project
3. Go to **Project Settings** → **Service Accounts**
4. Click **"Generate new private key"**
5. Save the JSON file as `service-account-key.json` in this backend folder

### 3. Environment Configuration
```bash
cp .env.example .env
# Edit .env file if needed (default settings work for development)
```

### 4. Start the Server
```bash
# Development mode (auto-restart on changes)
npm run dev

# Production mode
npm start
```

The server will start on `http://localhost:3000`

## 📡 API Endpoints

### Health Check
```
GET /health
```
Returns server status.

### Send General Notification
```
POST /send-notification
Content-Type: application/json

{
  "userIds": ["user1", "user2"],
  "title": "Notification Title",
  "message": "Notification message",
  "type": "general",
  "data": {
    "customField": "value"
  }
}
```

### Send Server Notification
```
POST /send-server-notification
Content-Type: application/json

{
  "targetUserIds": ["user1", "user2"],
  "type": "SERVER_JOINED",
  "serverId": "server123",
  "serverName": "My Server",
  "username": "John"
}
```

### Send Channel Notification
```
POST /send-channel-notification
Content-Type: application/json

{
  "targetUserIds": ["user1", "user2"],
  "type": "CHANNEL_CREATED",
  "channelId": "channel123",
  "channelName": "general",
  "channelType": "text",
  "serverId": "server123",
  "serverName": "My Server",
  "username": "John"
}
```

### Test Notification (Direct FCM Token)
```
POST /test-notification
Content-Type: application/json

{
  "token": "fcm-token-here",
  "title": "Test Title",
  "message": "Test message"
}
```

## 🔧 Integration with Android App

Your Android app is already configured to call this backend. The `NotificationPushService` in your app will automatically send HTTP requests to this backend when notifications are created.

### Local Development
- Backend runs on `http://localhost:3000`
- Android emulator can access it via `http://10.0.2.2:3000`
- Physical device needs your computer's IP address

### Production Deployment
Deploy this backend to:
- **Heroku**: Simple deployment with `git push`
- **Railway**: Modern deployment platform
- **Google Cloud Run**: Serverless container deployment
- **AWS Lambda**: Serverless functions

## 📱 Testing Push Notifications

### Method 1: Using Android App
1. Start this backend server
2. Run your Android app
3. Create a server/channel event in the app
4. Push notification will be sent automatically

### Method 2: Using API directly
1. Get an FCM token from your app logs
2. Use the `/test-notification` endpoint
3. Send a test notification directly

### Method 3: Firebase Console
1. Go to Firebase Console → Cloud Messaging
2. Click "Send your first message"
3. Test basic FCM functionality

## 🐛 Troubleshooting

### Common Issues

**"Firebase Admin SDK not initialized"**
- Ensure `service-account-key.json` exists in backend folder
- Check JSON file format and permissions

**"No FCM tokens found"**
- Make sure your Android app is storing FCM tokens in Firestore
- Check Firestore `users` collection for `fcmToken` field

**"CORS errors"**
- Update CORS settings in server.js
- For local development, CORS is already configured

**"Connection refused"**
- Ensure backend server is running
- Check Android app's backend URL configuration
- For emulator, use `10.0.2.2:3000` instead of `localhost:3000`

### Logs
Server logs show:
- 📱 Incoming notification requests
- 🔍 FCM token retrieval
- ✅ Successful notifications sent
- ❌ Errors and failures

## 🔒 Security

- CORS configured for development
- Request validation for required fields
- Helmet.js for security headers
- Rate limiting ready for production

## 📊 Monitoring

The backend provides detailed logging:
- Request/response logging with Morgan
- FCM success/failure counts
- Error tracking and reporting

## 🚀 Production Deployment

When deploying to production:
1. Set `NODE_ENV=production`
2. Configure proper CORS origins
3. Set up SSL/HTTPS
4. Configure rate limiting
5. Set up monitoring and logging
6. Update Android app's backend URL

## 📞 Support

Check logs for detailed error messages. Most issues are related to:
1. Firebase service account configuration
2. FCM token storage in Firestore
3. Network connectivity between Android app and backend
