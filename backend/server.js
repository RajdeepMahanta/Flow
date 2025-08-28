const express = require('express');
const admin = require('firebase-admin');
const cors = require('cors');
const helmet = require('helmet');
const morgan = require('morgan');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(helmet());
app.use(cors());
app.use(morgan('combined'));
app.use(express.json({ limit: '10mb' }));

// Initialize Firebase Admin SDK
const serviceAccount = require('./service-account-key.json');

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount),
  projectId: serviceAccount.project_id
});

const messaging = admin.messaging();
const firestore = admin.firestore();

// Health check endpoint
app.get('/health', (req, res) => {
  res.status(200).json({
    status: 'healthy',
    timestamp: new Date().toISOString(),
    service: 'Flow Notification Backend'
  });
});

// Test endpoint to check FCM tokens for a user
app.get('/test-tokens/:userId', async (req, res) => {
  try {
    const { userId } = req.params;
    console.log(`🔍 Checking FCM tokens for user: ${userId}`);

    const userDoc = await firestore.collection('users').doc(userId).get();

    if (!userDoc.exists) {
      return res.status(404).json({
        error: 'User not found',
        userId
      });
    }

    const userData = userDoc.data();
    const fcmToken = userData.fcmToken;

    res.status(200).json({
      userId,
      hasFcmToken: !!fcmToken,
      fcmTokenLength: fcmToken ? fcmToken.length : 0,
      fcmTokenUpdatedAt: userData.fcmTokenUpdatedAt || null,
      tokenPreview: fcmToken ? `${fcmToken.substring(0, 20)}...` : null
    });

  } catch (error) {
    console.error('❌ Error checking FCM tokens:', error);
    res.status(500).json({
      error: 'Failed to check FCM tokens',
      details: error.message
    });
  }
});

// Send notification to specific users
app.post('/send-notification', async (req, res) => {
  try {
    const {
      userIds,
      title,
      message,
      type,
      data = {}
    } = req.body;

    console.log('📱 Received notification request:', {
      userIds: userIds?.length || 0,
      title,
      type
    });

    // Validation
    if (!userIds || !Array.isArray(userIds) || userIds.length === 0) {
      return res.status(400).json({
        error: 'userIds array is required and must not be empty'
      });
    }

    if (!title || !message) {
      return res.status(400).json({
        error: 'title and message are required'
      });
    }

    // Get FCM tokens for the users
    const tokens = await getFCMTokensForUsers(userIds);

    if (tokens.length === 0) {
      console.log('⚠️ No FCM tokens found for users:', userIds);
      return res.status(200).json({
        success: true,
        message: 'No active devices found for target users',
        sentTo: 0
      });
    }

    // Prepare notification payload
    const notificationPayload = {
      notification: {
        title: title,
        body: message
      },
      data: {
        type: type || 'general',
        timestamp: Date.now().toString(),
        ...data
      },
      android: {
        notification: {
          icon: 'ic_notification',
          color: '#6C63FF',
          channelId: 'flow_notifications',
          priority: 'high'
        }
      },
      apns: {
        payload: {
          aps: {
            badge: 1,
            sound: 'default'
          }
        }
      }
    };

    // Send to multiple devices
    const response = await messaging.sendMulticast({
      tokens: tokens,
      ...notificationPayload
    });

    console.log('✅ Notification sent successfully:', {
      successCount: response.successCount,
      failureCount: response.failureCount,
      totalTokens: tokens.length
    });

    // Log any failures
    if (response.failureCount > 0) {
      response.responses.forEach((resp, idx) => {
        if (!resp.success) {
          console.error(`❌ Failed to send to token ${idx}:`, resp.error);
        }
      });
    }

    res.status(200).json({
      success: true,
      successCount: response.successCount,
      failureCount: response.failureCount,
      sentTo: response.successCount
    });

  } catch (error) {
    console.error('❌ Error sending notification:', error);
    res.status(500).json({
      error: 'Failed to send notification',
      details: error.message
    });
  }
});

// Send server notification (matches your app's server notification structure)
app.post('/send-server-notification', async (req, res) => {
  try {
    const {
      targetUserIds,
      type,
      serverId,
      serverName,
      username = null
    } = req.body;

    console.log('🏠 Received server notification request:', {
      type,
      serverName,
      targetUsers: targetUserIds?.length || 0
    });

    // Generate notification content based on type
    const { title, message } = generateServerNotificationContent(type, serverName, username);

    // Send the notification
    const result = await sendNotificationToUsers(targetUserIds, title, message, type, {
      serverId,
      serverName,
      username: username || ''
    });

    res.status(200).json(result);

  } catch (error) {
    console.error('❌ Error sending server notification:', error);
    res.status(500).json({
      error: 'Failed to send server notification',
      details: error.message
    });
  }
});

// Send channel notification (matches your app's channel notification structure)
app.post('/send-channel-notification', async (req, res) => {
  try {
    const {
      targetUserIds,
      type,
      channelId,
      channelName,
      channelType,
      serverId,
      serverName,
      username = null
    } = req.body;

    console.log('📺 Received channel notification request:', {
      type,
      channelName,
      serverName,
      targetUsers: targetUserIds?.length || 0
    });

    // Generate notification content based on type
    const { title, message } = generateChannelNotificationContent(
      type, channelName, channelType, serverName, username
    );

    // Send the notification
    const result = await sendNotificationToUsers(targetUserIds, title, message, type, {
      channelId,
      channelName,
      channelType,
      serverId,
      serverName,
      username: username || ''
    });

    res.status(200).json(result);

  } catch (error) {
    console.error('❌ Error sending channel notification:', error);
    res.status(500).json({
      error: 'Failed to send channel notification',
      details: error.message
    });
  }
});

