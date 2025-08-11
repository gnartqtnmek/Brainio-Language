import { ThemedText } from '@/components/ThemedText';
import { ThemedView } from '@/components/ThemedView';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { Colors } from '@/constants/Colors';
import { useAuth } from '@/contexts/AuthContext';
import { useLessons } from '@/contexts/LessonContext';
import { useColorScheme } from '@/hooks/useColorScheme';
import { router } from 'expo-router';
import { ScrollView, StyleSheet, TouchableOpacity, View, Image, RefreshControl } from 'react-native';
import { useState, useEffect } from 'react';
import { apiService, DailyChallenge, Achievement, User } from '@/services/api';
import HeaderWithMascot from '@/components/HeaderWithMascot';

export default function HomeScreen() {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];
  const { user, isAuthenticated } = useAuth();
  const { lessons, isLoading, refreshLessons } = useLessons();
  
  const [stats, setStats] = useState({
    totalXP: 0,
    totalLessons: 0,
    streak: 0,
    accuracy: 0,
    level: 'Beginner'
  });
  const [dailyChallenges, setDailyChallenges] = useState<DailyChallenge[]>([]);
  const [recentAchievements, setRecentAchievements] = useState<Achievement[]>([]);
  const [refreshing, setRefreshing] = useState(false);
  const [userProfile, setUserProfile] = useState<User | null>(null);

  useEffect(() => {
    if (isAuthenticated) {
      loadUserData();
    }
  }, [isAuthenticated]);

  const loadUserData = async () => {
    try {
      await Promise.all([
        loadUserStats(),
        loadUserProfile(),
        loadDailyChallenges(),
        loadRecentAchievements(),
        refreshLessons()
      ]);
    } catch (error) {
      console.error('Error loading user data:', error);
    }
  };

  const onRefresh = async () => {
    setRefreshing(true);
    try {
      await loadUserData();
    } finally {
      setRefreshing(false);
    }
  };

  const loadUserStats = async () => {
    try {
      const response = await apiService.getUserStatistics();
      if (response.success && response.data) {
        setStats(response.data);
      }
    } catch (error) {
      console.error('Error loading user stats:', error);
    }
  };

  const loadUserProfile = async () => {
    try {
      const response = await apiService.getUserProfile();
      if (response.success && response.data) {
        setUserProfile(response.data);
      }
    } catch (error) {
      console.error('Error loading user profile:', error);
    }
  };

  const loadDailyChallenges = async () => {
    try {
      const response = await apiService.getDailyChallenges();
      if (response.success && response.data) {
        setDailyChallenges(response.data);
      }
    } catch (error) {
      console.error('Error loading daily challenges:', error);
    }
  };

  const loadRecentAchievements = async () => {
    try {
      const response = await apiService.getUserAchievements();
      if (response.success && response.data) {
        setRecentAchievements(response.data.slice(0, 3));
      }
    } catch (error) {
      console.error('Error loading achievements:', error);
    }
  };

  // Get next lessons to complete
  const nextLessons = lessons
    .filter(lesson => !lesson.isCompleted)
    .slice(0, 3);

  // Calculate daily progress
  const completedToday = lessons.filter(lesson => lesson.isCompleted).length;
  const totalLessons = lessons.length;
  const dailyProgress = totalLessons > 0 ? (completedToday / totalLessons) * 100 : 0;

  if (!isAuthenticated) {
    return (
      <ThemedView style={styles.container}>
        <HeaderWithMascot
          title="Brainio"
          subtitle="Học ngoại ngữ thông minh"
          showMascot={true}
          mascotSize={120}
        />
        <View style={styles.loginContainer}>
          <ThemedText type="default" style={styles.loginMessage}>
            Vui lòng đăng nhập để bắt đầu học tập
          </ThemedText>
          <TouchableOpacity 
            style={[styles.loginButton, { backgroundColor: colors.primary }]}
            onPress={() => router.push('/login')}
          >
            <ThemedText type="defaultSemiBold" style={styles.loginButtonText}>
              Đăng nhập
            </ThemedText>
          </TouchableOpacity>
        </View>
      </ThemedView>
    );
  }

  return (
    <ScrollView 
      style={styles.container} 
      showsVerticalScrollIndicator={false}
      refreshControl={
        <RefreshControl refreshing={refreshing} onRefresh={onRefresh} />
      }
    >
      {/* Header với mascot */}
      <HeaderWithMascot
        title="Xin chào!"
        subtitle={`Chào mừng bạn quay trở lại, ${userProfile?.username || user?.username || 'Người học'}!`}
        showMascot={true}
        mascotSize={80}
        rightAction={{
          icon: 'bell.fill',
          onPress: () => router.push('/notifications'),
        }}
      />

      {/* Thống kê tổng quan */}
      <ThemedView style={styles.statsSection}>
        <View style={styles.statsHeader}>
          <ThemedText type="subtitle">Thống kê học tập</ThemedText>
          <View style={styles.streakContainer}>
            <IconSymbol name="flame.fill" size={20} color="#FF6B35" />
            <ThemedText type="defaultSemiBold" style={styles.streakText}>
              {stats.streak} ngày
            </ThemedText>
          </View>
        </View>
        
        <View style={styles.statsGrid}>
          <View style={[styles.statCard, { backgroundColor: colors.card }]}>
            <View style={[styles.statIcon, { backgroundColor: colors.success + '20' }]}>
              <IconSymbol name="book.fill" size={24} color={colors.success} />
            </View>
            <ThemedText type="defaultSemiBold" style={styles.statNumber}>{stats.totalLessons}</ThemedText>
            <ThemedText type="default" style={styles.statLabel}>Bài học</ThemedText>
          </View>
          
          <View style={[styles.statCard, { backgroundColor: colors.card }]}>
            <View style={[styles.statIcon, { backgroundColor: colors.info + '20' }]}>
              <IconSymbol name="target" size={24} color={colors.info} />
            </View>
            <ThemedText type="defaultSemiBold" style={styles.statNumber}>{stats.accuracy}%</ThemedText>
            <ThemedText type="default" style={styles.statLabel}>Độ chính xác</ThemedText>
          </View>
          
          <View style={[styles.statCard, { backgroundColor: colors.card }]}>
            <View style={[styles.statIcon, { backgroundColor: colors.warning + '20' }]}>
              <IconSymbol name="star.fill" size={24} color={colors.warning} />
            </View>
            <ThemedText type="defaultSemiBold" style={styles.statNumber}>{stats.totalXP}</ThemedText>
            <ThemedText type="default" style={styles.statLabel}>Tổng XP</ThemedText>
          </View>
        </View>
      </ThemedView>

      {/* Tiến độ học tập */}
      <ThemedView style={styles.progressSection}>
        <View style={styles.progressHeader}>
          <ThemedText type="subtitle">Tiến độ hôm nay</ThemedText>
          <ThemedText type="default" style={styles.progressText}>
            {completedToday}/{totalLessons} bài học
          </ThemedText>
        </View>
        
        <View style={styles.progressBarContainer}>
          <View style={[styles.progressBar, { backgroundColor: colors.border }]}>
            <View 
              style={[
                styles.progressFill, 
                { 
                  width: `${dailyProgress}%`,
                  backgroundColor: colors.success
                }
              ]} 
            />
          </View>
          <ThemedText type="defaultSemiBold" style={styles.progressPercentage}>
            {Math.round(dailyProgress)}%
          </ThemedText>
        </View>
      </ThemedView>

      {/* Daily Challenges */}
      {dailyChallenges.length > 0 && (
        <ThemedView style={styles.challengesSection}>
          <ThemedText type="subtitle">Thử thách hôm nay</ThemedText>
          <ScrollView horizontal showsHorizontalScrollIndicator={false} style={styles.horizontalScroll}>
            {dailyChallenges.map((challenge) => (
              <TouchableOpacity 
                key={challenge.id} 
                style={[
                  styles.challengeCard, 
                  { backgroundColor: colors.card },
                  challenge.isCompleted && styles.completedChallenge
                ]}
                onPress={() => {
                  // Handle challenge interaction
                  console.log('Challenge pressed:', challenge.id);
                }}
              >
                <View style={[
                  styles.challengeIcon,
                  { backgroundColor: challenge.isCompleted ? colors.success : colors.accent }
                ]}>
                  <IconSymbol 
                    name={challenge.isCompleted ? "checkmark.circle.fill" : "target"} 
                    size={24} 
                    color="white"
                  />
                </View>
                <ThemedText type="defaultSemiBold" style={styles.challengeTitle}>
                  {challenge.title}
                </ThemedText>
                <ThemedText type="default" style={styles.challengeXP}>
                  +{challenge.xpReward} XP
                </ThemedText>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </ThemedView>
      )}

      {/* Recent Achievements */}
      {recentAchievements.length > 0 && (
        <ThemedView style={styles.achievementsSection}>
          <ThemedText type="subtitle">Thành tích gần đây</ThemedText>
          <ScrollView horizontal showsHorizontalScrollIndicator={false} style={styles.horizontalScroll}>
            {recentAchievements.map((achievement) => (
              <TouchableOpacity 
                key={achievement.id} 
                style={[styles.achievementCard, { backgroundColor: colors.card }]}
              >
                <View style={[styles.achievementIcon, { backgroundColor: achievement.color || colors.warning }]}>
                  <IconSymbol name="trophy.fill" size={24} color="white" />
                </View>
                <ThemedText type="defaultSemiBold" style={styles.achievementTitle}>
                  {achievement.title}
                </ThemedText>
                <ThemedText type="default" style={styles.achievementXP}>
                  +{achievement.xpReward} XP
                </ThemedText>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </ThemedView>
      )}

      {/* Các bài học */}
      <ThemedView style={styles.lessonsSection}>
        <View style={styles.sectionHeader}>
          <ThemedText type="subtitle">Bài học tiếp theo</ThemedText>
          <TouchableOpacity onPress={() => router.push('/lessons')}>
            <ThemedText type="default" style={[styles.seeAllText, { color: colors.primary }]}>
              Xem tất cả
            </ThemedText>
          </TouchableOpacity>
        </View>
        
        {isLoading ? (
          <View style={styles.loadingContainer}>
            <IconSymbol name="arrow.clockwise" size={32} color={colors.text} />
            <ThemedText type="default">Đang tải bài học...</ThemedText>
          </View>
        ) : nextLessons.length > 0 ? (
          nextLessons.map((lesson) => (
            <TouchableOpacity 
              key={lesson.id} 
              style={[styles.lessonCard, { backgroundColor: colors.card }]}
              onPress={() => router.push(`/lesson/${lesson.id}`)}
            >
              <View style={[styles.lessonIcon, { backgroundColor: colors.success + '20' }]}>
                <IconSymbol name="text.bubble.fill" size={24} color={colors.success} />
              </View>
              <View style={styles.lessonInfo}>
                <ThemedText type="defaultSemiBold">{lesson.title}</ThemedText>
                <ThemedText type="default" style={styles.lessonMeta}>
                  {lesson.exercises.length} bài tập • {Math.round(lesson.exercises.length * 2)} phút
                </ThemedText>
                <View style={styles.lessonProgress}>
                  <View style={[styles.lessonProgressBar, { backgroundColor: colors.border }]}>
                    <View 
                      style={[
                        styles.lessonProgressFill, 
                        { 
                          width: `${lesson.progress}%`,
                          backgroundColor: lesson.progress === 100 ? colors.success : colors.warning
                        }
                      ]} 
                    />
                  </View>
                </View>
              </View>
              <View style={styles.lessonXP}>
                <ThemedText type="defaultSemiBold" style={[styles.xpText, { color: colors.success }]}>
                  +{lesson.xpReward} XP
                </ThemedText>
              </View>
            </TouchableOpacity>
          ))
        ) : (
          <View style={[styles.emptyState, { backgroundColor: colors.border + '20' }]}>
            <IconSymbol name="checkmark.circle.fill" size={48} color={colors.success} />
            <ThemedText type="defaultSemiBold">Chúc mừng!</ThemedText>
            <ThemedText type="default">Bạn đã hoàn thành tất cả bài học</ThemedText>
          </View>
        )}
      </ThemedView>

      {/* Quick Actions */}
      <ThemedView style={styles.quickActionsSection}>
        <ThemedText type="subtitle">Thao tác nhanh</ThemedText>
        <View style={styles.quickActionsGrid}>
          <TouchableOpacity 
            style={[styles.quickActionCard, { backgroundColor: colors.card }]} 
            onPress={() => router.push('/practice')}
          >
            <View style={[styles.quickActionIcon, { backgroundColor: colors.purple + '20' }]}>
              <IconSymbol name="brain.head.profile" size={24} color={colors.purple} />
            </View>
            <ThemedText type="defaultSemiBold">Luyện tập</ThemedText>
          </TouchableOpacity>
          
          <TouchableOpacity 
            style={[styles.quickActionCard, { backgroundColor: colors.card }]} 
            onPress={() => router.push('/explore')}
          >
            <View style={[styles.quickActionIcon, { backgroundColor: colors.warning + '20' }]}>
              <IconSymbol name="magnifyingglass" size={24} color={colors.warning} />
            </View>
            <ThemedText type="defaultSemiBold">Khám phá</ThemedText>
          </TouchableOpacity>
          
          <TouchableOpacity 
            style={[styles.quickActionCard, { backgroundColor: colors.card }]} 
            onPress={() => router.push('/profile')}
          >
            <View style={[styles.quickActionIcon, { backgroundColor: colors.info + '20' }]}>
              <IconSymbol name="person.circle" size={24} color={colors.info} />
            </View>
            <ThemedText type="defaultSemiBold">Hồ sơ</ThemedText>
          </TouchableOpacity>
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
  loginContainer: {
    marginTop: 20,
    alignItems: 'center',
  },
  loginMessage: {
    textAlign: 'center',
    marginBottom: 15,
  },
  loginButton: {
    padding: 16,
    borderRadius: 12,
    alignItems: 'center',
  },
  loginButtonText: {
    color: 'white',
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 24,
  },
  userInfo: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  avatar: {
    width: 48,
    height: 48,
    borderRadius: 24,
    backgroundColor: '#F0F0F0',
    justifyContent: 'center',
    alignItems: 'center',
  },
  avatarImage: {
    width: '100%',
    height: '100%',
    borderRadius: 24,
  },
  streakContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 4,
    backgroundColor: '#FFF3E0',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 16,
  },
  streakText: {
    color: '#FF6B35',
  },
  progressSection: {
    marginBottom: 24,
    gap: 8,
  },
  progressBar: {
    height: 8,
    backgroundColor: '#E0E0E0',
    borderRadius: 4,
    overflow: 'hidden',
  },
  progressFill: {
    height: '100%',
    backgroundColor: '#10B981',
    borderRadius: 4,
  },
  lessonsSection: {
    marginBottom: 24,
    gap: 12,
  },
  sectionHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  seeAllText: {
    color: '#3B82F6',
  },
  lessonCard: {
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
  lessonIcon: {
    width: 48,
    height: 48,
    borderRadius: 24,
    backgroundColor: '#10B98120',
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 12,
  },
  lessonInfo: {
    flex: 1,
  },
  lessonMeta: {
    fontSize: 12,
    color: '#666',
    marginTop: 4,
  },
  lessonProgress: {
    height: 8,
    backgroundColor: '#E0E0E0',
    borderRadius: 4,
    marginTop: 8,
  },
  lessonProgressBar: {
    height: '100%',
    backgroundColor: '#10B981',
    borderRadius: 4,
  },
  lessonProgressFill: {
    height: '100%',
    backgroundColor: '#10B981',
    borderRadius: 4,
  },
  lessonXP: {
    alignItems: 'center',
    marginLeft: 12,
  },
  xpText: {
    color: '#10B981',
  },
  loadingContainer: {
    padding: 20,
    alignItems: 'center',
  },
  emptyState: {
    padding: 20,
    alignItems: 'center',
    backgroundColor: '#F1F5F9',
    borderRadius: 12,
  },
  challengesSection: {
    marginBottom: 24,
    gap: 12,
  },
  challengeCard: {
    flexDirection: 'column',
    alignItems: 'center',
    padding: 12,
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
    marginRight: 12,
    minWidth: 100,
  },
  challengeIcon: {
    width: 48,
    height: 48,
    borderRadius: 24,
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 8,
  },
  completedChallenge: {
    opacity: 0.7,
  },
  challengeTitle: {
    marginTop: 8,
    textAlign: 'center',
  },
  challengeXP: {
    color: '#FF6B35',
    marginTop: 4,
  },
  achievementsSection: {
    marginBottom: 24,
    gap: 12,
  },
  achievementCard: {
    flexDirection: 'column',
    alignItems: 'center',
    padding: 12,
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
    marginRight: 12,
  },
  achievementIcon: {
    width: 48,
    height: 48,
    borderRadius: 24,
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 8,
  },
  achievementTitle: {
    marginTop: 8,
    textAlign: 'center',
  },
  achievementXP: {
    color: '#FF6B35',
    marginTop: 4,
  },
  statsSection: {
    marginBottom: 24,
    gap: 12,
  },
  statsHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  statsGrid: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  statCard: {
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
  },
  statIcon: {
    width: 48,
    height: 48,
    borderRadius: 24,
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 8,
  },
  statNumber: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#333',
  },
  statLabel: {
    fontSize: 14,
    color: '#666',
  },
  progressBarContainer: {
    alignItems: 'center',
    marginTop: 10,
  },
  progressHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 8,
  },
  progressText: {
    color: '#666',
  },
  progressPercentage: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#333',
  },
  horizontalScroll: {
    paddingVertical: 8,
  },
  quickActionsSection: {
    marginBottom: 24,
    gap: 12,
  },
  quickActionsGrid: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  quickActionCard: {
    flex: 1,
    alignItems: 'center',
    padding: 16,
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
    marginHorizontal: 4,
  },
  quickActionIcon: {
    width: 48,
    height: 48,
    borderRadius: 24,
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 8,
  },
});
