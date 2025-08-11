import { ThemedText } from '@/components/ThemedText';
import { ThemedView } from '@/components/ThemedView';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { Colors } from '@/constants/Colors';
import { useColorScheme } from '@/hooks/useColorScheme';
import React from 'react';
import { ScrollView, StyleSheet, TouchableOpacity, View } from 'react-native';
import ApiTest from '@/components/ApiTest';

const achievements = [
  {
    id: 1,
    title: 'Người mới bắt đầu',
    description: 'Hoàn thành bài học đầu tiên',
    icon: 'star.fill',
    color: '#FFD700',
    unlocked: true,
  },
  {
    id: 2,
    title: 'Streak 7 ngày',
    description: 'Học liên tiếp 7 ngày',
    icon: 'flame.fill',
    color: '#FF6B35',
    unlocked: true,
  },
  {
    id: 3,
    title: '1000 XP',
    description: 'Đạt được 1000 điểm XP',
    icon: 'trophy.fill',
    color: '#FFB800',
    unlocked: true,
  },
  {
    id: 4,
    title: 'Hoàn hảo',
    description: 'Đạt điểm tối đa trong 10 bài học',
    icon: 'crown.fill',
    color: '#764BA2',
    unlocked: false,
  },
];

const settings = [
  {
    id: 1,
    title: 'Thông báo',
    description: 'Cài đặt thông báo học tập',
    icon: 'bell.fill',
    color: '#2196F3',
  },
  {
    id: 2,
    title: 'Âm thanh',
    description: 'Bật/tắt âm thanh',
    icon: 'speaker.wave.2.fill',
    color: '#4CAF50',
  },
  {
    id: 3,
    title: 'Ngôn ngữ',
    description: 'Thay đổi ngôn ngữ học',
    icon: 'globe',
    color: '#FF9800',
  },
  {
    id: 4,
    title: 'Tài khoản',
    description: 'Quản lý thông tin cá nhân',
    icon: 'person.circle.fill',
    color: '#9C27B0',
  },
];

