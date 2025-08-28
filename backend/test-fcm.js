const admin = require('firebase-admin');

// Initialize Firebase Admin SDK
const serviceAccount = require('./service-account-key.json');

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount),
  projectId: serviceAccount.project_id
});

const messaging = admin.messaging();
const firestore = admin.firestore();

async function testFCMSetup() {
  const userId = 'jDxIspEXb9caKvyKfmAJyQyt95H3'; // Your user ID from logs

  console.log('🔍 Testing FCM setup for user:', userId);

  try {
    // Check if user document exists and has FCM token
    const userDoc = await firestore.collection('users').doc(userId).get();

    if (!userDoc.exists) {
      console.log('❌ User document not found in Firestore');
      return;
    }

    const userData = userDoc.data();
    const fcmToken = userData.fcmToken;

    console.log('📋 User data found:');
    console.log('  - Has FCM token:', !!fcmToken);
    console.log('  - Token length:', fcmToken ? fcmToken.length : 0);
    console.log('  - Token updated:', userData.fcmTokenUpdatedAt || 'Never');
    console.log('  - Token preview:', fcmToken ? `${fcmToken.substring(0, 30)}...` : 'None');

    if (!fcmToken) {
      console.log('⚠️ No FCM token found. Make sure the app is generating and saving tokens correctly.');
      return;
    }

    // Test sending a notification
    console.log('\n🧪 Sending test notification...');

    const message = {
      notification: {
        title: 'Test Notification',
        body: 'This is a test from your Flow backend!'
      },
      data: {
        type: 'TEST',
        timestamp: Date.now().toString(),
        testData: 'success'
      },
      android: {
        notification: {
          icon: 'ic_notification',
          color: '#6C63FF',
          channelId: 'flow_notifications',
          priority: 'high'
        }
      },
      token: fcmToken
    };

    const response = await messaging.send(message);
    console.log('✅ Test notification sent successfully!');
    console.log('📱 Message ID:', response);

    console.log('\n🎉 FCM setup is working correctly!');
    console.log('💡 If you didn\'t receive the notification, check:');
    console.log('   1. Your phone\'s notification settings');
    console.log('   2. App notification permissions');
    console.log('   3. Battery optimization settings');
    console.log('   4. App is in foreground or background');

  } catch (error) {
    console.error('❌ Error testing FCM setup:', error);

    if (error.code === 'messaging/invalid-registration-token') {
      console.log('💡 The FCM token might be expired or invalid. Try generating a new token.');
    } else if (error.code === 'messaging/registration-token-not-registered') {
      console.log('💡 The FCM token is not registered with FCM. Check if the app is properly configured.');
    }
  }

  process.exit(0);
}

testFCMSetup();
