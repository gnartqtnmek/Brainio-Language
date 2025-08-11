import AsyncStorage from '@react-native-async-storage/async-storage';
import NetInfo from '@react-native-community/netinfo';

// Cấu hình offline storage
const OFFLINE_STORAGE_KEYS = {
  LESSONS: 'offline_lessons',
  USER_PROGRESS: 'offline_user_progress',
  EXERCISES: 'offline_exercises',
  USER_DATA: 'offline_user_data',
  SYNC_QUEUE: 'offline_sync_queue',
};

export interface OfflineData {
  lessons: any[];
  userProgress: any[];
  exercises: any[];
  userData: any;
  lastSync: string;
}

export interface SyncItem {
  id: string;
  type: 'progress' | 'exercise' | 'profile';
  data: any;
  timestamp: string;
}

class OfflineStorageService {
  // Kiểm tra kết nối mạng
  async isOnline(): Promise<boolean> {
    const netInfo = await NetInfo.fetch();
    return netInfo.isConnected ?? false;
  }

  // Lưu dữ liệu offline
  async saveOfflineData(key: string, data: any): Promise<void> {
    try {
      await AsyncStorage.setItem(key, JSON.stringify(data));
    } catch (error) {
      console.error('Error saving offline data:', error);
    }
  }

  // Lấy dữ liệu offline
  async getOfflineData(key: string): Promise<any | null> {
    try {
      const data = await AsyncStorage.getItem(key);
      return data ? JSON.parse(data) : null;
    } catch (error) {
      console.error('Error getting offline data:', error);
      return null;
    }
  }

  // Lưu bài học offline
  async saveLessonsOffline(lessons: any[]): Promise<void> {
    const offlineData = {
      lessons,
      lastSync: new Date().toISOString(),
    };
    await this.saveOfflineData(OFFLINE_STORAGE_KEYS.LESSONS, offlineData);
  }

  // Lấy bài học offline
  async getLessonsOffline(): Promise<any[]> {
    const data = await this.getOfflineData(OFFLINE_STORAGE_KEYS.LESSONS);
    return data?.lessons || [];
  }

  // Lưu tiến độ người dùng offline
  async saveUserProgressOffline(progress: any[]): Promise<void> {
    await this.saveOfflineData(OFFLINE_STORAGE_KEYS.USER_PROGRESS, progress);
  }

  // Lấy tiến độ người dùng offline
  async getUserProgressOffline(): Promise<any[]> {
    const data = await this.getOfflineData(OFFLINE_STORAGE_KEYS.USER_PROGRESS);
    return data || [];
  }

  // Thêm item vào queue đồng bộ
  async addToSyncQueue(item: SyncItem): Promise<void> {
    try {
      const queue = await this.getOfflineData(OFFLINE_STORAGE_KEYS.SYNC_QUEUE) || [];
      queue.push(item);
      await this.saveOfflineData(OFFLINE_STORAGE_KEYS.SYNC_QUEUE, queue);
    } catch (error) {
      console.error('Error adding to sync queue:', error);
    }
  }

  // Lấy queue đồng bộ
  async getSyncQueue(): Promise<SyncItem[]> {
    const data = await this.getOfflineData(OFFLINE_STORAGE_KEYS.SYNC_QUEUE);
    return data || [];
  }

  // Xóa item đã đồng bộ khỏi queue
  async removeFromSyncQueue(itemId: string): Promise<void> {
    try {
      const queue = await this.getSyncQueue();
      const filteredQueue = queue.filter(item => item.id !== itemId);
      await this.saveOfflineData(OFFLINE_STORAGE_KEYS.SYNC_QUEUE, filteredQueue);
    } catch (error) {
      console.error('Error removing from sync queue:', error);
    }
  }

  // Xóa tất cả dữ liệu offline
  async clearAllOfflineData(): Promise<void> {
    try {
      await AsyncStorage.multiRemove(Object.values(OFFLINE_STORAGE_KEYS));
    } catch (error) {
      console.error('Error clearing offline data:', error);
    }
  }

  // Kiểm tra dữ liệu offline có sẵn
  async hasOfflineData(): Promise<boolean> {
    const lessons = await this.getOfflineData(OFFLINE_STORAGE_KEYS.LESSONS);
    return !!lessons;
  }

  // Lấy thời gian đồng bộ cuối cùng
  async getLastSyncTime(): Promise<string | null> {
    const data = await this.getOfflineData(OFFLINE_STORAGE_KEYS.LESSONS);
    return data?.lastSync || null;
  }
}

export const offlineStorageService = new OfflineStorageService();
export default offlineStorageService;