export default function ProfileScreen() {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];

  return (
    <ScrollView style={styles.container}>
      {/* Thông tin người dùng */}
      <ThemedView style={styles.userSection}>
        <View style={styles.avatarContainer}>
          <View style={styles.avatar}>
            <IconSymbol name="person.fill" size={32} color={colors.tint} />
          </View>
          <View style={styles.userInfo}>
            <ThemedText type="title">Người học</ThemedText>
            <ThemedText type="default">Cấp độ: Trung cấp</ThemedText>
          </View>
        </View>
        
        <View style={styles.statsRow}>
          <View style={styles.statItem}>
            <ThemedText type="defaultSemiBold" style={styles.statNumber}>1,250</ThemedText>
            <ThemedText type="default">Điểm XP</ThemedText>
          </View>
          <View style={styles.statItem}>
            <ThemedText type="defaultSemiBold" style={styles.statNumber}>42</ThemedText>
            <ThemedText type="default">Bài học</ThemedText>
          </View>
          <View style={styles.statItem}>
            <ThemedText type="defaultSemiBold" style={styles.statNumber}>7</ThemedText>
            <ThemedText type="default">Ngày liên tiếp</ThemedText>
          </View>
        </View>
      </ThemedView>

      {/* Thành tích */}
      <ThemedView style={styles.achievementsSection}>
        <ThemedText type="subtitle">Thành tích</ThemedText>
        <View style={styles.achievementsGrid}>
          {achievements.map((achievement) => (
            <TouchableOpacity key={achievement.id} style={styles.achievementCard}>
              <View style={[
                styles.achievementIcon, 
                { 
                  backgroundColor: achievement.unlocked ? achievement.color : '#E0E0E0',
                  opacity: achievement.unlocked ? 1 : 0.5
                }
              ]}>
                <IconSymbol 
                  name={achievement.icon} 
                  size={24} 
                  color={achievement.unlocked ? "white" : "#999"} 
                />
              </View>
              <View style={styles.achievementInfo}>
                <ThemedText type="defaultSemiBold" style={achievement.unlocked ? {} : styles.lockedText}>
                  {achievement.title}
                </ThemedText>
                <ThemedText type="default" style={achievement.unlocked ? {} : styles.lockedText}>
                  {achievement.description}
                </ThemedText>
              </View>
              {achievement.unlocked && (
                <IconSymbol name="checkmark.circle.fill" size={20} color="#4CAF50" />
              )}
            </TouchableOpacity>
          ))}
        </View>
      </ThemedView>

      {/* Cài đặt */}
      <ThemedView style={styles.settingsSection}>
        <ThemedText type="subtitle">Cài đặt</ThemedText>
        <View style={styles.settingsGrid}>
          {settings.map((setting) => (
            <TouchableOpacity key={setting.id} style={styles.settingCard}>
              <View style={[styles.settingIcon, { backgroundColor: setting.color }]}>
                <IconSymbol name={setting.icon} size={20} color="white" />
              </View>
              <View style={styles.settingInfo}>
                <ThemedText type="defaultSemiBold">{setting.title}</ThemedText>
                <ThemedText type="default">{setting.description}</ThemedText>
              </View>
              <IconSymbol name="chevron.right" size={20} color={colors.text} />
            </TouchableOpacity>
          ))}
        </View>
      </ThemedView>

      {/* Thống kê học tập */}
      <ThemedView style={styles.statsSection}>
        <ThemedText type="subtitle">Thống kê học tập</ThemedText>
        <View style={styles.statsCards}>
          <View style={styles.statCard}>
            <IconSymbol name="clock.fill" size={24} color="#2196F3" />
            <ThemedText type="defaultSemiBold" style={styles.statCardNumber}>12</ThemedText>
            <ThemedText type="default">Giờ học</ThemedText>
          </View>
          <View style={styles.statCard}>
            <IconSymbol name="checkmark.circle.fill" size={24} color="#4CAF50" />
            <ThemedText type="defaultSemiBold" style={styles.statCardNumber}>156</ThemedText>
            <ThemedText type="default">Bài tập hoàn thành</ThemedText>
          </View>
          <View style={styles.statCard}>
            <IconSymbol name="percent" size={24} color="#FF9800" />
            <ThemedText type="defaultSemiBold" style={styles.statCardNumber}>85%</ThemedText>
            <ThemedText type="default">Độ chính xác</ThemedText>
          </View>
        </View>
      </ThemedView>

      {/* API Test Section */}
      <ThemedView style={styles.apiTestSection}>
        <ThemedText type="subtitle">Test API Connection</ThemedText>
        <ApiTest />
      </ThemedView>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 16,
  },
  userSection: {
    marginBottom: 24,
    gap: 16,
  },
  avatarContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 16,
  },
  avatar: {
    width: 80,
    height: 80,
    borderRadius: 40,
    backgroundColor: '#F0F0F0',
    justifyContent: 'center',
    alignItems: 'center',
  },
  userInfo: {
    flex: 1,
  },
  statsRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  statItem: {
    flex: 1,
    alignItems: 'center',
    padding: 12,
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    marginHorizontal: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  statNumber: {
    fontSize: 20,
    color: '#4CAF50',
  },
  achievementsSection: {
    marginBottom: 24,
    gap: 12,
  },
  achievementsGrid: {
    gap: 12,
  },
  achievementCard: {
    flexDirection: 'row',
    alignItems: 'center',
    padding: 16,
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  achievementIcon: {
    width: 48,
    height: 48,
    borderRadius: 24,
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 12,
  },
  achievementInfo: {
    flex: 1,
    gap: 4,
  },
  lockedText: {
    color: '#999',
  },
  settingsSection: {
    marginBottom: 24,
    gap: 12,
  },
  settingsGrid: {
    gap: 12,
  },
  settingCard: {
    flexDirection: 'row',
    alignItems: 'center',
    padding: 16,
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  settingIcon: {
    width: 40,
    height: 40,
    borderRadius: 20,
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 12,
  },
  settingInfo: {
    flex: 1,
    gap: 4,
  },
  statsSection: {
    gap: 12,
  },
  statsCards: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  statCard: {
    flex: 1,
    alignItems: 'center',
    padding: 16,
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    marginHorizontal: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
    gap: 8,
  },
  statCardNumber: {
    fontSize: 20,
    color: '#4CAF50',
  },
  apiTestSection: {
    marginBottom: 24,
    gap: 12,
  },
}); 