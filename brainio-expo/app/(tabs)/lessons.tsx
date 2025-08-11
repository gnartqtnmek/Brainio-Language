import { ThemedText } from '@/components/ThemedText';
import { ThemedView } from '@/components/ThemedView';
import { IconSymbol } from '@/components/ui/IconSymbol';
import { Colors } from '@/constants/Colors';
import { useColorScheme } from '@/hooks/useColorScheme';
import { useLessons } from '@/contexts/LessonContext';
import { router } from 'expo-router';
import React, { useState, useEffect } from 'react';
import { ScrollView, StyleSheet, TouchableOpacity, View, RefreshControl } from 'react-native';
import { apiService, Course } from '@/services/api';

export default function LessonsScreen() {
  const colorScheme = useColorScheme();
  const colors = Colors[colorScheme ?? 'light'];
  const { lessons, isLoading, fetchLessons } = useLessons();
  const [courses, setCourses] = useState<Course[]>([]);
  const [refreshing, setRefreshing] = useState(false);

  useEffect(() => {
    loadCourses();
  }, []);

  const loadCourses = async () => {
    try {
      const response = await apiService.getCourses();
      if (response.success && response.data) {
        setCourses(response.data);
      }
    } catch (error) {
      console.error('Error loading courses:', error);
    }
  };

  const onRefresh = async () => {
    setRefreshing(true);
    try {
      await Promise.all([fetchLessons(), loadCourses()]);
    } finally {
      setRefreshing(false);
    }
  };

  // Group lessons by course
  const lessonsByCourse = courses.map(course => ({
    ...course,
    lessons: lessons.filter(lesson => lesson.courseId === course.id)
  }));

  const getLessonIcon = (lessonType: string) => {
    switch (lessonType) {
      case 'VOCABULARY': return 'textformat.abc';
      case 'GRAMMAR': return 'textformat';
      case 'LISTENING': return 'ear.fill';
      case 'SPEAKING': return 'mic.fill';
      case 'READING': return 'book.fill';
      case 'WRITING': return 'pencil.and.outline';
      default: return 'text.bubble.fill';
    }
  };

  const getLessonColor = (lessonType: string) => {
    switch (lessonType) {
      case 'VOCABULARY': return '#10B981';
      case 'GRAMMAR': return '#3B82F6';
      case 'LISTENING': return '#8B5CF6';
      case 'SPEAKING': return '#F59E0B';
      case 'READING': return '#EF4444';
      case 'WRITING': return '#06B6D4';
      default: return '#6B7280';
    }
  };

  return (
    <ScrollView 
      style={styles.container}
      refreshControl={
        <RefreshControl refreshing={refreshing} onRefresh={onRefresh} />
      }
    >
      <ThemedView style={styles.header}>
        <ThemedText type="title">Bài học</ThemedText>
        <ThemedText type="default">Chọn chủ đề để bắt đầu học</ThemedText>
      </ThemedView>

      {isLoading ? (
        <View style={styles.loadingContainer}>
          <IconSymbol name="arrow.clockwise" size={32} color={colors.text} />
          <ThemedText type="default">Đang tải bài học...</ThemedText>
        </View>
      ) : lessonsByCourse.length > 0 ? (
        lessonsByCourse.map((course) => (
          <ThemedView key={course.id} style={styles.topicSection}>
            <View style={styles.topicHeader}>
              <View style={[styles.topicIcon, { backgroundColor: course.imageUrl ? 'transparent' : '#3B82F6' }]}>
                {course.imageUrl ? (
                  <IconSymbol name="book.fill" size={24} color="white" />
                ) : (
                  <IconSymbol name="book.fill" size={24} color="white" />
                )}
              </View>
              <View style={styles.topicInfo}>
                <ThemedText type="subtitle">{course.title}</ThemedText>
                <ThemedText type="default" style={styles.topicDescription}>
                  {course.completedLessons}/{course.totalLessons} bài học hoàn thành
                </ThemedText>
              </View>
            </View>

            {course.lessons.length > 0 ? (
              course.lessons.map((lesson) => (
                <TouchableOpacity 
                  key={lesson.id} 
                  style={[styles.lessonCard, { backgroundColor: colors.card }]}
                  onPress={() => router.push(`/lesson/${lesson.id}`)}
                >
                  <View style={styles.lessonInfo}>
                    <ThemedText type="defaultSemiBold">{lesson.title}</ThemedText>
                    <View style={styles.lessonMeta}>
                      <View style={styles.lessonTypeBadge}>
                        <IconSymbol 
                          name={getLessonIcon(lesson.topic || 'text.bubble.fill')} 
                          size={12} 
                          color="white" 
                        />
                        <ThemedText type="default" style={styles.lessonTypeText}>
                          {lesson.topic || 'Bài học'}
                        </ThemedText>
                      </View>
                      <ThemedText type="default" style={styles.lessonTime}>
                        {Math.round(lesson.exercises.length * 2)} phút
                      </ThemedText>
                    </View>
                    <View style={styles.lessonProgress}>
                      <View style={[styles.progressBar, { backgroundColor: colors.border }]}>
                        <View 
                          style={[
                            styles.progressFill, 
                            { 
                              width: `${lesson.progress}%`,
                              backgroundColor: lesson.progress === 100 ? colors.success : colors.warning
                            }
                          ]} 
                        />
                      </View>
                      <ThemedText type="default" style={styles.progressText}>
                        {lesson.progress}%
                      </ThemedText>
                    </View>
                  </View>
                  <View style={styles.lessonActions}>
                    <View style={[styles.xpBadge, { backgroundColor: colors.success + '20' }]}>
                      <ThemedText type="default" style={[styles.xpText, { color: colors.success }]}>
                        {lesson.xpReward} XP
                      </ThemedText>
                    </View>
                    <IconSymbol 
                      name={lesson.progress === 100 ? "checkmark.circle.fill" : "play.circle.fill"} 
                      size={24} 
                      color={lesson.progress === 100 ? colors.success : colors.tint} 
                    />
                  </View>
                </TouchableOpacity>
              ))
            ) : (
              <View style={styles.emptyCourseState}>
                <IconSymbol name="exclamationmark.triangle" size={24} color={colors.warning} />
                <ThemedText type="default">Chưa có bài học nào trong khóa học này</ThemedText>
              </View>
            )}
          </ThemedView>
        ))
      ) : (
        <View style={styles.emptyState}>
          <IconSymbol name="book.closed" size={48} color={colors.text} />
          <ThemedText type="defaultSemiBold">Chưa có khóa học nào</ThemedText>
          <ThemedText type="default">Liên hệ quản trị viên để được thêm vào khóa học</ThemedText>
        </View>
      )}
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
  loadingContainer: {
    padding: 40,
    alignItems: 'center',
    gap: 12,
  },
  topicSection: {
    marginBottom: 24,
    gap: 12,
  },
  topicHeader: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    marginBottom: 8,
  },
  topicIcon: {
    width: 40,
    height: 40,
    borderRadius: 20,
    justifyContent: 'center',
    alignItems: 'center',
  },
  topicInfo: {
    flex: 1,
  },
  topicDescription: {
    fontSize: 12,
    color: '#666',
    marginTop: 2,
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
  lessonInfo: {
    flex: 1,
    gap: 8,
  },
  lessonMeta: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  lessonTypeBadge: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 4,
    backgroundColor: '#3B82F6',
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 12,
  },
  lessonTypeText: {
    fontSize: 10,
    color: 'white',
    fontWeight: '600',
  },
  lessonTime: {
    fontSize: 12,
    color: '#666',
  },
  lessonProgress: {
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
    borderRadius: 3,
  },
  progressText: {
    fontSize: 12,
    minWidth: 30,
  },
  lessonActions: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  xpBadge: {
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 12,
  },
  xpText: {
    fontSize: 12,
    fontWeight: '600',
  },
  emptyCourseState: {
    padding: 20,
    alignItems: 'center',
    backgroundColor: '#F8F9FA',
    borderRadius: 12,
    gap: 8,
  },
  emptyState: {
    padding: 40,
    alignItems: 'center',
    backgroundColor: '#F8F9FA',
    borderRadius: 12,
    gap: 12,
  },
}); 