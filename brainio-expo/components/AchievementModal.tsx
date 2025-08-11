import { ThemedText } from '@/components/ThemedText';
import { ThemedView } from '@/components/ThemedView';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { Colors } from '@/constants/Colors';
import { useColorScheme } from '@/hooks/useColorScheme';
import React from 'react';
import { Modal, StyleSheet, TouchableOpacity, View } from 'react-native';

interface AchievementModalProps {
  visible: boolean;
  onClose: () => void;
  score: number;
  total: number;
  xpEarned: number;
}

export default function AchievementModal({ 
  visible, 
  onClose, 
  score, 
  total, 
  xpEarned 
}: AchievementModalProps) {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];
  
  const percentage = Math.round((score / total) * 100);
  const isPerfect = percentage === 100;

  return (
    <Modal
      visible={visible}
      transparent
      animationType="fade"
      onRequestClose={onClose}
    >
      <View style={styles.overlay}>
        <ThemedView style={styles.modal}>
          <View style={styles.header}>
            {isPerfect ? (
              <View style={styles.perfectIcon}>
                <IconSymbol name="crown.fill" size={48} color="#FFD700" />
              </View>
            ) : (
              <View style={styles.scoreIcon}>
                <IconSymbol name="star.fill" size={48} color="#FF9800" />
              </View>
            )}
            <ThemedText type="title" style={styles.title}>
              {isPerfect ? 'Hoàn hảo!' : 'Chúc mừng!'}
            </ThemedText>
            <ThemedText type="default" style={styles.subtitle}>
              Bạn đã hoàn thành bài học
            </ThemedText>
          </View>

          <View style={styles.scoreContainer}>
            <View style={styles.scoreCard}>
              <ThemedText type="defaultSemiBold" style={styles.scoreLabel}>
                Điểm số
              </ThemedText>
              <ThemedText type="title" style={styles.scoreText}>
                {score}/{total}
              </ThemedText>
              <View style={styles.percentageBar}>
                <View 
                  style={[
                    styles.percentageFill, 
                    { 
                      width: `${percentage}%`,
                      backgroundColor: isPerfect ? '#4CAF50' : '#FF9800'
                    }
                  ]} 
                />
              </View>
              <ThemedText type="default" style={styles.percentageText}>
                {percentage}% chính xác
              </ThemedText>
            </View>
          </View>

          <View style={styles.xpContainer}>
            <View style={styles.xpCard}>
              <IconSymbol name="bolt.fill" size={24} color="#FFD700" />
              <ThemedText type="defaultSemiBold" style={styles.xpText}>
                +{xpEarned} XP
              </ThemedText>
            </View>
          </View>

          <View style={styles.feedbackContainer}>
            {isPerfect ? (
              <ThemedText type="default" style={styles.feedbackText}>
                Tuyệt vời! Bạn đã trả lời đúng tất cả câu hỏi. Hãy tiếp tục duy trì phong độ này!
              </ThemedText>
            ) : percentage >= 80 ? (
              <ThemedText type="default" style={styles.feedbackText}>
                Rất tốt! Bạn đã làm rất tốt. Hãy luyện tập thêm để đạt điểm tối đa.
              </ThemedText>
            ) : (
              <ThemedText type="default" style={styles.feedbackText}>
                Không sao! Hãy ôn tập lại và thử lại để cải thiện kết quả.
              </ThemedText>
            )}
          </View>

          <TouchableOpacity style={styles.closeButton} onPress={onClose}>
            <ThemedText type="defaultSemiBold" style={styles.closeButtonText}>
              Tiếp tục
            </ThemedText>
          </TouchableOpacity>
        </ThemedView>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(0, 0, 0, 0.5)',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 20,
  },
  modal: {
    backgroundColor: '#FFFFFF',
    borderRadius: 20,
    padding: 24,
    width: '100%',
    maxWidth: 400,
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 8,
    elevation: 8,
  },
  header: {
    alignItems: 'center',
    marginBottom: 24,
  },
  perfectIcon: {
    marginBottom: 16,
  },
  scoreIcon: {
    marginBottom: 16,
  },
  title: {
    marginBottom: 8,
    textAlign: 'center',
  },
  subtitle: {
    textAlign: 'center',
    color: '#666',
  },
  scoreContainer: {
    width: '100%',
    marginBottom: 24,
  },
  scoreCard: {
    backgroundColor: '#F8F9FA',
    padding: 20,
    borderRadius: 16,
    alignItems: 'center',
  },
  scoreLabel: {
    marginBottom: 8,
    color: '#666',
  },
  scoreText: {
    fontSize: 32,
    color: '#4CAF50',
    marginBottom: 16,
  },
  percentageBar: {
    width: '100%',
    height: 8,
    backgroundColor: '#E0E0E0',
    borderRadius: 4,
    overflow: 'hidden',
    marginBottom: 8,
  },
  percentageFill: {
    height: '100%',
    borderRadius: 4,
  },
  percentageText: {
    color: '#666',
  },
  xpContainer: {
    width: '100%',
    marginBottom: 24,
  },
  xpCard: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#FFF3E0',
    padding: 16,
    borderRadius: 12,
    gap: 8,
  },
  xpText: {
    fontSize: 18,
    color: '#FF9800',
  },
  feedbackContainer: {
    width: '100%',
    marginBottom: 24,
  },
  feedbackText: {
    textAlign: 'center',
    lineHeight: 20,
    color: '#666',
  },
  closeButton: {
    backgroundColor: '#4CAF50',
    paddingHorizontal: 32,
    paddingVertical: 12,
    borderRadius: 12,
  },
  closeButtonText: {
    color: 'white',
  },
}); 