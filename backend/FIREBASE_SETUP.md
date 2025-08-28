# Firebase Service Account Setup

## 🔑 Getting Your Firebase Service Account Key

1. **Go to Firebase Console**
   - Open https://console.firebase.google.com/
   - Select your Flow project

2. **Navigate to Service Accounts**
   - Click the gear icon (⚙️) → Project Settings
   - Go to the "Service accounts" tab

3. **Generate Private Key**
   - Click "Generate new private key"
   - A JSON file will be downloaded

4. **Save the Key**
   - Rename the downloaded file to: `service-account-key.json`
   - Move it to this backend folder: `E:\ResumeProjects\Flow\backend\`

## 📁 File Structure Should Look Like:
```
backend/
├── package.json
├── server.js
├── service-account-key.json  ← Your Firebase key goes here
├── .env.example
└── README.md
```

## ⚠️ Security Note
- Never commit `service-account-key.json` to git
- Keep this file secure and private
- It contains admin access to your Firebase project

## 🚀 After Adding the Key
Run this command to start the backend:
```bash
npm start
```

The server will start on http://localhost:3000
