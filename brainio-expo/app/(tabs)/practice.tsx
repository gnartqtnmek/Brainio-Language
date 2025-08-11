import { ThemedText } from '@/components/ThemedText';
import { ThemedView } from '@/components/ThemedView';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { Colors } from '@/constants/Colors';
import { useColorScheme } from '@/hooks/useColorScheme';
import React from 'react';
import { ScrollView, StyleSheet, TouchableOpacity, View } from 'react-native';

const practiceTypes = [
  {
    id: 1,
    title: 'Dịch câu',
    description: 'Dịch từ tiếng Việt sang tiếng Anh',
    icon: 'arrow.left.arrow.right',
    color: '#4CAF50',
    difficulty: 'Dễ',
    xp: 10,
  },
  {
    id: 2,
    title: 'Chọn từ đúng',
    description: 'Chọn từ phù hợp với hình ảnh',
    icon: 'photo.fill',
    color: '#2196F3',
    difficulty: 'Trung bình',
    xp: 15,
  },
  {
    id: 3,
    title: 'Sắp xếp từ',
    description: 'Sắp xếp các từ thành câu hoàn chỉnh',
    icon: 'textformat.abc',
    color: '#FF9800',
    difficulty: 'Khó',
    xp: 20,
  },
  {
    id: 4,
    title: 'Nghe và chọn',
    description: 'Nghe phát âm và chọn từ đúng',
    icon: 'speaker.wave.2.fill',
    color: '#9C27B0',
    difficulty: 'Trung bình',
    xp: 15,
  },
  {
    id: 5,
    title: 'Điền từ còn thiếu',
    description: 'Điền từ thích hợp vào chỗ trống',
    icon: 'pencil.and.outline',
    color: '#F44336',
    difficulty: 'Khó',
    xp: 25,
  },
  {
    id: 6,
    title: 'Ghép từ',
    description: 'Ghép từ tiếng Việt với nghĩa tiếng Anh',
    icon: 'link',
    color: '#607D8B',
    difficulty: 'Dễ',
    xp: 12,
  },
];

const dailyChallenges = [
  {
    id: 1,
    title: 'Thử thách ngày',
    description: 'Hoàn thành 5 bài tập để nhận 50 XP',
    progress: 3,
    total: 5,
    reward: 50,
  },
  {
    id: 2,
    title: 'Streak 7 ngày',
    description: 'Học liên tiếp 7 ngày để nhận 100 XP',
    progress: 5,
    total: 7,
    reward: 100,
  },
];

export default function PracticeScreen() {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];

  return (
    <ScrollView style={styles.container}>
      <ThemedView style={styles.header}>
        <ThemedText type="title">Luyện tập</ThemedText>
        <ThemedText type="default">Củng cố kiến thức với các bài tập</ThemedText>
      </ThemedView>

      {/* Thử thách hàng ngày */}
      <ThemedView style={styles.challengesSection}>
        <ThemedText type="subtitle">Thử thách hàng ngày</ThemedText>
        {dailyChallenges.map((challenge) => (
          <TouchableOpacity key={challenge.id} style={styles.challengeCard}>
            <View style={styles.challengeInfo}>
              <ThemedText type="defaultSemiBold">{challenge.title}</ThemedText>
              <ThemedText type="default">{challenge.description}</ThemedText>
              <View style={styles.challengeProgress}>
                <View style={styles.progressBar}>
                  <View 
                    style={[
                      styles.progressFill, 
                      { width: `${(challenge.progress / challenge.total) * 100}%` }
                    ]} 
                  />
                </View>
                <ThemedText type="default" style={styles.progressText}>
                  {challenge.progress}/{challenge.total}
                </ThemedText>
              </View>
            </View>
            <View style={styles.rewardBadge}>
              <ThemedText type="default" style={styles.rewardText}>{challenge.reward} XP</ThemedText>
            </View>
          </TouchableOpacity>
        ))}
      </ThemedView>

      {/* Các loại bài tập */}
      <ThemedView style={styles.practiceSection}>
        <ThemedText type="subtitle">Loại bài tập</ThemedText>
        <View style={styles.practiceGrid}>
          {practiceTypes.map((practice) => (
            <TouchableOpacity key={practice.id} style={styles.practiceCard}>
              <View style={[styles.practiceIcon, { backgroundColor: practice.color }]}>
                <IconSymbol name={practice.icon} size={24} color="white" />
              </View>
              <View style={styles.practiceInfo}>
                <ThemedText type="defaultSemiBold">{practice.title}</ThemedText>
                <ThemedText type="default" style={styles.practiceDescription}>
                  {practice.description}
                </ThemedText>
                <View style={styles.practiceMeta}>
                  <View style={[styles.difficultyBadge, { backgroundColor: practice.color + '20' }]}>
                    <ThemedText type="default" style={[styles.difficultyText, { color: practice.color }]}>
                      {practice.difficulty}
                    </ThemedText>
                  </View>
                  <View style={styles.xpBadge}>
                    <ThemedText type="default" style={styles.xpText}>{practice.xp} XP</ThemedText>
                  </View>
                </View>
              </View>
            </TouchableOpacity>
          ))}
        </View>
      </ThemedView>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 16,
  },
  header: {
    marginBottom: 24,
    gap: 8,
  },
  challengesSection: {
    marginBottom: 24,
    gap: 12,
  },
  challengeCard: {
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
  challengeInfo: {
    flex: 1,
    gap: 8,
  },
  challengeProgress: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  progressBar: {
    flex: 1,
    height: 6,
    backgroundColor: '#E0E0E0',
    borderRadius: 3,
    overflow: 'hidden',
  },
  progressFill: {
    height: '100%',
    backgroundColor: '#4CAF50',
    borderRadius: 3,
  },
  progressText: {
    fontSize: 12,
    minWidth: 30,
  },
  rewardBadge: {
    backgroundColor: '#FFF3E0',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 16,
  },
  rewardText: {
    fontSize: 12,
    color: '#FF9800',
    fontWeight: '600',
  },
  practiceSection: {
    gap: 16,
  },
  practiceGrid: {
    gap: 12,
  },
  practiceCard: {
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
  practiceIcon: {
    width: 48,
    height: 48,
    borderRadius: 24,
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 12,
  },
  practiceInfo: {
    flex: 1,
    gap: 4,
  },
  practiceDescription: {
    fontSize: 12,
    color: '#666',
  },
  practiceMeta: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    marginTop: 4,
  },
  difficultyBadge: {
    paddingHorizontal: 8,
    paddingVertical: 2,
    borderRadius: 8,
  },
  difficultyText: {
    fontSize: 10,
    fontWeight: '600',
  },
  xpBadge: {
    backgroundColor: '#FFF3E0',
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 8,
  },
  xpText: {
    fontSize: 10,
    color: '#FF9800',
    fontWeight: '600',
  },
}); 