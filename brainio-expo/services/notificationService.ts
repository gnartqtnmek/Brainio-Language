import * as Notifications from 'expo-notifications';
import * as Device from 'expo-device';
import { Platform } from 'react-native';

// Cấu hình notifications
Notifications.setNotificationHandler({
  handleNotification: async () => ({
    shouldShowAlert: true,
    shouldPlaySound: true,
    shouldSetBadge: false,
  }),
});

export interface NotificationData {
  title: string;
  body: string;
  data?: any;
  sound?: boolean;
  badge?: number;
}

class NotificationService {
  // Đăng ký push notifications
  async registerForPushNotifications(): Promise<string | null> {
    let token: string | null = null;

    if (Platform.OS === 'android') {
      await Notifications.setNotificationChannelAsync('default', {
        name: 'default',
        importance: Notifications.AndroidImportance.MAX,
        vibrationPattern: [0, 250, 250, 250],
        lightColor: '#FF231F7C',
      });
    }

    if (Device.isDevice) {
      const { status: existingStatus } = await Notifications.getPermissionsAsync();
      let finalStatus = existingStatus;
      
      if (existingStatus !== 'granted') {
        const { status } = await Notifications.requestPermissionsAsync();
        finalStatus = status;
      }
      
      if (finalStatus !== 'granted') {
        console.log('Failed to get push token for push notification!');
        return null;
      }
      
      token = (await Notifications.getExpoPushTokenAsync({
        projectId: 'your-project-id-here', // Thay bằng project ID thực tế
      })).data;
    } else {
      console.log('Must use physical device for Push Notifications');
    }

    return token;
  }

  // Gửi local notification
  async scheduleLocalNotification(notification: NotificationData, trigger?: any): Promise<string> {
    const notificationId = await Notifications.scheduleNotificationAsync({
      content: {
        title: notification.title,
        body: notification.body,
        data: notification.data || {},
        sound: notification.sound !== false,
        badge: notification.badge,
      },
      trigger: trigger || null,
    });

    return notificationId;
  }

  // Gửi notification ngay lập tức
  async sendImmediateNotification(notification: NotificationData): Promise<void> {
    await Notifications.scheduleNotificationAsync({
      content: {
        title: notification.title,
        body: notification.body,
        data: notification.data || {},
        sound: notification.sound !== false,
        badge: notification.badge,
      },
      trigger: null,
    });
  }

  // Lên lịch notification hàng ngày
  async scheduleDailyReminder(hour: number, minute: number): Promise<string> {
    return await this.scheduleLocalNotification(
      {
        title: 'Nhắc nhở học tập',
        body: 'Đã đến giờ học tập rồi! Hãy mở Brainio và tiếp tục hành trình học ngôn ngữ.',
        data: { type: 'daily_reminder' },
      },
      {
        hour,
        minute,
        repeats: true,
      }
    );
  }

  // Lên lịch notification cho bài học mới
  async scheduleLessonReminder(lessonTitle: string, delayMinutes: number): Promise<string> {
    return await this.scheduleLocalNotification(
      {
        title: 'Bài học mới sẵn sàng',
        body: `Bài học "${lessonTitle}" đã sẵn sàng cho bạn!`,
        data: { type: 'lesson_reminder', lessonTitle },
      },
      {
        seconds: delayMinutes * 60,
      }
    );
  }

  // Lên lịch notification cho streak
  async scheduleStreakReminder(): Promise<string> {
    return await this.scheduleLocalNotification(
      {
        title: 'Duy trì streak!',
        body: 'Đừng để streak của bạn bị mất! Hãy hoàn thành ít nhất 1 bài học hôm nay.',
        data: { type: 'streak_reminder' },
      },
      {
        hour: 20, // 8 PM
        minute: 0,
        repeats: true,
      }
    );
  }

  // Hủy notification
  async cancelNotification(notificationId: string): Promise<void> {
    await Notifications.cancelScheduledNotificationAsync(notificationId);
  }

  // Hủy tất cả notifications
  async cancelAllNotifications(): Promise<void> {
    await Notifications.cancelAllScheduledNotificationsAsync();
  }

  // Lấy tất cả scheduled notifications
  async getScheduledNotifications(): Promise<Notifications.NotificationRequest[]> {
    return await Notifications.getAllScheduledNotificationsAsync();
  }

  // Lắng nghe notification events
  addNotificationReceivedListener(listener: (notification: Notifications.Notification) => void) {
    return Notifications.addNotificationReceivedListener(listener);
  }

  // Lắng nghe notification response (khi user tap vào notification)
  addNotificationResponseReceivedListener(
    listener: (response: Notifications.NotificationResponse) => void
  ) {
    return Notifications.addNotificationResponseReceivedListener(listener);
  }

  // Xóa notification listener
  removeNotificationSubscription(subscription: Notifications.Subscription) {
    subscription.remove();
  }
}

export const notificationService = new NotificationService();
export default notificationService;
