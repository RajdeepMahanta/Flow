const admin = require('firebase-admin');

// Initialize Firebase Admin SDK
const serviceAccount = require('./service-account-key.json');

if (!admin.apps.length) {
  admin.initializeApp({
    credential: admin.credential.cert(serviceAccount),
    projectId: serviceAccount.project_id
  });
}

const messaging = admin.messaging();
const firestore = admin.firestore();

// Test different types of notifications
async function testNotifications() {
  const userId = 'jDxIspEXb9caKvyKfmAJyQyt95H3'; // Your user ID

  console.log('🧪 Testing different notification types...\n');

  try {
    // Get FCM token
    const userDoc = await firestore.collection('users').doc(userId).get();
    const userData = userDoc.data();
    const fcmToken = userData.fcmToken;

    if (!fcmToken) {
      console.log('❌ No FCM token found');
      return;
    }

    console.log('✅ FCM Token found, sending test notifications...\n');

    // Test 1: Server Join Notification
    console.log('📱 Test 1: Server Join Notification');
    await sendTestNotification(fcmToken, {
      title: 'New Member Joined',
      body: 'TestUser joined the server "Test Server"',
      type: 'SERVER_JOINED',
      serverName: 'Test Server',
      serverId: 'test123'
    });

    await delay(2000);

    // Test 2: Server Leave Notification
    console.log('📱 Test 2: Server Leave Notification');
    await sendTestNotification(fcmToken, {
      title: 'Member Left',
      body: 'TestUser left the server "Test Server"',
      type: 'SERVER_LEFT',
      serverName: 'Test Server',
      serverId: 'test123'
    });

    await delay(2000);

    // Test 3: Channel Created Notification
    console.log('📱 Test 3: Channel Created Notification');
    await sendTestNotification(fcmToken, {
      title: 'Channel Created',
      body: 'New text channel "general" was created in "Test Server"',
      type: 'CHANNEL_CREATED',
      channelName: 'general',
      serverName: 'Test Server'
    });

    await delay(2000);

    // Test 4: Member Kicked Notification
    console.log('📱 Test 4: Member Kicked Notification');
    await sendTestNotification(fcmToken, {
      title: 'You Were Kicked',
      body: 'You were kicked from the server "Test Server"',
      type: 'MEMBER_KICKED',
      serverName: 'Test Server'
    });

    console.log('\n🎉 All test notifications sent!');
    console.log('💡 Check your phone for the notifications with the Flow icon');

  } catch (error) {
    console.error('❌ Error testing notifications:', error);
  }

  process.exit(0);
}

async function sendTestNotification(token, data) {
  try {
    const message = {
      notification: {
        title: data.title,
        body: data.body
      },
      data: {
        type: data.type,
        timestamp: Date.now().toString(),
        serverName: data.serverName || '',
        serverId: data.serverId || '',
        channelName: data.channelName || '',
        username: data.username || ''
      },
      android: {
        notification: {
          icon: 'ic_notification',
          color: '#6C63FF',
          channelId: 'flow_notifications',
          priority: 'high',
          sound: 'default'
        }
      },
      apns: {
        payload: {
          aps: {
            badge: 1,
            sound: 'default'
          }
        }
      },
      token: token
    };

    const response = await messaging.send(message);
    console.log(`   ✅ Sent: ${data.title} (ID: ${response})`);

  } catch (error) {
    console.error(`   ❌ Failed: ${data.title} - ${error.message}`);
  }
}

function delay(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

testNotifications();