// Test endpoint to send a notification to yourself
app.post('/test-notification/:userId', async (req, res) => {
  try {
    const { userId } = req.params;
    console.log(`🧪 Sending test notification to user: ${userId}`);

    const result = await sendNotificationToUsers(
      [userId],
      'Test Notification',
      'This is a test notification from your Flow backend!',
      'TEST',
      { testData: 'success' }
    );

    res.status(200).json({
      ...result,
      message: 'Test notification sent'
    });

  } catch (error) {
    console.error('❌ Error sending test notification:', error);
    res.status(500).json({
      error: 'Failed to send test notification',
      details: error.message
    });
  }
});

// Helper function to get FCM tokens for users
async function getFCMTokensForUsers(userIds) {
  try {
    const tokens = [];

    // Process in chunks of 10 (Firestore 'in' query limit)
    for (let i = 0; i < userIds.length; i += 10) {
      const chunk = userIds.slice(i, i + 10);

      const snapshot = await firestore
        .collection('users')
        .where(admin.firestore.FieldPath.documentId(), 'in', chunk)
        .get();

      snapshot.forEach(doc => {
        const data = doc.data();
        if (data.fcmToken) {
          tokens.push(data.fcmToken);
        }
      });
    }

    console.log(`🔍 Found ${tokens.length} FCM tokens for ${userIds.length} users`);
    return tokens;

  } catch (error) {
    console.error('❌ Error fetching FCM tokens:', error);
    return [];
  }
}

// Helper function to send notifications to users
async function sendNotificationToUsers(userIds, title, message, type, data = {}) {
  const tokens = await getFCMTokensForUsers(userIds);

  if (tokens.length === 0) {
    return {
      success: true,
      message: 'No active devices found for target users',
      sentTo: 0
    };
  }

  const response = await messaging.sendMulticast({
    tokens: tokens,
    notification: {
      title: title,
      body: message
    },
    data: {
      type: type || 'general',
      timestamp: Date.now().toString(),
      ...Object.fromEntries(
        Object.entries(data).map(([key, value]) => [key, String(value)])
      )
    },
    android: {
      notification: {
        icon: 'ic_notification',
        color: '#6C63FF',
        channelId: 'flow_notifications',
        priority: 'high'
      }
    }
  });

  return {
    success: true,
    successCount: response.successCount,
    failureCount: response.failureCount,
    sentTo: response.successCount
  };
}

// Generate server notification content (matches your app logic)
function generateServerNotificationContent(type, serverName, username) {
  switch (type) {
    case 'SERVER_JOINED':
      return {
        title: "New Member Joined",
        message: username
          ? `${username} joined the server "${serverName}"`
          : `Someone joined the server "${serverName}"`
      };
    case 'SERVER_LEFT':
      return {
        title: "Member Left",
        message: username
          ? `${username} left the server "${serverName}"`
          : `Someone left the server "${serverName}"`
      };
    case 'MEMBER_KICKED':
      return {
        title: username ? "Member Kicked" : "You Were Kicked",
        message: username
          ? `${username} was kicked from "${serverName}"`
          : `You were kicked from the server "${serverName}"`
      };
    case 'SERVER_CREATED':
      return {
        title: "Server Created",
        message: `Server "${serverName}" was created`
      };
    case 'SERVER_DELETED':
      return {
        title: "Server Deleted",
        message: `Server "${serverName}" was deleted`
      };
    case 'SERVER_RENAMED':
      return {
        title: "Server Renamed",
        message: `Server was renamed to "${serverName}"`
      };
    default:
      return {
        title: "Server Update",
        message: `Server "${serverName}" was updated`
      };
  }
}

// Generate channel notification content (matches your app logic)
function generateChannelNotificationContent(type, channelName, channelType, serverName, username) {
  const channelTypeText = channelType === 'voice' ? 'voice channel' : 'text channel';

  switch (type) {
    case 'CHANNEL_CREATED':
      return {
        title: "Channel Created",
        message: username
          ? `${username} created ${channelTypeText} "${channelName}" in "${serverName}"`
          : `New ${channelTypeText} "${channelName}" was created in "${serverName}"`
      };
    case 'CHANNEL_DELETED':
      return {
        title: "Channel Deleted",
        message: username
          ? `${username} deleted ${channelTypeText} "${channelName}" from "${serverName}"`
          : `The ${channelTypeText} "${channelName}" was deleted from "${serverName}"`
      };
    case 'CHANNEL_RENAMED':
      return {
        title: "Channel Renamed",
        message: username
          ? `${username} renamed a ${channelTypeText} to "${channelName}" in "${serverName}"`
          : `A ${channelTypeText} was renamed to "${channelName}" in "${serverName}"`
      };
    default:
      return {
        title: "Channel Update",
        message: `Channel "${channelName}" was updated in "${serverName}"`
      };
  }
}

// Error handling middleware
app.use((error, req, res, next) => {
  console.error('❌ Unhandled error:', error);
  res.status(500).json({
    error: 'Internal server error',
    details: error.message
  });
});

// 404 handler
app.use((req, res) => {
  res.status(404).json({
    error: 'Endpoint not found',
    availableEndpoints: [
      'GET /health',
      'POST /send-notification',
      'POST /send-server-notification',
      'POST /send-channel-notification',
      'POST /test-notification'
    ]
  });
});

// Start server
app.listen(PORT, () => {
  console.log('🚀 Flow Notification Backend started successfully');
  console.log(`📡 Server running on port ${PORT}`);
  console.log(`🌐 Health check: http://localhost:${PORT}/health`);
  console.log('📱 Ready to send push notifications!');
});

module.exports = app;
