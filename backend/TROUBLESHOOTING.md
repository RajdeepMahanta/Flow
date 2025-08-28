# Backend Testing Guide

## Quick Backend Test

### 1. Check if backend is running:
```bash
cd E:\ResumeProjects\Flow\backend
node server.js
```

### 2. Test health endpoint:
Open browser: http://localhost:3000/health

### 3. Test notification endpoint:
```bash
curl -X POST http://localhost:3000/test-notification \
  -H "Content-Type: application/json" \
  -d '{
    "token": "YOUR_FCM_TOKEN_HERE",
    "title": "Test Notification",
    "message": "This is a test from backend"
  }'
```

## Common Issues:

### Backend not starting:
- Check if service-account-key.json exists in backend folder
- Verify JSON file format is correct
- Check Node.js is installed (node --version)

### FCM tokens not found:
- Verify Android app is storing tokens in Firestore
- Check users collection in Firebase Console
- Look for 'fcmToken' field in user documents

### Network connectivity:
- Android emulator: use http://10.0.2.2:3000
- Physical device: use your computer's IP address
- Check Windows Firewall allows port 3000

## Debugging Steps:

1. **Start backend with debug logs:**
   ```bash
   npm start
   ```

2. **Check Android app logs:**
   - Look for FCM token generation
   - Check HTTP requests to backend
   - Verify notification creation triggers

3. **Test Firebase Console directly:**
   - Send manual push notification
   - Verify FCM setup is working

4. **Check Firestore data:**
   - Verify users have fcmToken field
   - Check notifications are being created
   - Validate user IDs match
